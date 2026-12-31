package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1428;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1452;
import net.minecraft.class_1463;
import net.minecraft.class_1472;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3830;
import net.minecraft.class_9334;
import net.minecraft.class_9817;
import net.minecraft.class_2338.class_2339;

public final class BoryaFoodForageHelper {
   private static final Map<UUID, BoryaFoodForageHelper.ForageJob> JOBS = new ConcurrentHashMap<>();
   private static final long MAX_JOB_TICKS = 1800L;

   private BoryaFoodForageHelper() {
   }

   private static void stopMovement(BoryaEntity var0) {
      if (var0 != null) {
         try {
            var0.stop();
         } catch (Throwable var2) {
         }

         var0.method_5942().method_6340();
      }
   }

   private static void gather$move(BoryaEntity var0, class_2338 var1, class_1297 var2, double var3) {
      if (var0 != null) {
         class_2338 var5 = var1 != null ? var1 : (var2 != null ? var2.method_24515() : null);
         if (var5 != null) {
            boolean var6 = var2 != null && var0.method_5858(var2) <= 20.25;
            boolean var7 = !var6 && var0.sendTo(var5);
            if (!var7) {
               if (var2 != null) {
                  var0.method_5942().method_6335(var2, var3);
               } else {
                  var0.method_5942().method_6337(var5.method_10263() + 0.5, var5.method_10264(), var5.method_10260() + 0.5, var3);
               }
            }
         }
      }
   }

