package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1661;
import net.minecraft.class_1671;
import net.minecraft.class_1770;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_5455;
import net.minecraft.class_7923;
import net.minecraft.class_9284;
import net.minecraft.class_9334;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;
import net.minecraft.server.MinecraftServer;

public final class ElytraFlightHelper {
   private static final Map<UUID, ElytraFlightHelper.FlightState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> SEEN_FIREWORK_LAUNCH = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> SEEN_FIREWORK_BLAST = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final String[] FLIGHT_PHRASES = new String[]{
      "Я ЛЕТУЧИЙ КОТ!! Смотри, без лап лечу!!",
      "Уииии! Ветер в усах, хвост как руль, полный вперёд!",
      "Высоковато, главное вниз не смотреть, главное вниз не смотреть!",
      "Никогда не думал, что коты умеют летать быстрее фантомов!",
      "Фейерверк пошёл, турбо-кот выходит на сверхзвук!",
      "Посмотри на нас, два аса в небе! Только в гору не врежемся, ладно?",
      "Мяу-авиация на связи! Держусь рядом с твоим крылом!",
      "Хвост развевается как флаг! Мне нравится этот ветер!",
      "Эй, не гони так быстро, у меня усы назад заворачиваются!",
      "Полёт нормальный! Земля внизу кажется размером с миску молока!"
   };

