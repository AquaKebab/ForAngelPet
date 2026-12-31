package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1545;
import net.minecraft.class_1571;
import net.minecraft.class_1589;
import net.minecraft.class_1590;
import net.minecraft.class_1639;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4760;
import net.minecraft.class_4836;
import net.minecraft.class_4985;
import net.minecraft.class_5136;
import net.minecraft.class_5419;
import net.minecraft.server.MinecraftServer;

public final class BoryaNetherUpgradeHelper {
   private static final Map<UUID, BoryaNetherUpgradeHelper.State> STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> RECENT_KILL_REWARDS = new ConcurrentHashMap<>();

   private BoryaNetherUpgradeHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      RECENT_KILL_REWARDS.clear();
   }

   public static void tickNetherUpgrade(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3) {
      if (var0 != null && var1 != null && class_1937.field_25180.equals(var1.method_27983())) {
         if (!var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
            BoryaNetherUpgradeHelper.State var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaNetherUpgradeHelper.State());
            MinecraftServer var6 = var1.method_8503();
            if (var6 != null && var3 >= var5.nextAutoDiscoverTick) {
               var5.nextAutoDiscoverTick = var3 + 80L;
               AddonSkillsData var7 = AddonSkillsData.get(var6);
               if (!AddonSkillsData.isDiscovered(AddonBranch.NETHER)) {
                  var7.discoverBranch(var6, AddonBranch.NETHER);
                  var7.addXp(var6, AddonBranch.NETHER, 15);
               }
            }

            if (var6 != null && PiglinBarterHelper.isBarteringActive(var0) && var3 >= var5.nextBarterXpTick) {
               var5.nextBarterXpTick = var3 + 160L;
               AddonSkillsData var8 = AddonSkillsData.get(var6);
               var8.discoverBranch(var6, AddonBranch.NETHER);
               var8.addXp(var6, AddonBranch.NETHER, 10);
            }

            if ((AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) || AddonSkillsData.has(AddonSkill.NETHER_LORD))
               && !var0.method_5765()
               && var3 >= var5.nextHoglinDodgeTick) {
               var5.nextHoglinDodgeTick = var3 + 8L;
               tryHoglinMatadorDodge(var0, var1, var2, var5, var3);
            }

            if ((AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) || AddonSkillsData.has(AddonSkill.NETHER_LORD)) && var3 >= var5.nextStriderTick) {
               var5.nextStriderTick = var3 + 15L;
               tryStriderCompanion(var0, var1, var6, var2, var5, var3);
            }

            if (AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER) && var3 >= var5.nextGoldEquipTick) {
               var5.nextGoldEquipTick = var3 + 40L;
               tryGoldArmorVsPiglins(var0, var1, var2, var5, var3);
            }

            if (var3 >= var5.nextWitherCureTick) {
               var5.nextWitherCureTick = var3 + 35L;
               tickWitherAndHazardAlerts(var0, var1, var2, var5, var3);
            }
         }
      }
   }

   public static void onEntityDeath(class_1309 var0, class_1282 var1) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var2 && class_1937.field_25180.equals(var2.method_27983())) {
         int var11 = netherMobXp(var0);
         if (var11 > 0) {
            MinecraftServer var4 = var2.method_8503();
            if (var4 != null) {
               long var5 = var2.method_8510();
               Long var7 = RECENT_KILL_REWARDS.put(var0.method_5667(), var5);
               if (var7 == null || var5 - var7 >= 40L) {
                  if (RECENT_KILL_REWARDS.size() > 128) {
                     RECENT_KILL_REWARDS.entrySet().removeIf(var2x -> var5 - var2x.getValue() > 400L);
                  }

                  boolean var8 = var1 != null && var1.method_5529() instanceof BoryaEntity;
                  boolean var9 = var8
                     || !var2.method_8390(
                           BoryaEntity.class,
                           var0.method_5829().method_1014(24.0),
                           var0x -> var0x != null && var0x.method_5805() && !var0x.погиб() && !var0x.вОбмороке()
                        )
                        .isEmpty();
                  if (var9) {
                     AddonSkillsData var10 = AddonSkillsData.get(var4);
                     var10.discoverBranch(var4, AddonBranch.NETHER);
                     var10.addXp(var4, AddonBranch.NETHER, var8 ? var11 + 8 : var11);
                  }
               }
            }
         }
      }
   }

   public static void onGhastFireballDeflected(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var1.method_8503() != null) {
         AddonSkillsData var2 = AddonSkillsData.get(var1.method_8503());
         var2.discoverBranch(var1.method_8503(), AddonBranch.NETHER);
         var2.addXp(var1.method_8503(), AddonBranch.NETHER, 20);
      }
   }

   public static void onNetherSniffFound(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var1.method_8503() != null) {
         AddonSkillsData var2 = AddonSkillsData.get(var1.method_8503());
         var2.discoverBranch(var1.method_8503(), AddonBranch.NETHER);
         var2.addXp(var1.method_8503(), AddonBranch.NETHER, 12);
      }
   }

   private static int netherMobXp(class_1309 var0) {
      if (var0 instanceof class_1571
         || var0 instanceof class_1545
         || var0 instanceof class_1639
         || var0 instanceof class_5419
         || var0 instanceof class_4760
         || var0 instanceof class_5136) {
         return 25;
      } else {
         return !(var0 instanceof class_1589) && !(var0 instanceof class_4836) && !(var0 instanceof class_1590) ? 0 : 14;
      }
   }

   private static void tryHoglinMatadorDodge(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      List var6 = var1.method_8390(
         class_4760.class,
         var0.method_5829().method_1014(5.5),
         var2x -> var2x.method_5805()
            && !var2x.method_6109()
            && (var2x.method_5968() == var0 || var2 != null && var2x.method_5968() == var2 || var2x.method_18798().method_37268() > 0.015)
      );
      if (!var6.isEmpty()) {
         class_4760 var7 = (class_4760)var6.get(0);
         class_243 var8 = var0.method_19538().method_1020(var7.method_19538());
         double var9 = Math.hypot(var8.field_1352, var8.field_1350);
         if (!(var9 < 0.1)) {
            double var11 = -var8.field_1350 / var9;
            double var13 = var8.field_1352 / var9;
            class_243 var15 = null;

            for (int var19 : new int[]{1, -1}) {
               double var20 = var0.method_23317() + var11 * var19 * 2.1;
               double var22 = var0.method_23321() + var13 * var19 * 2.1;
               class_2338 var24 = class_2338.method_49637(var20, var0.method_23318(), var22);
               if (isSafeGroundStep(var1, var24)) {
                  var15 = new class_243(var11 * var19, 0.0, var13 * var19);
                  break;
               }
            }

            if (var15 != null) {
               var0.method_18800(var15.field_1352 * 0.42, 0.24, var15.field_1350 * 0.42);
               var0.field_6037 = true;
               PortalAndDimensionHelper.facePointSmoothly(var0, var7.method_33571());
               var3.nextHoglinDodgeTick = var4 + 55L;
               var1.method_14199(class_2398.field_11204, var0.method_23317(), var0.method_23318() + 0.3, var0.method_23321(), 5, 0.2, 0.1, 0.2, 0.02);
               if (var4 >= var3.nextHoglinLineTick && !var0.неДоРазговоров()) {
                  var3.nextHoglinLineTick = var4 + 260L;
                  AddonSpeech.speakExact(var0, "Оле-е!! Отскочил от хоглина как настоящий матадор!", "удивление", 7, null, var7.method_33571());
               }
            }
         }
      }
   }

   private static void tryStriderCompanion(
      BoryaEntity var0, class_3218 var1, MinecraftServer var2, class_3222 var3, BoryaNetherUpgradeHelper.State var4, long var5
   ) {
      if (var0.method_5854() instanceof class_4985 var10) {
         if (!var10.method_5805()) {
            var0.method_5848();
         } else {
            if (var2 != null && var5 >= var4.nextStriderXpTick) {
               var4.nextStriderXpTick = var5 + 240L;
               AddonSkillsData.get(var2).addXp(var2, AddonBranch.NETHER, 12);
            }

            if (var3 != null && !(var3.method_5854() instanceof class_4985) && var3.method_24828()) {
               class_2338 var12 = var0.method_24515();
               class_2338 var9 = findSafeDrySpotNear(var1, var12, 4);
               if (var9 != null) {
                  var0.method_5848();
                  var0.method_5808(var9.method_10263() + 0.5, var9.method_10264() + 0.05, var9.method_10260() + 0.5, var0.method_36454(), var0.method_36455());
                  var0.method_5942().method_6335(var3, 1.15);
                  return;
               }
            }

            if (var3 != null && var3.method_5854() instanceof class_4985) {
               double var13 = var10.method_5858(var3);
               if (var13 > 16.0 && var13 < 900.0) {
                  var10.method_5942().method_6337(var3.method_23317(), var3.method_23318(), var3.method_23321(), 1.15);
               }
            }
         }
      } else if (!var0.method_5765() && var3 != null && var3.method_5854() instanceof class_4985 && !(var3.method_5858(var0) > 324.0)) {
         List var7 = var1.method_8390(
            class_4985.class, var0.method_5829().method_1014(10.0), var0x -> var0x.method_5805() && !var0x.method_6109() && !var0x.method_5782()
         );
         if (!var7.isEmpty()) {
            class_4985 var11 = (class_4985)var7.get(0);
            if (var0.method_5858(var11) > 6.25) {
               var0.method_5942().method_6335(var11, 1.2);
            } else {
               if (var0.method_5873(var11, true)) {
                  var0.method_5942().method_6340();
                  var1.method_8396(null, var0.method_24515(), class_3417.field_23201, class_3419.field_15254, 0.7F, 1.1F);
                  if (var5 >= var4.nextStriderLineTick && !var0.неДоРазговоров()) {
                     var4.nextStriderLineTick = var5 + 1200L;
                     AddonSpeech.speakExact(var0, "Ого, катаемся на лавомерках! Держусь за уши, поехали!", "радость", 9, null, var3.method_33571());
                  }
               }
            }
         }
      }
   }

   private static void tryGoldArmorVsPiglins(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      List var6 = var1.method_8390(class_4836.class, var0.method_5829().method_1014(14.0), var0x -> var0x.method_5805() && !var0x.method_6109());
      if (!var6.isEmpty()) {
         if (!hasAnyGoldArmor(var0)) {
            boolean var7 = tryEquipGoldFromBag(var0);
            if (var7 && !var0.неДоРазговоров()) {
               var1.method_8396(null, var0.method_24515(), (class_3414)class_3417.field_14761.comp_349(), class_3419.field_15254, 0.85F, 1.05F);
               AddonSpeech.speakExact(
                  var0, "Надел золотую вещь из мешка, чтобы пиглины не злились!", "спокойно", 9, null, ((class_4836)var6.get(0)).method_33571()
               );
            }
         }

         if (var2 != null && !hasAnyGoldArmor(var2) && var4 >= var3.nextPiglinGoldWarnTick && !var0.неДоРазговоров()) {
            var3.nextPiglinGoldWarnTick = var4 + 1400L;
            AddonSpeech.speakExact(
               var0, "Осторожно! Рядом пиглины, а на тебе нет золота — могут напасть!", "испуг", 11, null, ((class_4836)var6.get(0)).method_33571()
            );
         }
      }
   }

   private static void tickWitherAndHazardAlerts(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaNetherUpgradeHelper.State var3, long var4) {
      class_1293 var6 = var0.method_6112(class_1294.field_5920);
      if (var6 != null) {
         if (AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
            var0.method_6016(class_1294.field_5920);
            var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 3, 0.25, 0.25, 0.25, 0.02);
         } else if (AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) && var6.method_5584() > 40) {
            var0.method_6092(new class_1293(class_1294.field_5920, 40, var6.method_5578(), var6.method_5591(), var6.method_5581()));
         }
      }

      if (var2 != null && AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) && var4 >= var3.nextWarnLineTick && !var0.неДоРазговоров()) {
         List var7 = var1.method_8390(
            class_1308.class,
            var0.method_5829().method_1014(14.0),
            var1x -> var1x.method_5805()
               && (var1x instanceof class_1639 || var1x instanceof class_1545 || var1x instanceof class_5419)
               && var0.method_6057(var1x)
         );
         if (!var7.isEmpty()) {
            class_1308 var8 = (class_1308)var7.get(0);
            var3.nextWarnLineTick = var4 + 380L;
            String var9 = var8 instanceof class_5419
               ? "БЕРЕГИСЬ! Там брутальный пиглин — на золото ему всё равно!"
               : (
                  var8 instanceof class_1639
                     ? "Аккуратнее, скелет-иссушитель рядом! Не подпускай близко!"
                     : "Слышу ифрита неподалёку — сейчас может стрелять огнём!"
               );
            AddonSpeech.speakExact(var0, var9, "испуг", 11, null, var8.method_33571());
         }
      }
   }

   private static boolean hasAnyGoldArmor(class_1309 var0) {
      for (class_1304 var4 : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
         class_1792 var5 = var0.method_6118(var4).method_7909();
         if (var5 == class_1802.field_8862 || var5 == class_1802.field_8678 || var5 == class_1802.field_8416 || var5 == class_1802.field_8753) {
            return true;
         }
      }

      return false;
   }

   private static boolean tryEquipGoldFromBag(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      class_1792[] var2 = new class_1792[]{class_1802.field_8753, class_1802.field_8862, class_1802.field_8416, class_1802.field_8678};
      class_1304[] var3 = new class_1304[]{class_1304.field_6166, class_1304.field_6169, class_1304.field_6172, class_1304.field_6174};

      for (int var4 = 0; var4 < var2.length; var4++) {
         class_1792 var5 = var2[var4];
         class_1304 var6 = var3[var4];
         class_1799 var7 = var0.method_6118(var6);
         if (var7.method_7960()) {
            for (int var8 = 0; var8 < var1.method_5439(); var8++) {
               class_1799 var9 = var1.method_5438(var8);
               if (!var9.method_7960() && var9.method_7909() == var5) {
                  class_1799 var10 = var9.method_7971(1);
                  if (var9.method_7960()) {
                     var1.method_5447(var8, class_1799.field_8037);
                  }

                  var0.method_5673(var6, var10);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean isSafeGroundStep(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1.method_10074());
      if (var2.method_26215() || !var2.method_26227().method_15769() || var2.method_26220(var0, var1.method_10074()).method_1110()) {
         return false;
      } else if (!var2.method_27852(class_2246.field_10164)
         && !var2.method_27852(class_2246.field_10092)
         && !var2.method_27852(class_2246.field_10036)
         && !var2.method_27852(class_2246.field_22089)) {
         class_2680 var3 = var0.method_8320(var1);
         class_2680 var4 = var0.method_8320(var1.method_10084());
         return var3.method_26220(var0, var1).method_1110()
            && var3.method_26227().method_15769()
            && !var3.method_27852(class_2246.field_10164)
            && !var3.method_27852(class_2246.field_10036)
            && !var3.method_27852(class_2246.field_22089)
            && var4.method_26220(var0, var1.method_10084()).method_1110()
            && var4.method_26227().method_15769();
      } else {
         return false;
      }
   }

   private static class_2338 findSafeDrySpotNear(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               class_2338 var9 = var1.method_10069(var6, var8, var7);
               if (isSafeGroundStep(var0, var9)) {
                  double var10 = var9.method_10262(var1);
                  if (var10 < var4) {
                     var4 = var10;
                     var3 = var9;
                  }
               }
            }
         }
      }

      return var3;
   }

   private static final class State {
      long nextAutoDiscoverTick;
      long nextGoldEquipTick;
      long nextHoglinDodgeTick;
      long nextHoglinLineTick;
      long nextStriderTick;
      long nextStriderLineTick;
      long nextStriderXpTick;
      long nextBarterXpTick;
      long nextWitherCureTick;
      long nextWarnLineTick;
      long nextPiglinGoldWarnTick;
   }
}