   public static void clearAll() {
      JOBS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && JOBS.containsKey(var0.method_5667());
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null && JOBS.remove(var0.method_5667()) != null) {
         stopMovement(var0);
      }
   }

   public static boolean startFoodForage(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null && !BoryaCombatHelper.isUnavailable(var0)) {
         if (var3 && var0.bag() != null) {
            class_1799 var4 = takeBestFoodFromBag(var0.bag(), 3, true);
            if (!var4.method_7960()) {
               tossFoodToPlayer(var1, var0, var2, var4);
               AddonSpeech.speakExact(var0, "Вот, у меня как раз есть вкусняшка! Держи, подкрепись!", "радость", 9, null, var2.method_33571());
               return true;
            }
         }

         class_1542 var12 = findNearestFoodDrop(var1, var0, 24.0);
         class_2338 var5 = var12 != null ? null : findNearestRipeBerryBush(var1, var0, 22);
         class_1429 var6 = var12 == null && var5 == null ? findNearestWildFoodAnimal(var1, var0, 36.0) : null;
         if (var12 == null && var5 == null && var6 == null) {
            if (var0.bag() != null) {
               class_1799 var13 = takeBestFoodFromBag(var0.bag(), 3, false);
               if (!var13.method_7960()) {
                  tossFoodToPlayer(var1, var0, var2, var13);
                  AddonSpeech.speakExact(var0, "Вокруг живности не видно, но держи то, что у меня в мешке было!", "спокойно", 9, null, var2.method_33571());
                  return true;
               }
            }

            AddonSpeech.speakExact(
               var0,
               "Осмотрелся вокруг — ни животных, ни ягод рядом не видно! Пройдёмся подальше, и я сразу добуду еды!",
               "вопрос",
               8,
               null,
               var2.method_33571()
            );
            return true;
         } else {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            AddonBoryaState.stopOrder(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            var0.flip("ходить за мной", false);

            try {
               if (var0.tasks() != null && var0.tasks().current() != null) {
                  var0.tasks().прервать(var0, "добыть еды");
               }
            } catch (Throwable var11) {
            }

            long var7 = var1.method_8510();
            BoryaFoodForageHelper.ForageJob var9 = new BoryaFoodForageHelper.ForageJob(var2.method_5667(), var7);
            var9.targetBerryPos = var5;
            if (var6 != null) {
               var9.targetAnimalUuid = var6.method_5667();
            }

            var9.lastMoveTick = var7;
            JOBS.put(var0.method_5667(), var9);
            String var10;
            if (var5 != null) {
               var10 = "Понял! Вижу рядом спелые ягоды — сейчас наберу и принесу тебе!";
               moveToward(var0, var5, null, 1.24);
            } else if (var6 != null) {
               var10 = "Есть! Вижу дичь неподалёку — сбегаю добуду свежей еды и принесу!";
               moveToward(var0, var6.method_24515(), var6, 1.28);
            } else {
               var10 = "Уже бегу! Соберу еду рядом и сразу принесу тебе!";
               moveToward(var0, var12.method_24515(), var12, 1.25);
            }

            AddonSpeech.speakExact(var0, var10, "радость", 17, null, var2.method_33571());
            return true;
         }
      } else {
         return false;
      }
   }

   private static void gather$step(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         BoryaFoodForageHelper.ForageJob var2 = JOBS.get(var0.method_5667());
         if (var2 != null) {
            long var3 = var1.method_8510();
            if (BoryaCombatHelper.isUnavailable(var0) || var0.method_5765() || var0.method_6113() || var3 - var2.startTick > 1800L) {
               JOBS.remove(var0.method_5667());
            } else if (var3 % 4L == 0L || var2.phase == BoryaFoodForageHelper.Phase.FORAGE) {
               class_3222 var5 = var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var2.playerUuid) : null;
               if (var5 == null || !var5.method_5805() || var5.method_37908() != var1) {
                  JOBS.remove(var0.method_5667());
               } else if (var0.method_5968() == null || !var0.method_5968().method_5805() || var0.method_5968() instanceof class_1429) {
                  if (var2.phase == BoryaFoodForageHelper.Phase.DELIVER) {
                     tickDeliver(var0, var1, var5, var2, var3);
                  } else if (var0.method_5858(var5) > 1936.0) {
                     if (var2.gatheredItems > 0) {
                        var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                        tickDeliver(var0, var1, var5, var2, var3);
                     } else {
                        moveToward(var0, var5.method_24515(), var5, 1.26);
                        cancel(var0);
                     }
                  } else if (var2.phase == BoryaFoodForageHelper.Phase.COLLECT_LOOT) {
                     class_1542 var14 = findNearestFoodDrop(var1, var0, 14.0);
                     if (var14 != null) {
                        double var16 = var0.method_5858(var14);
                        if (var16 <= 4.5) {
                           class_1799 var19 = var14.method_6983().method_7972();
                           int var20 = var19.method_7947();
                           class_1799 var21 = gather$stow(var0, var19);
                           int var22 = var20 - var21.method_7947();
                           if (var22 <= 0) {
                              var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                              return;
                           }

                           var2.gatheredItems += var22;
                           if (var21.method_7960()) {
                              var14.method_31472();
                           } else {
                              var14.method_6979(var21);
                           }

                           var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.6F, 1.2F);
                        } else if (var3 - var2.lastMoveTick >= 12L) {
                           var2.lastMoveTick = var3;
                           moveToward(var0, var14.method_24515(), var14, 1.25);
                        }
                     } else {
                        if (var3 >= var2.collectUntilTick || var2.gatheredItems >= var2.targetCount) {
                           var2.phase = var2.gatheredItems > 0 ? BoryaFoodForageHelper.Phase.DELIVER : BoryaFoodForageHelper.Phase.FORAGE;
                        }
                     }
                  } else if (var2.gatheredItems >= var2.targetCount) {
                     var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                  } else {
                     class_1542 var6 = findNearestFoodDrop(var1, var0, 14.0);
                     if (var6 != null) {
                        var2.phase = BoryaFoodForageHelper.Phase.COLLECT_LOOT;
                        var2.collectUntilTick = var3 + 50L;
                        var2.lastMoveTick = var3;
                        moveToward(var0, var6.method_24515(), var6, 1.25);
                     } else {
                        if (var2.targetBerryPos != null) {
                           if (GatherBoundary.ready(var1, var2.targetBerryPos) && isRipeBerryBush(var1.method_8320(var2.targetBerryPos))) {
                              double var15 = var0.method_5707(class_243.method_24953(var2.targetBerryPos));
                              if (var15 <= 7.5) {
                                 class_2680 var18 = var1.method_8320(var2.targetBerryPos);
                                 int var10 = (Integer)var18.method_11654(class_3830.field_17000);
                                 int var11 = (var10 >= 3 ? 2 : 1) + var1.method_8409().method_43048(2);
                                 if (!var1.method_8652(var2.targetBerryPos, (class_2680)var18.method_11657(class_3830.field_17000, 1), 2)) {
                                    gather$return(var0, var2, var3);
                                    return;
                                 }

                                 var1.method_8396(null, var2.targetBerryPos, class_3417.field_17617, class_3419.field_15245, 0.9F, 1.0F);
                                 var0.method_6104(class_1268.field_5808);
                                 class_1799 var12 = new class_1799(class_1802.field_16998, var11);
                                 class_1799 var13 = gather$stow(var0, var12);
                                 var2.gatheredItems = var2.gatheredItems + (var11 - var13.method_7947());
                                 var2.targetBerryPos = null;
                                 var2.lastProgressDistSq = Double.MAX_VALUE;
                                 var2.lastProgressTick = var3;
                                 if (var2.gatheredItems >= var2.targetCount) {
                                    var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                                 } else {
                                    var2.targetBerryPos = findNearestRipeBerryBush(var1, var0, 18);
                                 }

                                 return;
                              }

                              if (var15 + 0.5 < var2.lastProgressDistSq) {
                                 var2.lastProgressDistSq = var15;
                                 var2.lastProgressTick = var3;
                              } else if (var3 - var2.lastProgressTick >= 120L) {
                                 var2.targetBerryPos = null;
                                 var2.lastProgressDistSq = Double.MAX_VALUE;
                                 var2.lastProgressTick = var3;
                                 stopMovement(var0);
                                 return;
                              }

                              if (var3 - var2.lastMoveTick >= 12L) {
                                 var2.lastMoveTick = var3;
                                 moveToward(var0, var2.targetBerryPos, null, 1.24);
                              }

                              return;
                           }

                           var2.targetBerryPos = null;
                           var2.lastProgressDistSq = Double.MAX_VALUE;
                           var2.lastProgressTick = var3;
                        }

                        class_1429 var7 = null;
                        if (var2.targetAnimalUuid != null
                           && var1.method_14190(var2.targetAnimalUuid) instanceof class_1429 var8
                           && isValidWildPrey(var1, var0, var8)) {
                           var7 = var8;
                        }

                        if (var7 == null) {
                           if (var3 % 16L != 0L) {
                              return;
                           }

                           var2.targetBerryPos = findNearestRipeBerryBush(var1, var0, 18);
                           var2.lastProgressDistSq = Double.MAX_VALUE;
                           var2.lastProgressTick = var3;
                           if (var2.targetBerryPos != null) {
                              return;
                           }

                           var7 = findNearestWildFoodAnimal(var1, var0, 34.0);
                           if (var7 == null) {
                              if (var2.gatheredItems > 0) {
                                 var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                              } else {
                                 stopMovement(var0);
                                 AddonSpeech.speakExact(var0, "Дальше еды поблизости не нашёл — возвращаюсь к тебе!", "спокойно", 12, null, var5.method_33571());
                                 var0.method_5667();
                                 gather$return(var0, var2, var3);
                              }

                              return;
                           }

                           var2.targetAnimalUuid = var7.method_5667();
                        }

                        double var17 = var0.method_5858(var7);
                        BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                        BoryaCombatHelper.turnSmoothlyToward(var0, var7.method_33571(), 30.0F);
                        if (var17 > 6.25) {
                           if (var17 + 0.5 < var2.lastProgressDistSq) {
                              var2.lastProgressDistSq = var17;
                              var2.lastProgressTick = var3;
                           } else if (var3 - var2.lastProgressTick >= 120L) {
                              var2.targetAnimalUuid = null;
                              var2.lastProgressDistSq = Double.MAX_VALUE;
                              var2.lastProgressTick = var3;
                              stopMovement(var0);
                              return;
                           }

                           if (var3 - var2.lastMoveTick >= 12L) {
                              var2.lastMoveTick = var3;
                              moveToward(var0, var7.method_24515(), var7, 1.28);
                           }
                        } else if (var3 >= var2.nextActionTick) {
                           var2.lastProgressDistSq = var17;
                           var2.lastProgressTick = var3;
                           var2.nextActionTick = var3 + Math.max(10L, BoryaCombatHelper.getMeleeCooldownTicks(var0));
                           BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var7, 35.0F);
                           if (!var7.method_5805() || var7.method_31481()) {
                              var2.targetAnimalUuid = null;
                              var2.lastProgressDistSq = Double.MAX_VALUE;
                              var2.lastProgressTick = var3;
                              var2.phase = BoryaFoodForageHelper.Phase.COLLECT_LOOT;
                              var2.collectUntilTick = var3 + 55L;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isFoodDrop(class_1799 var0) {
      if (var0 == null || var0.method_7960()) {
         return false;
      } else {
         return BoryaCookingHelper.isDangerousRawOrBadFood(var0) ? false : var0.method_57826(class_9334.field_50075);
      }
   }

   private static class_1542 findNearestFoodDrop(class_3218 var0, BoryaEntity var1, double var2) {
      List var4 = var0.method_8390(
         class_1542.class,
         var1.method_5829().method_1009(var2, 6.0, var2),
         var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481() && isFoodDrop(var0x.method_6983())
      );
      class_1542 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (class_1542 var9 : var4) {
         if (GatherBoundary.ready(var0, var9.method_24515())) {
            double var10 = var1.method_5858(var9);
            if (var10 < var6 && var10 <= 1600.0) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static boolean isRipeBerryBush(class_2680 var0) {
      return var0 != null
         && var0.method_27852(class_2246.field_16999)
         && var0.method_28498(class_3830.field_17000)
         && (Integer)var0.method_11654(class_3830.field_17000) >= 2;
   }

   private static class_2338 findNearestRipeBerryBush(class_3218 var0, BoryaEntity var1, int var2) {
      class_2338 var3 = var1.method_24515();
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;
      class_2339 var7 = new class_2339();

      for (int var8 = -var2; var8 <= var2; var8 += 2) {
         for (int var9 = -var2; var9 <= var2; var9 += 2) {
            for (int var10 = -2; var10 <= 3; var10++) {
               var7.method_10103(var3.method_10263() + var8, var3.method_10264() + var10, var3.method_10260() + var9);
               if (GatherBoundary.ready(var0, var7) && isRipeBerryBush(var0.method_8320(var7))) {
                  double var11 = var3.method_10262(var7);
                  if (var11 < var5) {
                     var5 = var11;
                     var4 = var7.method_10062();
                  }
               }
            }
         }
      }

      return var4;
   }

   private static boolean isValidWildPrey(class_3218 var0, BoryaEntity var1, class_1429 var2) {
      if (var2 != null && var2.method_5805() && !var2.method_31481() && !var2.method_6109() && !var2.method_16914()) {
         if (var2 instanceof class_9817) {
            class_1429 var3 = var2;
            if (var3.method_60953()) {
               return false;
            }
         }

         if (!(var2 instanceof class_1472)
            && !(var2 instanceof class_1452)
            && !(var2 instanceof class_1430)
            && !(var2 instanceof class_1428)
            && !(var2 instanceof class_1463)) {
            return false;
         }

         class_2338 var8 = var2.method_24515();
         if (TargetedMineLogic.isNearHome(var1, var8)) {
            return false;
         }

         class_2339 var4 = new class_2339();
         int var5 = 0;

         for (byte var6 = -3; var6 <= 3; var6 += 3) {
            for (byte var7 = -3; var7 <= 3; var7 += 3) {
               var4.method_10103(var8.method_10263() + var6, var8.method_10264(), var8.method_10260() + var7);
               if (GatherBoundary.ready(var0, var4) && var0.method_8320(var4).method_26164(class_3481.field_16584)) {
                  if (++var5 >= 2) {
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static class_1429 findNearestWildFoodAnimal(class_3218 var0, BoryaEntity var1, double var2) {
      List var4 = var0.method_8390(class_1429.class, var1.method_5829().method_1009(var2, 8.0, var2), var2x -> isValidWildPrey(var0, var1, var2x));
      class_1429 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (class_1429 var9 : var4) {
         if (GatherBoundary.ready(var0, var9.method_24515())) {
            double var10 = var1.method_5858(var9);
            if (var10 < var6 && var10 <= 1600.0) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static class_1799 takeBestFoodFromBag(class_1263 var0, int var1, boolean var2) {
      int var3 = -1;
      int var4 = -1;

      for (int var5 = 0; var5 < var0.method_5439(); var5++) {
         class_1799 var6 = var0.method_5438(var5);
         if (!var6.method_7960() && isFoodDrop(var6)) {
            boolean var7 = BoryaCookingHelper.isReadyToEatFood(var6);
            if (!var2 || var7) {
               int var8 = (var7 ? 100 : 10) + (BoryaCookingHelper.isCookedOutput(var6) ? 50 : 0);
               if (var8 > var4) {
                  var4 = var8;
                  var3 = var5;
               }
            }
         }
      }

      if (var3 < 0) {
         return class_1799.field_8037;
      }

      class_1799 var9 = var0.method_5438(var3);
      class_1799 var10 = var9.method_7971(Math.min(var1, var9.method_7947()));
      if (var9.method_7960()) {
         var0.method_5447(var3, class_1799.field_8037);
      }

      var0.method_5431();
      return var10;
   }

   private static void tossFoodToPlayer(class_3218 var0, BoryaEntity var1, class_3222 var2, class_1799 var3) {
      class_243 var4 = var1.method_33571().method_1031(0.0, -0.15, 0.0);
      class_243 var5 = var2.method_33571().method_1020(var4);
      double var6 = Math.max(0.25, Math.hypot(var5.field_1352, var5.field_1350));
      class_1542 var8 = new class_1542(var0, var4.field_1352, var4.field_1351, var4.field_1350, var3);
      var8.method_6982(6);
      var8.method_6981(var1);
      double var9 = Math.min(0.42, var6 * 0.08 + 0.16);
      var8.method_18800(var5.field_1352 / var6 * var9, 0.22, var5.field_1350 / var6 * var9);
      GatherBoundary.spawnOrKeep(var0, var8, var1);
      var1.method_6104(class_1268.field_5808);
      var0.method_8396(null, var1.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.7F, 1.15F);
   }

   private static void gather$return(BoryaEntity b, BoryaFoodForageHelper.ForageJob f, long now) {
      if (f.phase != BoryaFoodForageHelper.Phase.DELIVER) {
         stopMovement(b);
      }

      f.phase = BoryaFoodForageHelper.Phase.DELIVER;
      f.lastMoveTick = now - 12L;
      f.targetBerryPos = null;
      f.targetAnimalUuid = null;
   }

   private static void moveToward(BoryaEntity b, class_2338 pos, class_1297 target, double speed) {
      class_1937 var6;
      if (b != null && (var6 = b.method_37908()) instanceof class_3218) {
         class_3218 w = (class_3218)var6;
         BoryaFoodForageHelper.ForageJob f = JOBS.get(b.method_5667());
         if (f != null && f.phase != BoryaFoodForageHelper.Phase.DELIVER && !(target instanceof class_3222)) {
            class_3222 owner = GatherBoundary.client(w, f.playerUuid);
            if (owner == null || !GatherBoundary.inRange(w, owner.method_24515(), pos)) {
               gather$return(b, f, w.method_8510());
               return;
            }
         }

         gather$move(b, pos, target, speed);
      }
   }

   public static void tick(BoryaEntity b, class_3218 w) {
      if (b != null && w != null) {
         BoryaFoodForageHelper.ForageJob f = JOBS.get(b.method_5667());
         if (f != null) {
            long now = w.method_8510();
            class_3222 p = GatherBoundary.client(w, f.playerUuid);
            if (p != null
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(b, p)
               && now >= f.startTick
               && now - f.startTick <= 1600L
               && !BoryaCombatHelper.isUnavailable(b)
               && !b.method_5765()
               && !b.method_6113()) {
               if (f.phase != BoryaFoodForageHelper.Phase.DELIVER) {
                  class_2338 root = p.method_24515();
                  if (now - f.startTick >= 900L
                     || b.method_5858(p) > 1600.0
                     || !GatherBoundary.inRange(w, root, b.method_24515())
                     || f.targetBerryPos != null && !GatherBoundary.inRange(w, root, f.targetBerryPos)) {
                     gather$return(b, f, now);
                  }
               }

               gather$step(b, w);
               if (!JOBS.containsKey(b.method_5667())) {
                  GatherBoundary.resume(b);
               }
            } else {
               if (JOBS.remove(b.method_5667(), f)) {
                  stopMovement(b);
                  GatherBoundary.resume(b);
               }
            }
         }
      }
   }

   private static class_1799 gather$stow(BoryaEntity b, class_1799 stack) {
      class_1799 receipt = stack.method_7972();
      class_1799 left = b.stow(stack);
      BoryaFoodForageHelper.ForageJob f = JOBS.get(b.method_5667());
      int kept = receipt.method_7947() - left.method_7947();
      if (f != null && kept > 0) {
         if (f.gather$receipts == null) {
            f.gather$receipts = new ArrayList<>();
         }

         f.gather$receipts.add(receipt.method_46651(kept));
      }

      return left;
   }

   private static void tickDeliver(BoryaEntity b, class_3218 w, class_3222 p, BoryaFoodForageHelper.ForageJob f, long now) {
      double d = b.method_5858(p);
      if (d > 10.5) {
         if (f.gather$returnTick == 0L || d + 0.5 < f.gather$best) {
            if (f.gather$returnTick == 0L) {
               f.gather$returnTick = now;
            }

            f.gather$lastProgress = now;
            f.gather$best = d;
         }

         if (now - f.gather$lastProgress < 160L && now - f.gather$returnTick <= 440L) {
            if (now - f.lastMoveTick >= 12L) {
               f.lastMoveTick = now;
               moveToward(b, p.method_24515(), p, 1.26);
            }
         } else {
            stopMovement(b);
            JOBS.remove(b.method_5667(), f);
         }
      } else {
         stopMovement(b);
         JOBS.remove(b.method_5667(), f);
         class_1263 bag = b.bag();
         int delivered = 0;
         if (bag != null && f.gather$receipts != null) {
            for (class_1799 receipt : f.gather$receipts) {
               int needed = receipt.method_7947();

               for (int i = 0; i < bag.method_5439() && needed > 0; i++) {
                  class_1799 slot = bag.method_5438(i);
                  if (!slot.method_7960() && class_1799.method_31577(slot, receipt)) {
                     class_1799 send = slot.method_7971(Math.min(needed, slot.method_7947()));
                     if (slot.method_7960()) {
                        bag.method_5447(i, class_1799.field_8037);
                     }

                     bag.method_5431();
                     needed -= send.method_7947();
                     delivered += send.method_7947();
                     tossFoodToPlayer(w, b, p, send);
                  }
               }
            }
         }

         AddonSpeech.speakExact(
            b,
            delivered > 0 ? "Вот что нашёл! Лови, подкрепись!" : "Я вернулся. Поблизости больше еды не нашёл.",
            delivered > 0 ? "радость" : "спокойно",
            9,
            null,
            p.method_33571()
         );
      }
   }

   private static final class ForageJob {
      final UUID playerUuid;
      final long startTick;
      BoryaFoodForageHelper.Phase phase = BoryaFoodForageHelper.Phase.FORAGE;
      UUID targetAnimalUuid;
      class_2338 targetBerryPos;
      int gatheredItems = 0;
      int targetCount = 3;
      long nextActionTick = 0L;
      long collectUntilTick = 0L;
      long lastMoveTick = 0L;
      double lastProgressDistSq = Double.MAX_VALUE;
      long lastProgressTick = 0L;
      List<class_1799> gather$receipts;
      long gather$lastProgress;
      long gather$returnTick;
      double gather$best;

      ForageJob(UUID var1, long var2) {
         this.playerUuid = var1;
         this.startTick = var2;
         this.lastProgressTick = var2;
      }
   }

   private enum Phase {
      FORAGE,
      COLLECT_LOOT,
      DELIVER;
   }
}
