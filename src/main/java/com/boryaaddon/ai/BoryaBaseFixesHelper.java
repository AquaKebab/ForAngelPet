package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Fight;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1588;
import net.minecraft.class_1743;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1786;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1812;
import net.minecraft.class_1819;
import net.minecraft.class_1820;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1835;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2387;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2609;
import net.minecraft.class_2619;
import net.minecraft.class_2680;
import net.minecraft.class_2760;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3719;
import net.minecraft.class_3924;
import net.minecraft.class_5712;
import net.minecraft.class_9334;
import net.minecraft.class_9362;

public final class BoryaBaseFixesHelper {
   private static final Random RNG = new Random();
   private static final long JUKEBOX_COOLDOWN_TICKS = 6000L;
   private static final long JUKEBOX_SCAN_INTERVAL = 100L;
   private static final Map<UUID, List<BoryaBaseFixesHelper.TrapdoorTrack>> OPENED_TRAPDOORS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBaseFixesHelper.JukeboxJob> JUKEBOX_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_JUKEBOX_ALLOWED_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_JUKEBOX_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_IDLE_STOW_TICK = new ConcurrentHashMap<>();
   private static final String[] JUKEBOX_PLAY_LINES = new String[]{
      "Нашёл пластинку, врубаю музыку! Давай попляшем!", "Поставил пластинку, щас будет музон!", "На базе скучновато, включаю пластинку!"
   };
   public static final double MANUAL_HOME_MARK = 2.0;

   private BoryaBaseFixesHelper() {
   }