   private ElytraFlightHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      SEEN_FIREWORK_LAUNCH.clear();
      SEEN_FIREWORK_BLAST.clear();
   }

   public static void saveChestplateToNbt(BoryaEntity var0, class_2487 var1) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var2 = STATES.get(var0.method_5667());
         if (var2 != null) {
            if (var2.holdingRocketOffhand) {
               restoreRocketOffhand(var0, var2);
            }

            if (var2.savedChestplate != null && !var2.savedChestplate.method_7960()) {
               class_5455 var3 = var0.method_37908().method_30349();
               var1.method_10566("BoryaAddonSavedChestplate", var2.savedChestplate.method_57358(var3));
            }
         }
      }
   }

   public static void loadChestplateFromNbt(BoryaEntity var0, class_2487 var1) {
      if (var0 != null && var1 != null && var1.method_10573("BoryaAddonSavedChestplate", 10)) {
         class_5455 var2 = var0.method_37908().method_30349();
         class_1799.method_57360(var2, var1.method_10562("BoryaAddonSavedChestplate")).ifPresent(var1x -> {
            if (!var1x.method_7960()) {
               ElytraFlightHelper.FlightState var2x = STATES.computeIfAbsent(var0.method_5667(), var0xx -> new ElytraFlightHelper.FlightState());
               var2x.savedChestplate = var1x;
            }
         });
      }
   }

   private static class_1792 fireworkItem() {
      class_1792 var0 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656("firework_rocket"));
      return var0 != null ? var0 : class_1802.field_8639;
   }

   public static boolean isElytraEnabled(BoryaEntity var0) {
      if (var0 == null) {
         return true;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.method_5667());
      return var1 == null || var1.elytraEnabled;
   }

   public static boolean isFlying(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.flying;
   }

   public static boolean isProtectedFromFlightDamage(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var3 = STATES.get(var0.method_5667());
      return var3 != null && (var3.flying || var1 <= var3.safeLandingUntilTick);
   }

   public static void forceLandIfFlying(BoryaEntity var0) {
      if (var0 != null) {
         ElytraFlightHelper.FlightState var1 = STATES.get(var0.method_5667());
         if (var1 != null && var1.flying && var0.method_37908() instanceof class_3218 var2) {
            var1.customTarget = null;
            var1.customTargetUntilTick = 0L;
            landCleanly(var0, var2, var1, var2.method_8510());
         }
      }
   }

   public static boolean canLaunchWithElytra(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         ElytraFlightHelper.FlightState var2 = STATES.get(var0.method_5667());
         if (var2 == null || var2.elytraEnabled && var1.method_8510() >= var2.takeoffBlockedUntilTick) {
            if (!hasOpenAirspaceForElytra(var1, var0.method_24515())) {
               return false;
            }

            boolean var3 = AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT) || isUsableElytra(var0.method_6118(class_1304.field_6174));
            return var3 && hasElytra(var0) && hasOrCanCraftFirework(var0, var1);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasCeilingClearance(class_3218 var0, class_2338 var1, int var2) {
      if (var0 != null && var1 != null) {
         for (int var3 = 1; var3 <= var2; var3++) {
            class_2338 var4 = var1.method_10086(var3);
            if (!var0.method_8477(var4) || !var0.method_8320(var4).method_26220(var0, var4).method_1110()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean hasOpenAirspaceForElytra(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         if (!hasCeilingClearance(var0, var1, 5)) {
            return false;
         }

         int var2 = 0;
         int[][] var3 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

         for (int[] var7 : var3) {
            boolean var8 = false;

            for (int var9 = 1; var9 <= 3; var9++) {
               class_2338 var10 = var1.method_10069(var7[0] * var9, 1, var7[1] * var9);
               class_2338 var11 = var1.method_10069(var7[0] * var9, 2, var7[1] * var9);
               if (!var0.method_8320(var10).method_26220(var0, var10).method_1110() || !var0.method_8320(var11).method_26220(var0, var11).method_1110()) {
                  var8 = true;
                  break;
               }
            }

            if (var8) {
               var2++;
            }
         }

         if (var2 >= 3 && !hasCeilingClearance(var0, var1, 10)) {
            return false;
         }

         int var12 = 0;

         for (int[] var16 : var3) {
            if (hasCeilingClearance(var0, var1.method_10069(var16[0], 0, var16[1]), 4)) {
               var12++;
            }
         }

         return var12 >= 2;
      } else {
         return false;
      }
   }

   public static boolean isTargetFlightActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ElytraFlightHelper.FlightState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.flying && var1.customTarget != null;
   }

   public static boolean startTargetFlight(BoryaEntity var0, class_3218 var1, class_243 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && canLaunchWithElytra(var0, var1)) {
         ElytraFlightHelper.FlightState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new ElytraFlightHelper.FlightState());
         var5.customTarget = var2;
         var5.customTargetUntilTick = var3 + 260L;
         if (!var5.flying && !startFlight(var0, var1, null, var5, var3, true, var2)) {
            var5.customTarget = null;
            var5.customTargetUntilTick = 0L;
            return false;
         } else {
            var5.landing = false;
            return true;
         }
      } else {
         return false;
      }
   }

   public static void updateTargetFlight(BoryaEntity var0, class_243 var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.method_5667());
         if (var4 != null && var4.flying && var4.customTarget != null) {
            var4.customTarget = var1;
            if (var4.customTargetUntilTick < var2 + 60L) {
               var4.customTargetUntilTick = var2 + 60L;
            }
         }
      }
   }

   public static void stopTargetFlight(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.method_5667());
         if (var4 != null) {
            var4.customTarget = null;
            var4.customTargetUntilTick = 0L;
            if (var4.flying) {
               landCleanly(var0, var1, var4, var2);
            }
         }
      }
   }

   public static void dropSavedChestplateOnDeath(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var2 = STATES.remove(var0.method_5667());
         if (var2 != null) {
            restoreRocketOffhand(var0, var2);
            var2.flying = false;
            var2.landing = false;
            var2.customTarget = null;
            setFallFlyingState(var0, false);
            var0.method_5875(false);
            if (var2.savedChestplate != null && !var2.savedChestplate.method_7960()) {
               var1.method_8649(new class_1542(var1, var0.method_23317(), var0.method_23318() + 0.3, var0.method_23321(), var2.savedChestplate.method_7972()));
               var2.savedChestplate = class_1799.field_8037;
            }
         } else {
            setFallFlyingState(var0, false);
            var0.method_5875(false);
         }
      }
   }

   public static boolean toggleElytraEnabled(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
         AddonSpeech.speakExact(
            var0, "Открой навык «Крылатый кот» в ветке Энд, тогда смогу летать на элитрах!", "вопрос", 6, null, var2 != null ? var2.method_33571() : null
         );
         return true;
      } else {
         ElytraFlightHelper.FlightState var3 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new ElytraFlightHelper.FlightState());
         return setElytraEnabled(var0, var1, var2, var3, !var3.elytraEnabled, false);
      }
   }

   private static boolean setElytraEnabled(BoryaEntity var0, class_3218 var1, class_3222 var2, ElytraFlightHelper.FlightState var3, boolean var4, boolean var5) {
      var3.elytraEnabled = var4;
      class_243 var6 = var2 != null ? var2.method_33571() : null;
      if (!var4) {
         if (var3.flying) {
            landCleanly(var0, var1, var3, var1.method_8510());
         } else {
            restoreChestplate(var0, var1, var3, var2);
         }

         AddonSpeech.speakExact(var0, "Хорошо, элитры выключил, хожу пешком на своих четырёх!", "спокойно", 3, null, var6);
         return true;
      } else {
         if (!hasElytra(var0)) {
            AddonSpeech.speakExact(var0, "Элитры включил! Положи мне их в мешок и сразу полетим!", "радость", 9, null, var6);
            return true;
         }

         if (var5) {
            equipElytraFromBag(var0, var3);
         }

         tryCraftFireworks(var0, var1, true);
         int var7 = countItem(var0, fireworkItem());
         if (var7 > 0) {
            AddonSpeech.speakExact(var0, "Элитры готовы! Фейерверков в запасе: " + var7 + " шт. Взлетай, я за тобой!", "радость", 9, null, var6);
         } else {
            AddonSpeech.speakExact(var0, "Элитры включил, но фейерверков нет! Подкинь ракет, чтобы я мог взлететь за тобой!", "вопрос", 6, null, var6);
         }

         return true;
      }
   }

   public static boolean tryHandleChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         boolean var4 = var3.contains("фейерверк") || var3.contains("фейверк") || var3.contains("ракет");
         boolean var5 = var3.contains("элитр")
            || var3.contains("полетели")
            || var3.contains("лети за мной")
            || var3.contains("летим")
            || var3.contains("приземл");
         if (!var4 || !var3.contains("дай") && !var3.contains("поделись") && !var3.contains("скинь") && !var3.contains("крафт") && !var3.contains("сделай")) {
            if (!var5) {
               return false;
            }

            if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
               AddonSpeech.speakExact(var0, "Открой навык «Крылатый кот» в ветке Энд, тогда смогу летать на элитрах!", "вопрос", 6, null, var2.method_33571());
               return true;
            }

            ElytraFlightHelper.FlightState var6 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new ElytraFlightHelper.FlightState());
            boolean var7 = var3.contains("выкл")
               || var3.contains("сними")
               || var3.contains("хватит летать")
               || var3.contains("не летай")
               || var3.contains("приземл")
               || var3.contains("садись");
            boolean var8 = var3.contains("вкл")
               || var3.contains("надень")
               || var3.contains("оден")
               || var3.contains("полетели")
               || var3.contains("летим")
               || var3.contains("лети за мной");
            boolean var9 = var3.contains("надень") || var3.contains("оден");
            if (var7) {
               if (!var6.flying && !var6.elytraEnabled && !var0.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
                  AddonSpeech.speakExact(var0, "Элитры уже выключены, хожу пешком!", "спокойно", 3, null, var2.method_33571());
                  return true;
               } else {
                  return setElytraEnabled(var0, var1, var2, var6, false, false);
               }
            } else {
               return var8 ? setElytraEnabled(var0, var1, var2, var6, true, var9) : toggleElytraEnabled(var0, var1, var2);
            }
         } else {
            return shareOrCraftFireworks(var0, var1, var2);
         }
      } else {
         return false;
      }
   }

   public static boolean shareOrCraftFireworks(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT)) {
         AddonSpeech.speakExact(
            var0, "Для полётов и фейерверков нужен навык «Крылатый кот» в ветке Энд!", "вопрос", 6, null, var2 != null ? var2.method_33571() : null
         );
         return true;
      }

      int var3 = tryCraftFireworks(var0, var1, true);
      int var4 = countItem(var0, fireworkItem());
      if (var4 <= 0) {
         AddonSpeech.speakExact(
            var0,
            "У меня нет фейерверков, да и пороха с бумагой не нашлось. Подкинешь материалы?",
            "вопрос",
            6,
            null,
            var2 != null ? var2.method_33571() : null
         );
         return true;
      }

      if (var2 != null) {
         int var5 = Math.min(Math.max(1, var4 / 2), 8);
         if (takeItem(var0, fireworkItem(), var5)) {
            class_1799 var6 = new class_1799(fireworkItem(), var5);
            if (!var2.method_31548().method_7394(var6)) {
               class_1542 var7 = new class_1542(var1, var2.method_23317(), var2.method_23318() + 0.5, var2.method_23321(), var6);
               var1.method_8649(var7);
            }

            var0.method_6104(class_1268.field_5808);
            String var8 = var3 > 0 ? " (ещё и свежих скрафтил!)" : "";
            AddonSpeech.speakExact(var0, "Держи " + var5 + " фейерверков" + var8 + "! Полетим вместе!", "радость", 9, null, var2.method_33571());
            return true;
         }
      }

      return true;
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
         ElytraFlightHelper.FlightState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new ElytraFlightHelper.FlightState());
         tickFirstFireworkReaction(var0, var1, var4, var2);
         if (AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT) && var4.elytraEnabled && !var4.flying) {
            class_3222 var5 = findNearestPlayer(var1, var0, 96.0);
            if (var2 >= var4.nextCraftCheckTick) {
               var4.nextCraftCheckTick = var2 + 240L;
               if (hasElytra(var0) && countItem(var0, fireworkItem()) < 6) {
                  int var6 = tryCraftFireworks(var0, var1, true);
                  if (var6 > 0 && !var0.неДоРазговоров()) {
                     AddonSpeech.speakExact(var0, "Скрафтил себе " + var6 + " фейерверков из бумаги и пороха, к полёту готов!", "радость", 9, null, null);
                  }
               }
            }

            if (var5 != null && var2 >= var4.nextShareTick && var0.method_5858(var5) <= 36.0) {
               class_1799 var9 = var5.method_6118(class_1304.field_6174);
               if (var9.method_31574(class_1802.field_8833)) {
                  int var7 = countPlayerItem(var5, fireworkItem());
                  int var8 = countItem(var0, fireworkItem());
                  if (var7 <= 2 && var8 >= 8) {
                     var4.nextShareTick = var2 + 1200L;
                     shareOrCraftFireworks(var0, var1, var5);
                  }
               }
            }
         }
      }
   }

   public static void tickEveryTick(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.FlightState var4 = STATES.get(var0.method_5667());
         if (var4 != null && var4.holdingRocketOffhand && var2 >= var4.rocketPropUntilTick) {
            restoreRocketOffhand(var0, var4);
         }

         if ((var4 == null || !var4.flying) && (var0.method_5740() || var0.method_6128())) {
            var0.method_5875(false);
            setFallFlyingState(var0, false);
         }

         if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113() && !var0.method_5765()) {
            boolean var5 = AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT);
            boolean var6 = isUsableElytra(var0.method_6118(class_1304.field_6174));
            if (!var5 && !var6) {
               if (var4 != null && var4.flying) {
                  var4.customTarget = null;
                  landCleanly(var0, var1, var4, var2);
               }
            } else {
               if (var4 == null) {
                  var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new ElytraFlightHelper.FlightState());
               }

               if (!var4.elytraEnabled) {
                  if (var4.flying) {
                     var4.customTarget = null;
                     landCleanly(var0, var1, var4, var2);
                  }
               } else if (PortalAndDimensionHelper.isEnteringPortal(var0)) {
                  if (var4.flying) {
                     var4.customTarget = null;
                     landCleanly(var0, var1, var4, var2);
                  }
               } else {
                  boolean var7 = hasElytra(var0);
                  if (!var7) {
                     if (var4.flying) {
                        var4.customTarget = null;
                        landCleanly(var0, var1, var4, var2);
                     }
                  } else if (var4.flying && var4.customTarget != null) {
                     tickTargetFlight(var0, var1, var4, var2);
                  } else if (!var5) {
                     boolean var16 = !var4.flying && !var0.method_24828() && !var0.method_5799() && var0.field_6017 > 4.5F;
                     if (var16) {
                        startFlight(var0, var1, null, var4, var2, false, null);
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     } else if (var4.flying) {
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     }
                  } else {
                     class_3222 var8 = findNearestPlayer(var1, var0, 140.0);
                     class_243 var9 = var8 != null ? getPlayerRealVelocity(var8, var4, var2) : class_243.field_1353;
                     double var10 = Math.hypot(var9.field_1352, var9.field_1350);
                     boolean var12 = var8 != null && var8.method_6128();
                     boolean var13 = var8 != null
                        && var8.method_31549().field_7479
                        && !var8.method_24828()
                        && getClearanceAboveGround(var1, var8.method_23317(), var8.method_23318(), var8.method_23321()) > 4.0
                        && (var10 > 0.16 || var0.method_5858(var8) > 196.0);
                     boolean var14 = !var4.flying && !var0.method_24828() && !var0.method_5799() && var0.field_6017 > 4.5F;
                     boolean var15 = var12 || var13;
                     if (var15) {
                        if (!var4.flying) {
                           if (BoryaFollowHelper.isStayMode(var0) || var0.method_5765() || CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
                              return;
                           }

                           if (var2 < var4.takeoffBlockedUntilTick || !hasOpenAirspaceForElytra(var1, var0.method_24515())) {
                              return;
                           }

                           if (!hasOrCanCraftFirework(var0, var1)) {
                              if (var2 >= var4.nextNoFwWarnTick
                                 && !var0.неДоРазговоров()
                                 && !var0.bubble().говорит()
                                 && var8 != null
                                 && var0.method_5858(var8) <= 1600.0) {
                                 var4.nextNoFwWarnTick = var2 + 420L;
                                 AddonSpeech.speakExact(
                                    var0, "У меня нет фейерверков, не могу взлететь на элитрах! Поделись ракетами!", "вопрос", 6, null, var8.method_33571()
                                 );
                              }

                              return;
                           }

                           if (!startFlight(var0, var1, var8, var4, var2, true, null)) {
                              return;
                           }
                        }

                        if (var4.unpoweredGlide) {
                           if (!hasOrCanCraftFirework(var0, var1) || !useFireworkRocket(var0, var1, var4, var2)) {
                              if (!var4.landing) {
                                 var4.landing = true;
                                 var4.landingStartTick = var2;
                              }

                              tickLandingApproach(var0, var1, var8, var4, var2);
                              return;
                           }

                           var4.landing = false;
                           var4.unpoweredGlide = false;
                        }

                        var4.landing = false;
                        var4.playerGroundTicks = 0;
                        var4.landingStartTick = 0L;
                        if (var8 != null) {
                           tickCruiseFlight(var0, var1, var8, var4, var2);
                        } else {
                           tickSoloGlideToGround(var0, var1, var4, var2);
                        }
                     } else if (var14) {
                        startFlight(var0, var1, var8, var4, var2, false, null);
                        tickSoloGlideToGround(var0, var1, var4, var2);
                     } else {
                        if (var4.flying) {
                           var4.playerGroundTicks++;
                           if (var8 != null && var4.playerGroundTicks <= 4 && !var4.landing && !var4.unpoweredGlide) {
                              tickCruiseFlight(var0, var1, var8, var4, var2);
                              return;
                           }

                           if (!var4.landing) {
                              var4.landing = true;
                              var4.landingStartTick = var2;
                              var4.landingSpot = null;
                           }

                           tickLandingApproach(var0, var1, var8, var4, var2);
                        }
                     }
                  }
               }
            }
         } else {
            if (var4 != null && var4.flying) {
               var4.customTarget = null;
               landCleanly(var0, var1, var4, var2);
            }
         }
      }
   }

   private static boolean startFlight(
      BoryaEntity var0, class_3218 var1, class_3222 var2, ElytraFlightHelper.FlightState var3, long var4, boolean var6, class_243 var7
   ) {
      if (!var6 || hasOrCanCraftFirework(var0, var1) && var4 >= var3.takeoffBlockedUntilTick && hasOpenAirspaceForElytra(var1, var0.method_24515())) {
         var3.boxedCollisionTicks = 0;
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         var0.stop();
         var0.method_5942().method_6340();
         equipElytraFromBag(var0, var3);
         var3.flying = true;
         var3.landing = false;
         var3.unpoweredGlide = !var6;
         var3.takeoffGraceUntilTick = var4 + 20L;
         var3.wingSide = RNG.nextBoolean() ? 1 : -1;
         var0.method_5875(true);
         var0.field_6017 = 0.0F;
         var0.method_24830(false);
         double var8 = getClearanceAboveGround(var1, var0.method_23317(), var0.method_23318(), var0.method_23321());
         if (var8 < 0.55) {
            var0.method_5814(var0.method_23317(), var0.method_23318() + 0.45, var0.method_23321());
         }

         setFallFlyingState(var0, true);
         if (var6) {
            if (!useFireworkRocket(var0, var1, var3, var4)) {
               landCleanly(var0, var1, var3, var4);
               return false;
            }
         } else {
            var3.boostUntilTick = 0L;
            var3.nextBoostTick = var4 + 20L;
         }

         class_243 var11 = var7 != null ? var7 : (var2 != null ? var2.method_19538().method_1031(0.0, 2.0, 0.0) : null);
         class_243 var10;
         if (var11 != null && var6) {
            class_243 var18 = var11.method_1020(var0.method_19538());
            double var13 = Math.hypot(var18.field_1352, var18.field_1350);
            double var15 = var18.field_1351 > 4.0 ? 0.62 : 0.5;
            var10 = var13 > 0.2 ? new class_243(var18.field_1352 / var13 * 0.58, var15, var18.field_1350 / var13 * 0.58) : new class_243(0.0, var15, 0.0);
         } else if (var6) {
            class_243 var12 = var0.method_5720();
            var10 = new class_243(var12.field_1352 * 0.48, 0.45, var12.field_1350 * 0.48);
         } else {
            class_243 var17 = var0.method_5720();
            var10 = new class_243(var17.field_1352 * 0.35, -0.1, var17.field_1350 * 0.35);
         }

         var0.method_18799(var10);
         var0.field_6037 = true;
         var1.method_14199(class_2398.field_11204, var0.method_23317(), var0.method_23318() + 0.1, var0.method_23321(), 6, 0.25, 0.1, 0.25, 0.03);
         if (var6 && var7 == null && var4 >= var3.nextFlightLineTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
            var3.nextFlightLineTick = var4 + 340L + RNG.nextInt(180);
            AddonSpeech.speakExact(var0, FLIGHT_PHRASES[RNG.nextInt(FLIGHT_PHRASES.length)], "радость", 9, null, var2 != null ? var2.method_33571() : null);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void tickTargetFlight(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, long var3) {
      ensureFlyingFlags(var0, var2, var3);
      class_243 var5 = var2.customTarget;
      if (var5 != null && var3 <= var2.customTargetUntilTick) {
         class_243 var6 = var5.method_1020(var0.method_19538());
         double var7 = var6.method_1033();
         double var9 = Math.hypot(var6.field_1352, var6.field_1350);
         if (!(var7 <= 2.6) && (!(var9 <= 2.3) || !(Math.abs(var6.field_1351) <= 2.8))) {
            class_243 var11 = var9 > 4.5 && var0.method_23318() < var5.field_1351 + 1.5
               ? new class_243(var5.field_1352, var5.field_1351 + 3.0, var5.field_1350)
               : var5;
            class_243 var12 = var11.method_1020(var0.method_19538());
            double var13 = Math.max(0.1, var12.method_1033());
            double var15 = var11.field_1351 - var0.method_23318();
            boolean var17 = var13 > 8.0 || var15 > 1.5 || var3 >= var2.nextCruiseBoostTick;
            if (var17 && var3 >= var2.nextBoostTick && !useFireworkRocket(var0, var1, var2, var3)) {
               var2.customTarget = null;
               var2.unpoweredGlide = true;
               var2.landing = true;
               var2.landingStartTick = var3;
               var2.landingSpot = null;
               if (var3 >= var2.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
                  var2.nextNoFwWarnTick = var3 + 260L;
                  AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, null);
               }

               tickSoloGlideToGround(var0, var1, var2, var3);
            } else {
               boolean var18 = var3 < var2.boostUntilTick;
               double var19 = var18 ? 1.25 : 0.85;
               double var21 = class_3532.method_15350(var13 * 0.16, 0.22, var19);
               class_243 var23 = var12.method_1021(var21 / var13);
               if (!var18 && var23.field_1351 > 0.04) {
                  var23 = new class_243(var23.field_1352, -0.02, var23.field_1350);
               }

               class_243 var24 = var0.method_18798();
               double var25 = var18 ? 0.34 : 0.26;
               double var27 = var24.field_1352 + (var23.field_1352 - var24.field_1352) * var25;
               double var29 = var24.field_1351 + (var23.field_1351 - var24.field_1351) * var25;
               double var31 = var24.field_1350 + (var23.field_1350 - var24.field_1350) * var25;
               boolean var33 = !hasCeilingClearance(var1, var0.method_24515(), 4);
               if ((!var0.field_5992 || !(var0.method_18798().field_1351 >= -0.05)) && (!var0.field_5976 || !var33)) {
                  if (var0.field_5976) {
                     var2.boxedCollisionTicks++;
                  } else {
                     var2.boxedCollisionTicks = Math.max(0, var2.boxedCollisionTicks - 1);
                  }
               } else {
                  var2.boxedCollisionTicks += 2;
               }

               if (var2.boxedCollisionTicks >= 8) {
                  var2.boxedCollisionTicks = 0;
                  var2.takeoffBlockedUntilTick = var3 + 80L;
                  var2.customTarget = null;
                  landCleanly(var0, var1, var2, var3);
               } else {
                  if (var0.field_5976 && hasCeilingClearance(var1, var0.method_24515(), 2)) {
                     var29 = Math.max(var29, 0.48);
                  }

                  applyFlightMotionAndPose(var0, var1, var27, var29, var31, var18, var3);
               }
            }
         } else {
            var2.customTarget = null;
            landCleanly(var0, var1, var2, var3);
         }
      } else {
         var2.customTarget = null;
         landCleanly(var0, var1, var2, var3);
      }
   }

   private static void tickCruiseFlight(BoryaEntity var0, class_3218 var1, class_3222 var2, ElytraFlightHelper.FlightState var3, long var4) {
      ensureFlyingFlags(var0, var3, var4);
      class_243 var6 = var2.method_19538();
      class_243 var7 = var3.lastPlayerRealVel != null ? var3.lastPlayerRealVel : class_243.field_1353;
      double var8 = Math.hypot(var7.field_1352, var7.field_1350);
      class_243 var10;
      if (var8 > 0.18) {
         var10 = new class_243(var7.field_1352 / var8, 0.0, var7.field_1350 / var8);
         var3.lastFlightFwd = var10;
      } else if (var3.lastFlightFwd != null) {
         var10 = var3.lastFlightFwd;
      } else {
         class_243 var11 = var2.method_5720();
         double var12 = Math.hypot(var11.field_1352, var11.field_1350);
         var10 = var12 > 0.05 ? new class_243(var11.field_1352 / var12, 0.0, var11.field_1350 / var12) : new class_243(0.0, 0.0, 1.0);
         var3.lastFlightFwd = var10;
      }

      class_243 var41 = new class_243(-var10.field_1350, 0.0, var10.field_1352);
      double var42 = Math.sin(var4 * 0.075) * 0.32;
      double var14 = 2.6 * var3.wingSide;
      double var16 = -2.2;
      class_243 var18 = var6.method_1019(var41.method_1021(var14))
         .method_1019(var10.method_1021(var16))
         .method_1019(var7.method_1021(1.8))
         .method_1031(0.0, 0.7 + var42, 0.0);
      double var19 = getSafeFlightFloorY(var1, var18.field_1352, var18.field_1350, var18.field_1351);
      if (var18.field_1351 < var19 + 2.8) {
         var18 = new class_243(var18.field_1352, var19 + 2.8, var18.field_1350);
      }

      class_243 var21 = var18.method_1020(var0.method_19538());
      double var22 = var21.method_1033();
      if (!(var22 > 95.0) || CoreBugFixHooks.isAutoTeleportDisabled(var0, var2)) {
         double var43 = var18.field_1351 - var0.method_23318();
         boolean var26 = var22 > 11.0
            || var8 > 0.85 && var22 > 5.5
            || var43 > 2.2 && var22 > 3.5
            || var0.method_23318() < var19 + 4.2
            || var4 >= var3.nextCruiseBoostTick;
         if (var26 && var4 >= var3.nextBoostTick && !useFireworkRocket(var0, var1, var3, var4)) {
            var3.unpoweredGlide = true;
            var3.landing = true;
            var3.landingStartTick = var4;
            if (var4 >= var3.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
               var3.nextNoFwWarnTick = var4 + 300L;
               AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, var2.method_33571());
            }

            tickLandingApproach(var0, var1, var2, var3, var4);
         } else {
            boolean var45 = var4 < var3.boostUntilTick;
            double var28 = var7.method_1033();
            class_243 var30;
            if (var22 > 0.4) {
               double var47 = var45 ? 2.1 : 1.6;
               double var33 = Math.min(var47, var22 * 0.16);
               class_243 var35 = var21.method_1021(1.0 / var22);
               double var36 = class_3532.method_15350(var22 / 9.0, 0.12, 1.0);
               class_243 var38 = var7.method_1021(1.0 - var36 * 0.45).method_1019(var35.method_1021(var33));
               double var39 = var38.method_1033();
               if (var39 > var47) {
                  var38 = var38.method_1021(var47 / var39);
               }

               var30 = var38;
            } else {
               var30 = var28 > 0.12 ? var7 : class_243.field_1353;
            }

            if (!var45 && var30.field_1351 > 0.02) {
               var30 = new class_243(var30.field_1352, -0.025, var30.field_1350);
            }

            var30 = applyObstacleAvoidance(var0, var1, var30, var3, var4, false);
            class_243 var48 = var0.method_18798();
            double var32 = var45 ? 0.28 : 0.19;
            double var34 = var48.field_1352 + (var30.field_1352 - var48.field_1352) * var32;
            double var49 = var48.field_1351 + (var30.field_1351 - var48.field_1351) * var32;
            double var50 = var48.field_1350 + (var30.field_1350 - var48.field_1350) * var32;
            boolean var40 = !hasCeilingClearance(var1, var0.method_24515(), 4);
            if ((!var0.field_5992 || !(var0.method_18798().field_1351 >= -0.05)) && (!var0.field_5976 || !var40)) {
               if (var0.field_5976) {
                  var3.boxedCollisionTicks++;
               } else {
                  var3.boxedCollisionTicks = Math.max(0, var3.boxedCollisionTicks - 1);
               }
            } else {
               var3.boxedCollisionTicks += 2;
            }

            if (var3.boxedCollisionTicks >= 8) {
               var3.boxedCollisionTicks = 0;
               var3.takeoffBlockedUntilTick = var4 + 80L;
               var3.customTarget = null;
               landCleanly(var0, var1, var3, var4);
            } else {
               if (var4 < var3.takeoffGraceUntilTick && var45 && var49 < 0.18 && !var40) {
                  var49 = Math.max(var49, 0.22);
               }

               if (var0.field_5976 && hasCeilingClearance(var1, var0.method_24515(), 2)) {
                  var49 = Math.max(var49, 0.38);
               }

               applyFlightMotionAndPose(var0, var1, var34, var49, var50, var45, var4);
               if (var4 >= var3.nextFlightLineTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
                  var3.nextFlightLineTick = var4 + 260L + RNG.nextInt(180);
                  AddonSpeech.speakExact(var0, FLIGHT_PHRASES[RNG.nextInt(FLIGHT_PHRASES.length)], "радость", 9, null, var2.method_33571());
               }
            }
         }
      } else if (useFireworkRocket(var0, var1, var3, var4)) {
         class_243 var24 = var6.method_1019(var41.method_1021(var14)).method_1019(var10.method_1021(-6.5));
         double var25 = getSafeFlightFloorY(var1, var24.field_1352, var24.field_1350, var6.field_1351);
         double var27 = Math.max(var6.field_1351 + 1.8, var25 + 7.5);
         double var29 = PortalAndDimensionHelper.isNether(var1) ? 118.0 : var1.method_31600() - 8.0;
         var27 = Math.min(var27, var29);
         class_2338 var31 = class_2338.method_49637(var24.field_1352, var27, var24.field_1350);
         if (isSolidOrHazardous(var1, var31) || isSolidOrHazardous(var1, var31.method_10084())) {
            var24 = var6;
            var27 = Math.min(var6.field_1351 + 0.5, var29);
         }

         var0.method_5859(var24.field_1352, var27, var24.field_1350);
         var0.method_18800(var7.field_1352, Math.max(var7.field_1351, 0.02), var7.field_1350);
         var0.field_6037 = true;
      } else {
         var3.unpoweredGlide = true;
         var3.landing = true;
         var3.landingStartTick = var4;
         if (var4 >= var3.nextNoFwWarnTick && !var0.неДоРазговоров() && !var0.bubble().говорит()) {
            var3.nextNoFwWarnTick = var4 + 300L;
            AddonSpeech.speakExact(var0, "Фейерверки кончились, планирую на посадку!", "спокойно", 3, null, null);
         }

         tickLandingApproach(var0, var1, var2, var3, var4);
      }
   }

   private static boolean hasOrCanCraftFirework(BoryaEntity var0, class_3218 var1) {
      return countItem(var0, fireworkItem()) > 0 ? true : tryCraftFireworks(var0, var1, false) > 0 && countItem(var0, fireworkItem()) > 0;
   }

   private static boolean useFireworkRocket(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, long var3) {
      class_1799 var5 = takeOneFireworkStack(var0);
      if (var5.method_7960()) {
         tryCraftFireworks(var0, var1, false);
         var5 = takeOneFireworkStack(var0);
         if (var5.method_7960()) {
            return false;
         }
      }

      class_9284 var6 = (class_9284)var5.method_57824(class_9334.field_49616);
      int var7 = var6 != null ? class_3532.method_15340(var6.comp_2391(), 1, 3) : 1;
      if (!var2.holdingRocketOffhand) {
         var2.savedOffhandBeforeRocket = var0.method_6079().method_7972();
         var2.holdingRocketOffhand = true;
      }

      var0.method_6122(class_1268.field_5810, new class_1799(fireworkItem(), 1));
      var0.method_6104(class_1268.field_5810);
      var2.rocketPropUntilTick = var3 + 16L;
      class_1799 var8 = new class_1799(fireworkItem(), 1);
      var8.method_57379(class_9334.field_49616, new class_9284(var7, List.of()));
      class_1671 var9 = new class_1671(var1, var8, var0);
      var1.method_8649(var9);
      var1.method_14199(class_2398.field_11248, var0.method_23317(), var0.method_23318() + 0.3, var0.method_23321(), 10, 0.16, 0.16, 0.16, 0.08);
      var2.unpoweredGlide = false;
      var2.boostUntilTick = var3 + 18L + var7 * 10L;
      var2.nextBoostTick = var3 + 30L + var7 * 12L;
      var2.nextCruiseBoostTick = var3 + 50L + var7 * 14L;
      MinecraftServer var10 = var1.method_8503();
      if (var10 != null) {
         AddonSkillsData.get(var10).addXp(var10, AddonBranch.END, 4);
      }

      return true;
   }

   private static class_1799 takeOneFireworkStack(BoryaEntity var0) {
      class_1792 var1 = fireworkItem();
      class_1263 var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.method_5439(); var3++) {
            class_1799 var4 = var2.method_5438(var3);
            if (!var4.method_7960() && var4.method_31574(var1)) {
               class_1799 var5 = var4.method_7971(1);
               if (var4.method_7960()) {
                  var2.method_5447(var3, class_1799.field_8037);
               }

               var2.method_5431();
               return var5;
            }
         }
      }

      class_1799 var6 = var0.method_6047();
      if (!var6.method_7960() && var6.method_31574(var1)) {
         return var6.method_7971(1);
      }

      ElytraFlightHelper.FlightState var7 = STATES.get(var0.method_5667());
      if (var7 != null && var7.holdingRocketOffhand) {
         if (var7.savedOffhandBeforeRocket != null && !var7.savedOffhandBeforeRocket.method_7960() && var7.savedOffhandBeforeRocket.method_31574(var1)) {
            return var7.savedOffhandBeforeRocket.method_7971(1);
         }
      } else {
         class_1799 var8 = var0.method_6079();
         if (!var8.method_7960() && var8.method_31574(var1)) {
            return var8.method_7971(1);
         }
      }

      return class_1799.field_8037;
   }

   private static void restoreRocketOffhand(BoryaEntity var0, ElytraFlightHelper.FlightState var1) {
      if (var1 != null && var1.holdingRocketOffhand) {
         class_1799 var2 = var1.savedOffhandBeforeRocket != null ? var1.savedOffhandBeforeRocket : class_1799.field_8037;
         if (var0.method_6079().method_31574(fireworkItem()) || var0.method_6079().method_7960()) {
            var0.method_6122(class_1268.field_5810, var2);
         } else if (!var2.method_7960()) {
            class_1799 var3 = var0.stow(var2.method_7972());
            if (!var3.method_7960()) {
               var0.method_5775(var3);
            }
         }

         var1.savedOffhandBeforeRocket = class_1799.field_8037;
         var1.holdingRocketOffhand = false;
         var1.rocketPropUntilTick = 0L;
      }
   }

   private static void tickLandingApproach(BoryaEntity var0, class_3218 var1, class_3222 var2, ElytraFlightHelper.FlightState var3, long var4) {
      ensureFlyingFlags(var0, var3, var4);
      double var6 = getClearanceAboveGround(var1, var0.method_23317(), var0.method_23318(), var0.method_23321());
      long var8 = var4 - var3.landingStartTick;
      boolean var10 = var8 > 55L && var6 <= 5.0 && var0.method_23318() > var1.method_31607() + 4;
      if (!var0.method_24828() && !var0.method_5799() && !(var6 <= 1.75) && !var10) {
         if (var3.landingSpot == null) {
            if (var2 != null && var0.method_5858(var2) <= 900.0) {
               class_243 var29 = var2.method_19538();
               class_243 var12 = var0.method_19538().method_1020(var29);
               double var13 = Math.hypot(var12.field_1352, var12.field_1350);
               double var15 = var13 > 0.2 ? var12.field_1352 / var13 * 2.2 : 2.2;
               double var17 = var13 > 0.2 ? var12.field_1350 / var13 * 2.2 : 0.0;
               double var19 = var29.field_1352 + var15;
               double var21 = var29.field_1350 + var17;
               double var23 = getSafeFlightFloorY(var1, var19, var21, var29.field_1351);
               var3.landingSpot = new class_243(var19, var23 + 0.25, var21);
            } else {
               double var11 = getSafeFlightFloorY(var1, var0.method_23317(), var0.method_23321(), var0.method_23318());
               var3.landingSpot = new class_243(var0.method_23317(), var11 + 0.25, var0.method_23321());
            }
         }

         class_243 var30 = var3.landingSpot.method_1020(var0.method_19538());
         double var31 = Math.hypot(var30.field_1352, var30.field_1350);
         double var14 = Math.min(0.85, var31 * 0.16);
         double var16 = var31 > 0.25 ? var30.field_1352 / var31 * var14 : 0.0;
         double var18 = var31 > 0.25 ? var30.field_1350 / var31 * var14 : 0.0;
         double var20 = var6 > 7.0 ? -0.4 : (var6 > 3.0 ? -0.28 : -0.2);
         class_243 var22 = var0.method_18798();
         double var32 = var22.field_1352 + (var16 - var22.field_1352) * 0.3;
         double var25 = var22.field_1351 + (var20 - var22.field_1351) * 0.3;
         double var27 = var22.field_1350 + (var18 - var22.field_1350) * 0.3;
         applyFlightMotionAndPose(var0, var1, var32, var25, var27, false, var4);
      } else {
         landCleanly(var0, var1, var3, var4);
      }
   }

   private static void tickSoloGlideToGround(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, long var3) {
      ensureFlyingFlags(var0, var2, var3);
      double var5 = getClearanceAboveGround(var1, var0.method_23317(), var0.method_23318(), var0.method_23321());
      if (!var0.method_24828() && !var0.method_5799() && !(var5 <= 1.15)) {
         class_243 var7 = var0.method_18798();
         double var8 = Math.hypot(var7.field_1352, var7.field_1350);
         double var10 = var8 > 0.15 ? var7.field_1352 * 0.96 : var0.method_5720().field_1352 * 0.35;
         double var12 = var8 > 0.15 ? var7.field_1350 * 0.96 : var0.method_5720().field_1350 * 0.35;
         double var14 = -0.18;
         applyFlightMotionAndPose(var0, var1, var10, var14, var12, false, var3);
      } else {
         landCleanly(var0, var1, var2, var3);
      }
   }

   private static void ensureFlyingFlags(BoryaEntity var0, ElytraFlightHelper.FlightState var1, long var2) {
      var0.field_6017 = 0.0F;
      var0.method_5875(true);
      var0.method_5942().method_6340();
      if (!var0.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
         equipElytraFromBag(var0, var1);
      }

      if (var2 < var1.takeoffGraceUntilTick) {
         var0.method_24830(false);
      }

      setFallFlyingState(var0, true);
   }

   private static class_243 applyObstacleAvoidance(
      BoryaEntity var0, class_3218 var1, class_243 var2, ElytraFlightHelper.FlightState var3, long var4, boolean var6
   ) {
      double var7 = Math.hypot(var2.field_1352, var2.field_1350);
      double var9 = var2.field_1352;
      double var11 = var2.field_1351;
      double var13 = var2.field_1350;
      if (var7 > 0.08) {
         double var15 = var9 / var7;
         double var17 = var13 / var7;
         boolean var19 = false;

         for (double var23 : new double[]{1.8, 3.8, 6.5}) {
            double var25 = var0.method_23317() + var15 * var23;
            double var27 = var0.method_23318() + var11 * (var23 / Math.max(0.3, var7));
            double var29 = var0.method_23321() + var17 * var23;
            class_2338 var31 = class_2338.method_49637(var25, var27, var29);
            if (isSolidOrHazardous(var1, var31) || isSolidOrHazardous(var1, var31.method_10084())) {
               var19 = true;
               break;
            }
         }

         if (var19) {
            var11 = Math.max(var11 + 0.28, 0.42);
            class_2338 var34 = class_2338.method_49637(var0.method_23317() + var15 * 1.6, var0.method_23318() + 0.5, var0.method_23321() + var17 * 1.6);
            if (isSolidOrHazardous(var1, var34)) {
               double var35 = -var17 * var3.wingSide * 0.35;
               double var36 = var15 * var3.wingSide * 0.35;
               var9 = var9 * 0.55 + var35;
               var13 = var13 * 0.55 + var36;
            }
         }
      }

      if (!var6) {
         double var32 = getClearanceAboveGround(var1, var0.method_23317(), var0.method_23318(), var0.method_23321());
         if (var32 < 2.4) {
            var11 = Math.max(var11, 0.26 + (2.4 - var32) * 0.14);
         }
      }

      double var33 = PortalAndDimensionHelper.isNether(var1) ? 118.0 : var1.method_31600() - 4.0;
      if (var0.method_23318() > var33 && var11 > 0.0) {
         var11 = -0.1;
      }

      return new class_243(var9, var11, var13);
   }

   private static void applyFlightMotionAndPose(BoryaEntity var0, class_3218 var1, double var2, double var4, double var6, boolean var8, long var9) {
      var0.method_18800(var2, var4, var6);
      var0.field_6037 = true;
      double var11 = Math.hypot(var2, var6);
      if (var11 > 0.04) {
         float var13 = (float)(Math.toDegrees(Math.atan2(var6, var2)) - 90.0);
         float var14 = class_3532.method_15363((float)(-Math.toDegrees(Math.atan2(var4, Math.max(0.08, var11)))), -48.0F, 48.0F);
         float var15 = approachAngle(var0.method_36454(), var13, 18.0F);
         float var16 = approachAngle(var0.field_6283, var15, 11.0F);
         float var17 = approachAngle(var0.method_36455(), var14, 12.0F);
         var0.method_36456(var15);
         var0.field_6241 = var15;
         var0.field_6283 = var16;
         var0.method_36457(var17);
         class_243 var18 = var0.method_33571().method_1031(var2 * 8.0, var4 * 8.0, var6 * 8.0);
         var0.eyes().смотреть(var18, false);
         if (var0.eyes() instanceof EyesPitchAccessor var20) {
            var20.boryaaddon$forceHeadPitch(var17);
         }
      }

      if (var8) {
         double var21 = var0.method_23317() - var2 * 0.65;
         double var23 = var0.method_23318() + 0.35 - var4 * 0.65;
         double var25 = var0.method_23321() - var6 * 0.65;
         var1.method_14199(class_2398.field_11248, var21, var23, var25, 3, 0.12, 0.12, 0.12, 0.03);
         if (var9 % 2L == 0L) {
            var1.method_14199(class_2398.field_11251, var21, var23, var25, 1, 0.08, 0.08, 0.08, 0.01);
         }
      } else if (var9 % 6L == 0L && var11 > 0.6) {
         double var22 = var0.method_23317() - var2 * 0.7;
         double var24 = var0.method_23318() + 0.3;
         double var26 = var0.method_23321() - var6 * 0.7;
         var1.method_14199(class_2398.field_11204, var22, var24, var26, 1, 0.18, 0.08, 0.18, 0.005);
      }
   }

   private static float approachAngle(float var0, float var1, float var2) {
      float var3 = class_3532.method_15393(var1 - var0);
      if (var3 > var2) {
         var3 = var2;
      } else if (var3 < -var2) {
         var3 = -var2;
      }

      return var0 + var3;
   }

   private static void landCleanly(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, long var3) {
      restoreRocketOffhand(var0, var2);
      var2.flying = false;
      var2.landing = false;
      var2.unpoweredGlide = false;
      var2.customTarget = null;
      var2.customTargetUntilTick = 0L;
      var2.landingSpot = null;
      var2.lastFlightFwd = null;
      var2.playerGroundTicks = 0;
      var2.safeLandingUntilTick = var3 + 60L;
      setFallFlyingState(var0, false);
      var0.method_5875(false);
      var0.field_6017 = 0.0F;
      class_243 var5 = var0.method_18798();
      var0.method_18800(var5.field_1352 * 0.3, Math.min(var5.field_1351, 0.0), var5.field_1350 * 0.3);
      var0.field_6037 = true;
      double var6 = getClearanceAboveGround(var1, var0.method_23317(), var0.method_23318(), var0.method_23321());
      if (var6 > 2.2) {
         var0.method_6092(new class_1293(class_1294.field_5906, 60, 0, true, false));
      }

      class_3222 var8 = findNearestPlayer(var1, var0, 24.0);
      restoreChestplate(var0, var1, var2, var8);
   }

   private static void setFallFlyingState(BoryaEntity var0, boolean var1) {
      if (var0 instanceof BoryaFlightAccessor var2) {
         var2.boryaaddon$setFallFlying(var1);
      }
   }

   private static boolean isSolidOrHazardous(class_3218 var0, class_2338 var1) {
      if (var1.method_10264() >= var0.method_31607() && var1.method_10264() < var0.method_31600()) {
         class_2680 var2 = var0.method_8320(var1);
         return !var2.method_26227().method_15769() ? true : !var2.method_26220(var0, var1).method_1110();
      } else {
         return false;
      }
   }

   private static double getClearanceAboveGround(class_3218 var0, double var1, double var3, double var5) {
      int var7 = class_3532.method_15357(var1);
      int var8 = class_3532.method_15357(var5);
      int var9 = class_3532.method_15357(var3);
      int var10 = Math.max(var0.method_31607(), var9 - 16);
      class_2339 var11 = new class_2339();

      for (int var12 = var9; var12 >= var10; var12--) {
         var11.method_10103(var7, var12, var8);
         class_2680 var13 = var0.method_8320(var11);
         if (!var13.method_26227().method_15769() || !var13.method_26220(var0, var11).method_1110()) {
            return Math.max(0.0, var3 - (var12 + 1));
         }
      }

      return 16.0;
   }

   private static double getSafeFlightFloorY(class_3218 var0, double var1, double var3, double var5) {
      int var7 = class_3532.method_15357(var1);
      int var8 = class_3532.method_15357(var3);
      if (!var0.method_8393(var7 >> 4, var8 >> 4)) {
         return var5 - 4.0;
      }

      if (!PortalAndDimensionHelper.isNether(var0)) {
         int var9 = var0.method_8624(class_2903.field_13197, var7, var8);
         if (var9 > var0.method_31607() + 1) {
            return var9;
         }
      }

      int var14 = class_3532.method_15340(class_3532.method_15357(var5), var0.method_31607() + 2, var0.method_31600() - 2);
      int var10 = Math.max(var0.method_31607(), var14 - 24);
      class_2339 var11 = new class_2339();

      for (int var12 = var14; var12 >= var10; var12--) {
         var11.method_10103(var7, var12, var8);
         class_2680 var13 = var0.method_8320(var11);
         if (!var13.method_26227().method_15769() || !var13.method_26220(var0, var11).method_1110()) {
            return var12 + 1;
         }
      }

      return Math.max(var0.method_31607() + 8.0, var5 - 12.0);
   }

   private static void tickFirstFireworkReaction(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, long var3) {
      if (var2.blastReactAtTick > 0L && var3 >= var2.blastReactAtTick) {
         var2.blastReactAtTick = 0L;
         if (SEEN_FIREWORK_BLAST.add(var0.method_5667())) {
            var0.eyes().лицоРеплики(9, 4.0F);
            AddonSpeech.speakExact(
               var0,
               "БАБАХ!! Вау, какое красивое!! Я чуть с лап не свалился от испуга, а это разноцветные искорки в небе!!",
               "радость",
               9,
               "CELEBRATE_HOP",
               var2.blastPos
            );
         }
      }

      if (!SEEN_FIREWORK_LAUNCH.contains(var0.method_5667())) {
         List var5 = var1.method_8390(class_1671.class, var0.method_5829().method_1014(24.0), var1x -> var1x.method_5805() && var1x.method_24921() != var0);
         if (!var5.isEmpty()) {
            class_1671 var6 = (class_1671)var5.get(0);
            SEEN_FIREWORK_LAUNCH.add(var0.method_5667());
            var2.blastPos = var6.method_19538().method_1031(0.0, 6.0, 0.0);
            var2.blastReactAtTick = var3 + 26L;
            var0.eyes().вздрогнуть(var6.method_19538(), 40);
            AddonSpeech.speakExact(
               var0, "ОЙ!! ЧТО ЭТО ПОЛЕТЕЛО В НЕБО СО СВИСТОМ?! Оно шипит как крипер с крыльями!!", "испуг", 5, "SHOCK_BACK", var6.method_19538()
            );
         }
      }
   }

   private static boolean isUsableElytra(class_1799 var0) {
      return var0 != null && !var0.method_7960() && var0.method_31574(class_1802.field_8833) && class_1770.method_7804(var0);
   }

   private static boolean hasElytra(BoryaEntity var0) {
      if (isUsableElytra(var0.method_6118(class_1304.field_6174))) {
         return true;
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            if (isUsableElytra(var1.method_5438(var2))) {
               return true;
            }
         }
      }

      return false;
   }

   private static void equipElytraFromBag(BoryaEntity var0, ElytraFlightHelper.FlightState var1) {
      class_1799 var2 = var0.method_6118(class_1304.field_6174);
      if (!isUsableElytra(var2)) {
         class_1263 var3 = var0.bag();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.method_5439(); var4++) {
               class_1799 var5 = var3.method_5438(var4);
               if (isUsableElytra(var5)) {
                  if (var1.savedChestplate != null && !var1.savedChestplate.method_7960()) {
                     if (!var2.method_7960()) {
                        int var6 = AddonBoryaState.mainBagLimit(var3);
                        var0.method_5673(class_1304.field_6174, var5.method_7972());
                        if (var4 < var6 && var3.method_5437(var4, var2)) {
                           var3.method_5447(var4, var2.method_7972());
                        } else {
                           var3.method_5447(var4, class_1799.field_8037);
                           AddonBoryaState.stowOrDrop(var0, var2.method_7972());
                        }

                        var3.method_5431();
                        return;
                     }
                  } else {
                     var1.savedChestplate = var2.method_7960() ? class_1799.field_8037 : var2.method_7972();
                  }

                  var0.method_5673(class_1304.field_6174, var5.method_7972());
                  var3.method_5447(var4, class_1799.field_8037);
                  var3.method_5431();
                  return;
               }
            }
         }
      }
   }

   private static void restoreChestplate(BoryaEntity var0, class_3218 var1, ElytraFlightHelper.FlightState var2, class_3222 var3) {
      if (var2.savedChestplate != null && !var2.savedChestplate.method_7960()) {
         class_1799 var4 = var0.method_6118(class_1304.field_6174);
         if (var4.method_31574(class_1802.field_8833)) {
            class_1263 var8 = var0.bag();
            if (var8 != null) {
               int var6 = AddonBoryaState.mainBagLimit(var8);

               for (int var7 = 0; var7 < var6; var7++) {
                  if (var8.method_5438(var7).method_7960() && var8.method_5437(var7, var4)) {
                     var8.method_5447(var7, var4.method_7972());
                     var8.method_5431();
                     var0.method_5673(class_1304.field_6174, var2.savedChestplate.method_7972());
                     var2.savedChestplate = class_1799.field_8037;
                     return;
                  }
               }
            }

            var0.method_5673(class_1304.field_6174, var2.savedChestplate.method_7972());
            var2.savedChestplate = class_1799.field_8037;
            if (var3 != null && var3.method_31548().method_7394(var4.method_7972())) {
               AddonSpeech.speakExact(var0, "Мешок полон, передал элитры тебе в рюкзак и надел свой нагрудник!", "спокойно", 3, null, var3.method_33571());
            } else {
               var1.method_8649(new class_1542(var1, var0.method_23317(), var0.method_23318() + 0.4, var0.method_23321(), var4.method_7972()));
               AddonSpeech.speakExact(var0, "Мешок полон, аккуратно скинул элитры рядом и надел нагрудник!", "спокойно", 3, null, null);
            }
         } else {
            class_1799 var5 = var2.savedChestplate.method_7972();
            var2.savedChestplate = class_1799.field_8037;
            if (!addToBag(var0, var5) && (var3 == null || !var3.method_31548().method_7394(var5))) {
               var1.method_8649(new class_1542(var1, var0.method_23317(), var0.method_23318() + 0.4, var0.method_23321(), var5));
            }
         }
      }
   }

   private static int tryCraftFireworks(BoryaEntity var0, class_3218 var1, boolean var2) {
      int var3 = countItem(var0, class_1802.field_8407);
      int var4 = countItem(var0, class_1802.field_8054);
      if (var2 && (var3 < 2 || var4 < 2)) {
         pullIngredientsFromNearbyChests(var1, var0, 12);
         var3 = countItem(var0, class_1802.field_8407);
         var4 = countItem(var0, class_1802.field_8054);
      }

      int var5 = Math.min(6, Math.min(var3, var4));
      if (var5 <= 0) {
         return 0;
      }

      if (takeItem(var0, class_1802.field_8407, var5) && takeItem(var0, class_1802.field_8054, var5)) {
         int var6 = var5 * 3;
         class_1799 var7 = new class_1799(fireworkItem(), var6);
         if (!addToBag(var0, var7)) {
            var1.method_8649(new class_1542(var1, var0.method_23317(), var0.method_23318() + 0.3, var0.method_23321(), var7));
         }

         return var6;
      } else {
         return 0;
      }
   }

   private static void pullIngredientsFromNearbyChests(class_3218 var0, BoryaEntity var1, int var2) {
      class_2338 var3 = var1.method_24515();
      int var4 = Math.max(0, 6 - countItem(var1, class_1802.field_8407));
      int var5 = Math.max(0, 6 - countItem(var1, class_1802.field_8054));
      if (var4 > 0 || var5 > 0) {
         for (int var6 = -var2; var6 <= var2 && (var4 > 0 || var5 > 0); var6++) {
            for (int var7 = -3; var7 <= 3 && (var4 > 0 || var5 > 0); var7++) {
               for (int var8 = -var2; var8 <= var2 && (var4 > 0 || var5 > 0); var8++) {
                  class_2338 var9 = var3.method_10069(var6, var7, var8);
                  if (var0.method_8477(var9) && !CoreBugFixHooks.isChestProtectedLevel(var0, var9)) {
                     class_1263 var10 = ChestSortLogic.resolveContainer(var0, var9);
                     if (var10 != null) {
                        if (var4 > 0) {
                           pullOneType(var10, var1, class_1802.field_8407, var4);
                           var4 = Math.max(0, 6 - countItem(var1, class_1802.field_8407));
                        }

                        if (var5 > 0) {
                           pullOneType(var10, var1, class_1802.field_8054, var5);
                           var5 = Math.max(0, 6 - countItem(var1, class_1802.field_8054));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void pullOneType(class_1263 var0, BoryaEntity var1, class_1792 var2, int var3) {
      int var4 = 0;

      for (int var5 = 0; var5 < var0.method_5439() && var4 < var3; var5++) {
         class_1799 var6 = var0.method_5438(var5);
         if (var6.method_31574(var2)) {
            int var7 = Math.min(var3 - var4, var6.method_7947());
            class_1799 var8 = var6.method_7971(var7);
            if (!addToBag(var1, var8)) {
               var6.method_7933(var7);
               break;
            }

            var4 += var7;
         }
      }

      if (var4 > 0) {
         var0.method_5431();
      }
   }

   private static int countItem(BoryaEntity var0, class_1792 var1) {
      int var2 = 0;
      if (var0.method_6047().method_31574(var1)) {
         var2 += var0.method_6047().method_7947();
      }

      ElytraFlightHelper.FlightState var3 = STATES.get(var0.method_5667());
      boolean var4 = var3 != null && var3.holdingRocketOffhand && var1 == fireworkItem();
      if (!var4 && var0.method_6079().method_31574(var1)) {
         var2 += var0.method_6079().method_7947();
      }

      class_1263 var5 = var0.bag();
      if (var5 != null) {
         for (int var6 = 0; var6 < var5.method_5439(); var6++) {
            class_1799 var7 = var5.method_5438(var6);
            if (var7.method_31574(var1)) {
               var2 += var7.method_7947();
            }
         }
      }

      return var2;
   }

   private static int countPlayerItem(class_3222 var0, class_1792 var1) {
      int var2 = 0;
      class_1661 var3 = var0.method_31548();

      for (int var4 = 0; var4 < var3.method_5439(); var4++) {
         class_1799 var5 = var3.method_5438(var4);
         if (var5.method_31574(var1)) {
            var2 += var5.method_7947();
         }
      }

      return var2;
   }

   private static boolean takeItem(BoryaEntity var0, class_1792 var1, int var2) {
      if (countItem(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;
      class_1263 var4 = var0.bag();
      if (var4 != null) {
         for (int var5 = 0; var5 < var4.method_5439() && var3 > 0; var5++) {
            class_1799 var6 = var4.method_5438(var5);
            if (var6.method_31574(var1)) {
               int var7 = Math.min(var3, var6.method_7947());
               var6.method_7934(var7);
               if (var6.method_7960()) {
                  var4.method_5447(var5, class_1799.field_8037);
               }

               var3 -= var7;
            }
         }

         var4.method_5431();
      }

      if (var3 > 0 && var0.method_6047().method_31574(var1)) {
         int var8 = Math.min(var3, var0.method_6047().method_7947());
         var0.method_6047().method_7934(var8);
         var3 -= var8;
      }

      ElytraFlightHelper.FlightState var9 = STATES.get(var0.method_5667());
      boolean var10 = var9 != null && var9.holdingRocketOffhand && var1 == fireworkItem();
      if (var3 > 0 && !var10 && var0.method_6079().method_31574(var1)) {
         int var11 = Math.min(var3, var0.method_6079().method_7947());
         var0.method_6079().method_7934(var11);
         var3 -= var11;
      }

      return var3 == 0;
   }

   private static boolean addToBag(BoryaEntity var0, class_1799 var1) {
      class_1263 var2 = var0.bag();
      if (var2 != null && !var1.method_7960()) {
         int var3 = AddonBoryaState.mainBagLimit(var2);

         for (int var4 = 0; var4 < var3; var4++) {
            class_1799 var5 = var2.method_5438(var4);
            if (!var5.method_7960() && class_1799.method_31577(var5, var1) && var5.method_7947() + var1.method_7947() <= var5.method_7914()) {
               var5.method_7933(var1.method_7947());
               var2.method_5431();
               return true;
            }
         }

         for (int var6 = 0; var6 < var3; var6++) {
            if (var2.method_5438(var6).method_7960() && var2.method_5437(var6, var1)) {
               var2.method_5447(var6, var1);
               var2.method_5431();
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static class_243 getPlayerRealVelocity(class_3222 var0, ElytraFlightHelper.FlightState var1, long var2) {
      class_243 var4 = var0.method_19538();
      class_243 var5 = var0.method_60478();
      class_243 var6 = var5;
      if (var6.method_1027() < 1.0E-4 && var1.lastPlayerPos != null && var1.lastPlayerPosTick > 0L) {
         long var7 = var2 - var1.lastPlayerPosTick;
         if (var7 >= 1L && var7 <= 4L) {
            var6 = var4.method_1020(var1.lastPlayerPos).method_1021(1.0 / var7);
         }
      }

      if (var6.method_1027() < 1.0E-4) {
         var6 = var0.method_18798();
      }

      var1.lastPlayerPos = var4;
      var1.lastPlayerPosTick = var2;
      var1.lastPlayerRealVel = var6;
      return var6;
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var1);
      double var5 = var2 * var2;
      if (var4 != null) {
         for (class_3222 var15 : var0.method_18456()) {
            if (var15 != null && var4.equals(var15.method_5667()) && !var15.method_7325() && var15.method_5805() && var1.method_5858(var15) <= var5) {
               return var15;
            }
         }

         return null;
      } else {
         class_3222 var7 = null;
         double var8 = var5;

         for (class_3222 var11 : var0.method_18456()) {
            if (!var11.method_7325() && var11.method_5805()) {
               double var12 = var1.method_5858(var11);
               if (var12 <= var8) {
                  var8 = var12;
                  var7 = var11;
               }
            }
         }

         return var7;
      }
   }

   private static final class FlightState {
      boolean elytraEnabled = true;
      boolean flying = false;
      boolean landing = false;
      boolean unpoweredGlide = false;
      int wingSide = 1;
      int playerGroundTicks = 0;
      long takeoffGraceUntilTick = 0L;
      long landingStartTick = 0L;
      long safeLandingUntilTick = 0L;
      long nextBoostTick = 0L;
      long boostUntilTick = 0L;
      long nextCruiseBoostTick = 0L;
      long nextNoFwWarnTick = 0L;
      long nextFlightLineTick = 0L;
      long nextCraftCheckTick = 0L;
      long nextShareTick = 0L;
      long blastReactAtTick = 0L;
      class_243 blastPos = null;
      class_1799 savedChestplate = class_1799.field_8037;
      class_1799 savedOffhandBeforeRocket = class_1799.field_8037;
      boolean holdingRocketOffhand = false;
      long rocketPropUntilTick = 0L;
      class_243 customTarget = null;
      long customTargetUntilTick = 0L;
      class_243 landingSpot = null;
      class_243 lastPlayerPos = null;
      long lastPlayerPosTick = 0L;
      class_243 lastPlayerRealVel = class_243.field_1353;
      class_243 lastFlightFwd = null;
      int boxedCollisionTicks = 0;
      long takeoffBlockedUntilTick = 0L;
   }
}