   public static void clearAll() {
      OPENED_TRAPDOORS.clear();
      JUKEBOX_JOBS.clear();
      NEXT_JUKEBOX_ALLOWED_TICK.clear();
      NEXT_JUKEBOX_SCAN_TICK.clear();
      NEXT_IDLE_STOW_TICK.clear();
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaBaseFixesHelper.JukeboxJob var1 = JUKEBOX_JOBS.remove(var0.method_5667());
         if (var1 != null && !var1.carriedDisc.method_7960()) {
            AddonBoryaState.stowOrDrop(var0, var1.carriedDisc);
            var1.carriedDisc = class_1799.field_8037;
         }
      }
   }

   public static boolean isJukeboxJobActive(BoryaEntity var0) {
      return var0 != null && JUKEBOX_JOBS.containsKey(var0.method_5667());
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.method_5765()) {
         tickTrapdoorPass(var0, var1);
         tickHomeJukebox(var0, var1);
      }
   }

   private static void tickTrapdoorPass(BoryaEntity var0, class_3218 var1) {
      long var2 = var1.method_8510();
      UUID var4 = var0.method_5667();
      List var5 = OPENED_TRAPDOORS.computeIfAbsent(var4, var0x -> new ArrayList<>(2));
      if (!var5.isEmpty()) {
         Iterator var6 = var5.iterator();

         while (var6.hasNext()) {
            BoryaBaseFixesHelper.TrapdoorTrack var7 = (BoryaBaseFixesHelper.TrapdoorTrack)var6.next();
            if (var7 != null && var7.pos != null && var1.method_8477(var7.pos)) {
               class_2680 var8 = var1.method_8320(var7.pos);
               if (!isSafeWoodenTrapdoor(var8)) {
                  var6.remove();
               } else if ((Boolean)var8.method_11654(class_2533.field_11631) == var7.wasOpen) {
                  var6.remove();
               } else {
                  class_238 var9 = new class_238(var7.pos).method_1009(0.2, 0.15, 0.2);
                  if (var0.method_5829().method_994(var9)) {
                     if (var2 + 20L > var7.expiresTick) {
                        var7.expiresTick = var2 + 35L;
                     }
                  } else {
                     double var10 = Math.hypot(var0.method_23317() - (var7.pos.method_10263() + 0.5), var0.method_23321() - (var7.pos.method_10260() + 0.5));
                     boolean var12 = var2 >= var7.openedTick + 20L && var10 >= 1.45 || var2 >= var7.expiresTick;
                     if (var12 && !isAnyPlayerInBlock(var1, var7.pos)) {
                        setTrapdoorOpen(var1, var7.pos, var8, var7.wasOpen, var0);
                        var6.remove();
                     }
                  }
               }
            } else {
               var6.remove();
            }
         }
      }

      boolean var28 = isMovingHorizontally(var0);
      if (!var5.isEmpty() || var0.field_5976 || var0.method_6101() || (var28 ? var2 % 6L == 0L : var2 % 20L == 0L)) {
         class_2338 var29 = var0.method_24515();
         class_2338 var30 = var29.method_10084();
         class_2338 var31 = var0.цельХода();
         boolean var32 = var31 != null && var31.method_10264() > var29.method_10264() + 0.6;
         boolean var11 = var31 != null && var31.method_10264() < var29.method_10264() - 0.6;
         class_2338 var33 = null;
         class_2680 var13 = var1.method_8320(var30);
         if (isSafeWoodenTrapdoor(var13) && !(Boolean)var13.method_11654(class_2533.field_11631) && (var0.field_5976 || var32 || var0.method_6101() || var28)) {
            var33 = var30;
         }

         if (var33 == null && var11) {
            class_2680 var14 = var1.method_8320(var29);
            class_2680 var15 = var1.method_8320(var29.method_10074());
            if (isSafeWoodenTrapdoor(var14)
               && !(Boolean)var14.method_11654(class_2533.field_11631)
               && var1.method_8320(var29.method_10074()).method_26164(class_3481.field_22414)) {
               var33 = var29;
            } else if (isSafeWoodenTrapdoor(var15)
               && !(Boolean)var15.method_11654(class_2533.field_11631)
               && var1.method_8320(var29.method_10087(2)).method_26164(class_3481.field_22414)) {
               var33 = var29.method_10074();
            }
         }

         if (var33 == null && (var0.field_5976 || var28)) {
            class_243 var34 = var0.method_5720();
            class_243 var36 = var0.method_18798();
            double var16 = Math.hypot(var36.field_1352, var36.field_1350) > 0.02 ? var36.field_1352 : var34.field_1352;
            double var18 = Math.hypot(var36.field_1352, var36.field_1350) > 0.02 ? var36.field_1350 : var34.field_1350;
            double var20 = Math.hypot(var16, var18);
            if (var20 > 0.01) {
               int var22 = (int)Math.round(var16 / var20);
               int var23 = (int)Math.round(var18 / var20);
               if (var22 != 0 || var23 != 0) {
                  class_2338 var24 = var29.method_10069(var22, 0, var23);
                  class_2338 var25 = var24.method_10084();
                  class_2680 var26 = var1.method_8320(var25);
                  class_2680 var27 = var1.method_8320(var24);
                  if (isSafeWoodenTrapdoor(var26)
                     && !(Boolean)var26.method_11654(class_2533.field_11631)
                     && var26.method_11654(class_2533.field_11625) == class_2760.field_12617) {
                     var33 = var25;
                  } else if (var0.field_5976
                     && isSafeWoodenTrapdoor(var27)
                     && (Boolean)var27.method_11654(class_2533.field_11631)
                     && var27.method_11654(class_2533.field_11625) == class_2760.field_12617) {
                     var33 = var24;
                  }
               }
            }
         }

         if (var33 != null && !alreadyTracked(var5, var33) && var1.method_8477(var33)) {
            class_2680 var35 = var1.method_8320(var33);
            if (isSafeWoodenTrapdoor(var35)) {
               boolean var37 = (Boolean)var35.method_11654(class_2533.field_11631);
               setTrapdoorOpen(var1, var33, var35, !var37, var0);
               BoryaBaseFixesHelper.TrapdoorTrack var38 = new BoryaBaseFixesHelper.TrapdoorTrack();
               var38.pos = var33.method_10062();
               var38.wasOpen = var37;
               var38.openedTick = var2;
               var38.expiresTick = var2 + 80L;
               var5.add(var38);
            }
         }
      }
   }

   private static boolean alreadyTracked(List<BoryaBaseFixesHelper.TrapdoorTrack> var0, class_2338 var1) {
      for (BoryaBaseFixesHelper.TrapdoorTrack var3 : var0) {
         if (var3 != null && var1.equals(var3.pos)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isMovingHorizontally(BoryaEntity var0) {
      class_243 var1 = var0.method_18798();
      return var1.field_1352 * var1.field_1352 + var1.field_1350 * var1.field_1350 > 0.002 || !var0.method_5942().method_6357();
   }

   private static boolean isSafeWoodenTrapdoor(class_2680 var0) {
      return var0 != null
         && var0.method_26164(class_3481.field_15491)
         && var0.method_28498(class_2533.field_11631)
         && !var0.method_26227().method_15767(class_3486.field_15518);
   }

   private static boolean isAnyPlayerInBlock(class_3218 var0, class_2338 var1) {
      class_238 var2 = new class_238(var1).method_1014(0.12);

      for (class_3222 var4 : var0.method_18456()) {
         if (var4 != null && var4.method_5805() && !var4.method_7325() && var4.method_5829().method_994(var2)) {
            return true;
         }
      }

      return false;
   }

   private static void setTrapdoorOpen(class_3218 var0, class_2338 var1, class_2680 var2, boolean var3, BoryaEntity var4) {
      if (isSafeWoodenTrapdoor(var2)) {
         var0.method_8652(var1, (class_2680)var2.method_11657(class_2533.field_11631, var3), 10);
         var0.method_8396(null, var1, var3 ? class_3417.field_14932 : class_3417.field_15080, class_3419.field_15245, 0.85F, 0.95F + RNG.nextFloat() * 0.1F);
         var0.method_33596(var4, var3 ? class_5712.field_28168 : class_5712.field_28169, var1);
      }
   }

   public static boolean isTemporaryCampLocation(class_3218 var0, class_2338 var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (BoryaCampHelper.isNearTemporaryCamp(var0, var1, 24.0)) {
         return true;
      }

      boolean[] var2 = new boolean[3];
      CoreBugFixHooks.hasBlockEntityNearby(var0, var1, 6, 2, 3, var1x -> {
         if (var1x instanceof class_3924) {
            var2[0] = true;
         } else if (var1x instanceof class_2595 || var1x instanceof class_3719) {
            var2[1] = true;
         } else if (var1x instanceof class_2609) {
            var2[2] = true;
         }

         return var2[1] || var2[2];
      });
      return var2[0] && !var2[1] && !var2[2];
   }

   public static boolean shouldBlockHomeOverwrite(class_3222 var0, HomeMemory.Дом var1, HomeMemory.Дом var2) {
      if (var0 != null && var1 != null && var2 != null) {
         class_3218 var3 = var0.method_51469();
         if (var3 == null) {
            return false;
         }

         class_2338 var4 = class_2338.method_49637(var2.x(), var2.низ(), var2.z());
         if (BoryaCampHelper.isNearTemporaryCamp(var3, var4, 24.0)) {
            return true;
         }

         if (var1.ступень() != null && var1.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()) {
            int[] var5 = new int[3];
            CoreBugFixHooks.hasBlockEntityNearby(var3, var4, 8, 3, 4, var1x -> {
               if (var1x instanceof class_2595 || var1x instanceof class_3719) {
                  var5[0]++;
               } else if (var1x instanceof class_2609) {
                  var5[1]++;
               } else if (var1x instanceof class_3924) {
                  var5[2]++;
               }

               return false;
            });
            int var6 = var5[0];
            int var7 = var5[1];
            boolean var8 = var5[2] > 0;
            if (var8 && (var6 == 0 || var7 == 0)) {
               return true;
            }

            boolean var9 = var0.method_26281() == var3.method_27983()
               && var0.method_26280() != null
               && Math.hypot(var0.method_26280().method_10263() + 0.5 - var2.x(), var0.method_26280().method_10260() + 0.5 - var2.z()) <= 10.0;
            if (!var9 && (var6 < 1 || var7 < 1)) {
               return true;
            }

            if (var9 && var6 < 1 && var7 < 1) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean tryTakeCraftingTableFromNearbyChest(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.bag() != null) {
         ArrayList var2 = new ArrayList(2);
         var2.add(var0.method_24515());
         if (var0.дом() != null && var0.дом().дом() != null) {
            HomeMemory.Дом var3 = var0.дом().дом();
            var2.add(class_2338.method_49637(var3.x(), var3.низ(), var3.z()));
         }

         class_2338 var9 = null;

         for (class_2338 var5 : var2) {
            var9 = findUnprotectedChestContaining(var1, var5, 16, 6, var0x -> !var0x.method_7960() && var0x.method_31574(class_1802.field_8465));
            if (var9 != null) {
               break;
            }
         }

         if (var9 == null) {
            return false;
         }

         class_1263 var10 = resolveSafeContainer(var1, var9);
         if (var10 == null) {
            return false;
         }

         for (int var11 = 0; var11 < var10.method_5439(); var11++) {
            class_1799 var6 = var10.method_5438(var11);
            if (!var6.method_7960() && var6.method_31574(class_1802.field_8465)) {
               class_1799 var7 = var6.method_7971(1);
               if (var6.method_7960()) {
                  var10.method_5447(var11, class_1799.field_8037);
               }

               var10.method_5431();
               class_1799 var8 = var0.stow(var7);
               if (!var8.method_7960()) {
                  AddonBoryaState.insertInto(var10, var8);
                  var10.method_5431();
                  return false;
               }

               var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.7F, 1.1F);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static class_2338 findUnprotectedChestContaining(class_3218 var0, class_2338 var1, int var2, int var3, Predicate<class_1799> var4) {
      if (var0 != null && var1 != null && var4 != null) {
         class_2338 var5 = null;
         double var6 = Double.MAX_VALUE;
         int var8 = var1.method_10263() - var2 >> 4;
         int var9 = var1.method_10263() + var2 >> 4;
         int var10 = var1.method_10260() - var2 >> 4;
         int var11 = var1.method_10260() + var2 >> 4;

         for (int var12 = var8; var12 <= var9; var12++) {
            for (int var13 = var10; var13 <= var11; var13++) {
               class_2818 var14 = var0.method_14178().method_21730(var12, var13);
               if (var14 != null) {
                  for (class_2586 var16 : var14.method_12214().values()) {
                     if (var16 instanceof class_1263) {
                        class_2338 var17 = var16.method_11016();
                        if (Math.abs(var17.method_10263() - var1.method_10263()) <= var2
                           && Math.abs(var17.method_10260() - var1.method_10260()) <= var2
                           && Math.abs(var17.method_10264() - var1.method_10264()) <= var3
                           && !BoryaSmartChestHelper.isChestProtected(var0, var17)
                           && !Box.trapped(var0, var17)) {
                           class_1263 var18 = resolveSafeContainer(var0, var17);
                           if (var18 != null) {
                              for (int var19 = 0; var19 < var18.method_5439(); var19++) {
                                 class_1799 var20 = var18.method_5438(var19);
                                 if (!var20.method_7960() && var4.test(var20)) {
                                    double var21 = var17.method_10262(var1);
                                    if (var21 < var6) {
                                       var6 = var21;
                                       var5 = var17.method_10062();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var5;
      } else {
         return null;
      }
   }

   private static class_1263 resolveSafeContainer(class_3218 var0, class_2338 var1) {
      class_1263 var2 = BoryaSmartChestHelper.resolveContainer(var0, var1);
      return var2 != null ? var2 : Box.at(var0, var1);
   }

   public static void guardMainHandFromJunk(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.method_6115()) {
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if (!var1.holdingVisualProp
            && !CoreBugFixHooks.isHoldingEatingProp(var0)
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !BoryaFriendAnimHelper.isPlayingScene(var0)
            && !BoryaSocialPlayHelper.isFetchActive(var0)
            && !BoryaCampHelper.isActive(var0)
            && !isJukeboxJobActive(var0)) {
            class_1799 var2 = var0.method_6047();
            if (!var2.method_7960()) {
               if (!var0.method_6115()
                  && !var2.method_57826(class_9334.field_50075)
                  && !BoryaTaczCompatHelper.isGun(var2)
                  && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)) {
                  boolean var3 = CoreBugFixHooks.canBoryaFight() && CoreBugFixHooks.hasCloseActiveCombat(var0);
                  if (!var3) {
                     long var10 = var0.method_37908() != null ? var0.method_37908().method_8510() : 0L;
                     UUID var11 = var0.method_5667();
                     if (var10 >= NEXT_IDLE_STOW_TICK.getOrDefault(var11, 0L)) {
                        NEXT_IDLE_STOW_TICK.put(var11, var10 + 20L);
                        if (var0.tasks() == null || var0.tasks().current() == null) {
                           if (!isAllowedIdleHandItem(var2)) {
                              class_1799 var14 = var0.stow(var2.method_7972());
                              if (var14.method_7947() < var2.method_7947()) {
                                 var0.method_6122(class_1268.field_5808, var14);
                              }
                           }
                        }
                     }
                  } else if (isCombatWeapon(var2) && CoreBugFixHooks.canBoryaUseMeleeWeapon(var2)) {
                     CoreBugFixHooks.touchNativeEquipCombatTimestamp(var0);
                  } else {
                     class_1263 var4 = var0.bag();
                     int var5 = -1;
                     float var6 = -1.0F;

                     for (int var7 = 0; var7 < var4.method_5439(); var7++) {
                        class_1799 var8 = var4.method_5438(var7);
                        if (!var8.method_7960() && BoryaCombatHelper.isMeleeWeapon(var8) && CoreBugFixHooks.canBoryaUseMeleeWeapon(var8)) {
                           float var9 = scoreWeapon(var8);
                           if (var9 > var6) {
                              var6 = var9;
                              var5 = var7;
                           }
                        }
                     }

                     if (var5 < 0) {
                        class_1799 var13 = var0.stow(var2.method_7972());
                        if (var13.method_7947() < var2.method_7947()) {
                           var0.method_6122(class_1268.field_5808, var13);
                        }
                     } else {
                        class_1799 var12 = var4.method_5438(var5);
                        int var15 = AddonBoryaState.mainBagLimit(var4);
                        if (var5 >= var15 && !var4.method_5437(var5, var2)) {
                           var4.method_5447(var5, class_1799.field_8037);
                           AddonBoryaState.stowOrDrop(var0, var2);
                        } else {
                           var4.method_5447(var5, var2);
                        }

                        var0.method_6122(class_1268.field_5808, var12);
                        var4.method_5431();
                        CoreBugFixHooks.touchNativeEquipCombatTimestamp(var0);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isCombatWeapon(class_1799 var0) {
      return var0 != null && !var0.method_7960()
         ? BoryaCombatHelper.isMeleeWeapon(var0)
            || BoryaTaczCompatHelper.isGun(var0)
            || var0.method_7909() instanceof class_1829
            || var0.method_7909() instanceof class_1743
            || var0.method_7909() instanceof class_1835
            || var0.method_7909() instanceof class_1753
            || var0.method_7909() instanceof class_1764
            || var0.method_7909() instanceof class_9362
         : false;
   }

   private static float scoreWeapon(class_1799 var0) {
      if (var0.method_7909() instanceof class_1829 var1) {
         return 20.0F + var1.method_8022().method_8028();
      } else if (var0.method_7909() instanceof class_9362) {
         return 24.0F;
      } else if (var0.method_7909() instanceof class_1835) {
         return 19.0F;
      } else {
         return var0.method_7909() instanceof class_1743 ? 10.0F + BoryaCombatHelper.estimateAxeDamage(var0) : 1.0F;
      }
   }

   private static boolean isAllowedIdleHandItem(class_1799 var0) {
      if (BoryaTaczCompatHelper.isGun(var0)) {
         return true;
      } else if (!CoreBugFixHooks.canBoryaUseToolOrWeapon(var0)) {
         return false;
      } else if (isCombatWeapon(var0)) {
         return true;
      } else if (var0.method_7909() instanceof class_1831 || var0.method_7909() instanceof class_1819) {
         return true;
      } else if (var0.method_7909() instanceof class_1787
         || var0.method_7909() instanceof class_1820
         || var0.method_7909() instanceof class_1786
         || var0.method_7909() instanceof class_1812) {
         return true;
      } else {
         return !var0.method_57826(class_9334.field_50075) && !var0.method_57826(class_9334.field_52175)
            ? var0.method_31574(class_1802.field_8810)
               || var0.method_31574(class_1802.field_22001)
               || var0.method_31574(class_1802.field_16539)
               || var0.method_31574(class_1802.field_22016)
               || var0.method_31574(class_1802.field_17346)
               || var0.method_31574(class_1802.field_23842)
               || var0.method_31574(class_1802.field_27070)
               || var0.method_31574(class_1802.field_8833)
            : true;
      }
   }

   private static void tickHomeJukebox(BoryaEntity var0, class_3218 var1) {
      long var2 = var1.method_8510();
      UUID var4 = var0.method_5667();
      BoryaBaseFixesHelper.JukeboxJob var5 = JUKEBOX_JOBS.get(var4);
      if (var5 != null) {
         if (var2 >= var5.untilTick
            || var2 % 10L == 0L && !var1.method_18467(class_1588.class, var0.method_5829().method_1014(12.0)).isEmpty()
            || var0.tasks() != null && var0.tasks().current() instanceof Fight
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || CreeperRepairHelper.isRepairing(var0)
            || BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmartChestHelper.isActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaSocialPlayHelper.isFetchActive(var0)
            || BoryaVehicleHelper.isPendingMinecart(var0)
            || BoryaCoopSocialHelper.isCoopActivityActive(var0)
            || BoryaPortalAndSleepHelper.isSleepActive(var0)
            || PortalAndDimensionHelper.isEnteringPortal(var0)) {
            cancel(var0);
         } else if (var5.phase == BoryaBaseFixesHelper.JukeboxPhase.WALK_CHEST) {
            if (var5.chestPos == null || !var1.method_8477(var5.chestPos) || BoryaSmartChestHelper.isChestProtected(var1, var5.chestPos)) {
               cancel(var0);
            } else if (var0.method_5707(class_243.method_24953(var5.chestPos)) > 9.0) {
               if (var2 % 6L == 0L) {
                  CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.chestPos, 1.08);
               }
            } else {
               class_1263 var16 = resolveSafeContainer(var1, var5.chestPos);
               if (var16 == null) {
                  cancel(var0);
               } else {
                  class_1799 var18 = takeMusicDisc(var16);
                  if (var18.method_7960()) {
                     cancel(var0);
                  } else {
                     var5.carriedDisc = var18;
                     var5.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_JUKEBOX;
                     var1.method_8396(null, var5.chestPos, class_3417.field_14982, class_3419.field_15245, 0.5F, 1.05F);
                  }
               }
            }
         } else if (var5.jukeboxPos == null
            || !var1.method_8477(var5.jukeboxPos)
            || !(var1.method_8321(var5.jukeboxPos) instanceof class_2619 var15 && var15.method_54079().method_7960())) {
            cancel(var0);
         } else if (var0.method_5707(class_243.method_24953(var5.jukeboxPos)) > 9.0) {
            if (var2 % 6L == 0L) {
               CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.jukeboxPos, 1.08);
            }
         } else {
            class_1799 var17 = var5.carriedDisc.method_7971(1);
            if (!var5.carriedDisc.method_7960()) {
               AddonBoryaState.stowOrDrop(var0, var5.carriedDisc);
               var5.carriedDisc = class_1799.field_8037;
            }

            JUKEBOX_JOBS.remove(var4);
            var0.stop();
            var0.method_5942().method_6340();
            insertDiscAndCelebrate(var0, var1, var15, var5.jukeboxPos, var17, var2);
         }
      } else {
         long var6 = NEXT_JUKEBOX_ALLOWED_TICK.computeIfAbsent(var4, var2x -> var2 + 400L);
         if (var2 >= var6) {
            long var8 = NEXT_JUKEBOX_SCAN_TICK.getOrDefault(var4, 0L);
            if (var2 >= var8) {
               NEXT_JUKEBOX_SCAN_TICK.put(var4, var2 + 100L);
               if ((var0.tasks() == null || var0.tasks().current() == null)
                  && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
                  && !BoryaFollowHelper.isStayMode(var0)
                  && !AddonBoryaState.hasAnyOrder(var0)
                  && !BoryaOrderController.hasActivePlayerOrder(var0)
                  && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
                  && !BoryaFriendAnimHelper.isPlayingScene(var0)
                  && !BoryaSocialPlayHelper.isActive(var0)) {
                  if (var1.method_18467(class_1588.class, var0.method_5829().method_1014(14.0)).isEmpty()) {
                     class_3222 var10 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 18.0);
                     if (var10 != null) {
                        class_2338 var11 = findEmptyJukeboxNearby(var1, var0.method_24515(), 10);
                        if (var11 != null) {
                           if (var0.дом() != null && var0.дом().дом() != null) {
                              HomeMemory.Дом var12 = var0.дом().дом();
                              if (Math.hypot(var0.method_23317() - var12.x(), var0.method_23321() - var12.z()) > 26.0) {
                                 return;
                              }
                           }

                           class_1799 var19 = takeMusicDisc(var0.bag());
                           if (!var19.method_7960()) {
                              BoryaBaseFixesHelper.JukeboxJob var20 = new BoryaBaseFixesHelper.JukeboxJob();
                              var20.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_JUKEBOX;
                              var20.jukeboxPos = var11;
                              var20.carriedDisc = var19;
                              var20.untilTick = var2 + 260L;
                              JUKEBOX_JOBS.put(var4, var20);
                              NEXT_JUKEBOX_ALLOWED_TICK.put(var4, var2 + 6000L);
                           } else {
                              class_2338 var13 = findUnprotectedChestContaining(
                                 var1, var0.method_24515(), 10, 4, var0x -> !var0x.method_7960() && var0x.method_57826(class_9334.field_52175)
                              );
                              if (var13 != null) {
                                 BoryaBaseFixesHelper.JukeboxJob var14 = new BoryaBaseFixesHelper.JukeboxJob();
                                 var14.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_CHEST;
                                 var14.chestPos = var13;
                                 var14.jukeboxPos = var11;
                                 var14.untilTick = var2 + 320L;
                                 JUKEBOX_JOBS.put(var4, var14);
                                 NEXT_JUKEBOX_ALLOWED_TICK.put(var4, var2 + 6000L);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class_2338 findEmptyJukeboxNearby(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;
      int var6 = var1.method_10263() - var2 >> 4;
      int var7 = var1.method_10263() + var2 >> 4;
      int var8 = var1.method_10260() - var2 >> 4;
      int var9 = var1.method_10260() + var2 >> 4;

      for (int var10 = var6; var10 <= var7; var10++) {
         for (int var11 = var8; var11 <= var9; var11++) {
            class_2818 var12 = var0.method_14178().method_21730(var10, var11);
            if (var12 != null) {
               for (class_2586 var14 : var12.method_12214().values()) {
                  if (var14 instanceof class_2619 var15) {
                     class_2338 var16 = var14.method_11016();
                     if (Math.abs(var16.method_10263() - var1.method_10263()) <= var2
                        && Math.abs(var16.method_10260() - var1.method_10260()) <= var2
                        && Math.abs(var16.method_10264() - var1.method_10264()) <= 4) {
                        class_2680 var17 = var15.method_11010();
                        if (var17.method_27852(class_2246.field_10223)
                           && var15.method_54079().method_7960()
                           && (!var17.method_28498(class_2387.field_11180) || !(Boolean)var17.method_11654(class_2387.field_11180))) {
                           double var18 = var16.method_10262(var1);
                           if (var18 < var4) {
                              var4 = var18;
                              var3 = var16.method_10062();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static class_1799 takeMusicDisc(class_1263 var0) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         class_1799 var2 = var0.method_5438(var1);
         if (!var2.method_7960() && var2.method_57826(class_9334.field_52175)) {
            class_1799 var3 = var2.method_7971(1);
            if (var2.method_7960()) {
               var0.method_5447(var1, class_1799.field_8037);
            }

            var0.method_5431();
            return var3;
         }
      }

      return class_1799.field_8037;
   }

   private static void insertDiscAndCelebrate(BoryaEntity var0, class_3218 var1, class_2619 var2, class_2338 var3, class_1799 var4, long var5) {
      var2.method_54077(var4);
      if (!var2.method_60784().method_60754()) {
         var2.method_60786();
      }

      var2.method_5431();
      var1.method_14199(class_2398.field_11224, var3.method_10263() + 0.5, var3.method_10264() + 1.15, var3.method_10260() + 0.5, 4, 0.25, 0.2, 0.25, 0.5);
      BoryaReactionAnimHelper.playEmote(var0, var1, 12, 110);
      BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.0F);
      var0.method_6104(class_1268.field_5808);
      NEXT_JUKEBOX_ALLOWED_TICK.put(var0.method_5667(), var5 + 6000L);
      if (!var0.неДоРазговоров()) {
         String var7 = JUKEBOX_PLAY_LINES[RNG.nextInt(JUKEBOX_PLAY_LINES.length)];
         AddonSpeech.speakExact(var0, var7, "радость", 9, null, class_243.method_24953(var3));
      }
   }

   public static boolean isManualHome(HomeMemory.Дом var0) {
      return var0 != null && var0.вероятность() >= 1.5;
   }

   public static boolean hasManualHome(BoryaEntity var0) {
      return var0 != null && var0.дом() != null ? isManualHome(var0.дом().дом()) : false;
   }

   public static void markManualHomeHere(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null && var0.дом() != null) {
         if (!class_1937.field_25179.equals(var1.method_27983())) {
            AddonSpeech.speakExact(var0, "Дом лучше пометить в Обычном мире, здесь для базы слишком опасно!", "вопрос", 8, null, var2.method_33571());
         } else {
            class_2338 var3 = var2.method_24515();
            double var4 = var3.method_10263() + 0.5;
            double var6 = var3.method_10260() + 0.5;
            int var8 = var3.method_10264() - 1;
            int var9 = var3.method_10264() + 6;
            float var10 = 7.0F;
            float[] var11 = new float[]{(float)(var4 - var10), (float)(var4 + var10), (float)(var4 + var10), (float)(var4 - var10)};
            float[] var12 = new float[]{(float)(var6 - var10), (float)(var6 - var10), (float)(var6 + var10), (float)(var6 + var10)};
            HomeMemory.Дом var13 = new HomeMemory.Дом(
               var4, var6, var8, var9, var11, var12, HomeGuess.Ступень.ДОМ, 2.0, true, var1.method_8510(), var2.method_5667()
            );
            var0.дом().поставить(var13);
            BoryaDiaryData.onHomeMarked(var1, var2);

            for (int var14 = 0; var14 < 12; var14++) {
               double var15 = (Math.PI * 2) * var14 / 12.0;
               var1.method_14199(
                  class_2398.field_11207, var4 + Math.cos(var15) * 1.4, var3.method_10264() + 1.0, var6 + Math.sin(var15) * 1.4, 1, 0.0, 0.05, 0.0, 0.01
               );
            }

            var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.8, var0.method_23321(), 5, 0.3, 0.2, 0.3, 0.02);
            var1.method_8396(null, var3, class_3417.field_14589, class_3419.field_15254, 0.75F, 1.12F);
            var1.method_8396(null, var3, class_3417.field_14627, class_3419.field_15254, 0.55F, 1.15F);
            String[] var17 = new String[]{
               "Запомнил! Теперь это наш дом, сюда буду возвращаться и вещи носить!",
               "Всё, дом отметил! Больше не перепутаю с чужими пещерами!",
               "Хорошее место для базы! Записал, теперь знаю где наш дом!"
            };
            AddonSpeech.speakExact(var0, var17[RNG.nextInt(var17.length)], "радость", 9, null, var2.method_33571());
            var2.method_43496(
               class_2561.method_43470(
                  "§6✦ §eБоря §8» §fДом отмечен здесь (§eX="
                     + var3.method_10263()
                     + " Y="
                     + var3.method_10264()
                     + " Z="
                     + var3.method_10260()
                     + "§f)! Автосистема дома больше не собьёт его. Перенести: §eR → Перенести дом сюда §7или «это наш дом»."
               )
            );
         }
      }
   }

   public static void clearManualHome(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null && var0.дом() != null) {
         var0.дом().забыть();
         AddonSpeech.speakExact(var0, "Хорошо, забыл старую точку дома! Покажешь новое место — сразу запомню!", "спокойно", 3, null, var2.method_33571());
         var2.method_43496(
            class_2561.method_43470("§6✦ §eБоря §8» §7Точка дома сброшена. Пометить новый дом: §fR → Пометить дом здесь §7или напиши «это наш дом».")
         );
      }
   }

   public static boolean tryHandleManualHomeChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || var3.isBlank()) {
         return false;
      }

      if (var3.contains("забудь дом") || var3.contains("сбрось дом") || var3.contains("удали дом") || var3.contains("убери метку дома")) {
         clearManualHome(var0, var1, var2);
         return true;
      }

      if (!var3.contains("пометь дом")
         && !var3.contains("пометить дом")
         && !var3.contains("отметь дом")
         && !var3.contains("отметить дом")
         && !var3.contains("это наш дом")
         && !var3.contains("тут наш дом")
         && !var3.contains("здесь наш дом")
         && !var3.contains("наш дом тут")
         && !var3.contains("наш дом здесь")
         && !var3.contains("мой дом тут")
         && !var3.contains("мой дом здесь")
         && !var3.contains("запомни дом")
         && !var3.contains("запомни наш дом")
         && !var3.contains("установи дом")
         && !var3.contains("поставь дом")
         && !var3.contains("живем тут")
         && !var3.contains("живем здесь")
         && !var3.contains("новая база")
         && !var3.contains("сделай домом")) {
         return false;
      }

      markManualHomeHere(var0, var1, var2);
      return true;
   }

   private static final class JukeboxJob {
      BoryaBaseFixesHelper.JukeboxPhase phase;
      class_2338 chestPos;
      class_2338 jukeboxPos;
      class_1799 carriedDisc = class_1799.field_8037;
      long untilTick;
   }

   private enum JukeboxPhase {
      WALK_CHEST,
      WALK_JUKEBOX;
   }

   private static final class TrapdoorTrack {
      class_2338 pos;
      boolean wasOpen;
      long openedTick;
      long expiresTick;
   }
}
