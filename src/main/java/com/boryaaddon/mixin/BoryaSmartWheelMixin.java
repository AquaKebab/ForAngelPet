package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.BoryaCampHelper;
import com.boryaaddon.ai.BoryaChunkLoadingHelper;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaHuntConfirmHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.BoryaVehicleHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Голод;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 950, remap = false)
public final class BoryaSmartWheelMixin {
   private static Field cachedWaitFromField;
   private static Field cachedAnsweredNoField;
   private static boolean triedHungerFields;
   private static Method cachedGivenMethod;
   private static boolean triedGivenMethod;

   private static BoryaEntity resolveOwnedOrUnowned(class_3222 var0) {
      if (var0 == null) {
         return null;
      }

      BoryaEntity var1 = BoryaMultiplayerHelper.findOwnedBorya(var0.method_51469(), var0, 32.0);
      if (var1 != null) {
         return var1;
      }

      BoryaEntity var2 = Wheel.ближний(var0);
      return var2 != null && !BoryaMultiplayerHelper.isOwnedByOther(var2, var0) ? var2 : null;
   }

   @Inject(target = @Desc(value = "открыть", args = {class_3222.class, WheelAsk.class}, ret = void.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$blockWheelWhileUnconscious(class_3222 var0, WheelAsk var1, CallbackInfo var2) {
      if (var0 != null) {
         BoryaEntity var3 = resolveOwnedOrUnowned(var0);
         if (var3 != null && (var3.погиб() || var3.вОбмороке())) {
            String var4 = var3.погиб() ? "Боря без сознания" : "Боря в обмороке";
            var0.method_7353(class_2561.method_43470(var4), true);
            var2.cancel();
         }
      }
   }

   @Inject(
      target = @Desc(value = "выбрал", args = {class_3222.class, WheelPick.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$handleSmartWheelPicks(class_3222 var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var1.id() != null) {
         String var3 = var1.id();
         BoryaEntity var4 = resolveOwnedOrUnowned(var0);
         if (var4 == null || !var4.погиб() && !var4.вОбмороке()) {
            if ("разбудить".equals(var3) && var4 != null && var4.method_37908() instanceof class_3218 var5) {
               boolean var30 = BoryaPortalAndSleepHelper.isSleepActive(var4);
               boolean var7 = BoryaPortalAndSleepHelper.wakeUpManually(var4, var5);
               if (var30 || var7 && (var4.tasks() == null || !(var4.tasks().current() instanceof Sleep))) {
                  AddonSpeech.speakExact(var4, "Мрр... уже встаю!", "спокойно", 3, null, var0.method_33571());
                  var2.setReturnValue(true);
                  return;
               }
            }

            if (!"addon_stop_all".equals(var3) && !"дрова_хватит".equals(var3)) {
               if (("дерево".equals(var3) || var3.startsWith("дерево:") || "в_шахту".equals(var3) || "еды".equals(var3)) && var4 != null) {
                  CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                  AddonBoryaState.stopOrder(var4);
                  BoryaFollowHelper.onSentHome(var4);
                  BoryaFollowHelper.onClearedStayMode(var4);

                  try {
                     var4.flip("ходить за мной", false);
                  } catch (Throwable var15) {
                  }

                  CoreBugFixHooks.stopActiveTasksSafely(var4);
                  if (var4.method_5765()) {
                     var4.method_5848();
                  }
               }

               if ("addon_smelt_food".equals(var3)) {
                  BoryaEntity var29 = resolveOwnedOrUnowned(var0);
                  if (var29 != null && !BoryaCombatHelper.isIncapacitated(var29) && var29.method_37908() instanceof class_3218 var42) {
                     if (BoryaCookingHelper.isCookingActive(var29)) {
                        BoryaCookingHelper.cancelCooking(var29);
                        AddonSpeech.speakExact(var29, "Хорошо, останавливаю готовку! Что делаем дальше?", "спокойно", 3, null, var0.method_33571());
                     } else {
                        BoryaCookingHelper.requestPlayerCookOrder(var29, var42, var0);
                     }
                  }

                  var2.setReturnValue(true);
               } else if ("addon_hunt_yes".equals(var3)) {
                  BoryaHuntConfirmHelper.handleWheelAnswer(var0, true);
                  var2.setReturnValue(true);
               } else if ("addon_hunt_no".equals(var3)) {
                  BoryaHuntConfirmHelper.handleWheelAnswer(var0, false);
                  var2.setReturnValue(true);
               } else if ("addon_give_food_answer".equals(var3)) {
                  BoryaEntity var28 = resolveOwnedOrUnowned(var0);
                  if (var28 != null && !BoryaCombatHelper.isIncapacitated(var28) && var28.method_37908() instanceof class_3218 var41) {
                     int var53 = findBestPlayerFoodSlot(var0);
                     if (var53 >= 0) {
                        class_1661 var8 = var0.method_31548();
                        class_1799 var9 = var8.method_5438(var53);
                        if (!var9.method_7960()) {
                           int var10 = Math.min(2, var9.method_7947());
                           class_1799 var11 = var9.method_7971(var10);
                           if (var9.method_7960()) {
                              var8.method_5447(var53, class_1799.field_8037);
                           }

                           var8.method_5431();
                           var0.field_7498.method_7623();
                           class_1799 var12 = var28.stow(var11.method_7972());
                           int var13 = var11.method_7947() - var12.method_7947();
                           if (!var12.method_7960()) {
                              var8.method_7394(var12);
                              var8.method_5431();
                              var0.field_7498.method_7623();
                           }

                           if (var13 <= 0) {
                              AddonSpeech.speakExact(
                                 var28, "Ой, у меня мешок совсем забит! Освобожу место и тогда возьму!", "грусть", 6, null, var0.method_33571()
                              );
                              var2.setReturnValue(true);
                              return;
                           }

                           class_1799 var14 = var11.method_46651(var13);
                           invokeGiven(var28, var0, var14);
                           clearHungerWaitState(var28);
                           var41.method_8396(null, var28.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.75F, 1.15F);
                           if (BoryaCookingHelper.isCookableRawFood(var14) && BoryaCookingHelper.canCookNearbyOrField(var28, var41)) {
                              AddonSpeech.speakExact(var28, "Спасибо за еду! Сейчас быстренько пожарю и поем!", "радость", 8, null, var0.method_33571());
                              BoryaCookingHelper.tryStartHungryCook(var28, var41);
                           } else {
                              AddonSpeech.speakExact(var28, "Спасибо большое! Сейчас вкусно перекушу!", "радость", 8, null, var0.method_33571());
                           }

                           var2.setReturnValue(true);
                           return;
                        }
                     }

                     AddonSpeech.speakExact(var28, "Похоже, еды с собой сейчас нет! Ничего, я сам поищу!", "грусть", 6, null, var0.method_33571());
                     var2.setReturnValue(true);
                  } else {
                     var2.setReturnValue(false);
                  }
               } else if ("addon_smart_stash".equals(var3)) {
                  BoryaEntity var27 = resolveOwnedOrUnowned(var0);
                  if (var27 != null && !BoryaCombatHelper.isIncapacitated(var27) && var27.method_37908() instanceof class_3218 var40) {
                     if (BoryaSmartChestHelper.isActive(var27)) {
                        BoryaSmartChestHelper.cancel(var27);
                        AddonSpeech.speakExact(var27, "Хорошо, останавливаю разбор сундуков!", "спокойно", 3, null, var0.method_33571());
                     } else {
                        BoryaSmartChestHelper.requestSmartStashOrder(var27, var40, var0, false);
                     }
                  }

                  var2.setReturnValue(true);
               } else if ("addon_mark_home".equals(var3)) {
                  BoryaEntity var26 = resolveOwnedOrUnowned(var0);
                  if (var26 != null && !BoryaCombatHelper.isIncapacitated(var26) && var26.method_37908() instanceof class_3218 var39) {
                     BoryaBaseFixesHelper.markManualHomeHere(var26, var39, var0);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_camp_toggle".equals(var3)) {
                  BoryaEntity var25 = resolveOwnedOrUnowned(var0);
                  if (var25 != null && !BoryaCombatHelper.isIncapacitated(var25) && var25.method_37908() instanceof class_3218 var38) {
                     BoryaCampHelper.toggleCampOrder(var25, var38, var0);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_chunk_radius".equals(var3)) {
                  BoryaEntity var24 = resolveOwnedOrUnowned(var0);
                  if (var24 != null && var24.method_37908() instanceof class_3218 var37) {
                     BoryaChunkLoadingHelper.cycleRadius(var37, var24, var0);
                  } else {
                     BoryaChunkLoadingHelper.cycleRadius(var0.method_51469(), null, var0);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_boat_toggle".equals(var3)) {
                  BoryaEntity var23 = resolveOwnedOrUnowned(var0);
                  if (var23 != null && BoryaVehicleHelper.isRidingMinecart(var23) && var23.method_37908() instanceof class_3218 var36) {
                     BoryaVehicleHelper.requestDismountMinecart(var23, var36, var0);
                     var2.setReturnValue(true);
                  }
               } else if ("addon_minecart_toggle".equals(var3)) {
                  BoryaEntity var22 = resolveOwnedOrUnowned(var0);
                  if (var22 != null && !BoryaCombatHelper.isIncapacitated(var22) && var22.method_37908() instanceof class_3218 var35) {
                     BoryaVehicleHelper.toggleMinecartCommand(var22, var35, var0);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_stop_follow".equals(var3) || "не_ходи".equals(var3)) {
                  BoryaEntity var17 = resolveOwnedOrUnowned(var0);
                  if (var17 != null && !BoryaCombatHelper.isIncapacitated(var17) && var17.method_37908() instanceof class_3218 var32) {
                     BoryaFollowHelper.stopFollowing(var17, var32, var0, true);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_follow_toggle".equals(var3) || "иди".equals(var3)) {
                  BoryaEntity var18 = resolveOwnedOrUnowned(var0);
                  if (var18 != null && !BoryaCombatHelper.isIncapacitated(var18) && var18.method_37908() instanceof class_3218 var33) {
                     if ("addon_follow_toggle".equals(var3) && BoryaFollowHelper.isFollowingPlayer(var18)) {
                        BoryaFollowHelper.stopFollowing(var18, var33, var0, true);
                     } else {
                        BoryaFollowHelper.startFollowReliably(var18, var33, var0, true);
                     }
                  }

                  var2.setReturnValue(true);
               } else if ("addon_come_here".equals(var3)) {
                  BoryaEntity var21 = resolveOwnedOrUnowned(var0);
                  if (var21 != null && !BoryaCombatHelper.isIncapacitated(var21) && var21.method_37908() instanceof class_3218 var34) {
                     BoryaFollowHelper.startComeHereHold(var21, var34, var0, null, true);
                  }

                  var2.setReturnValue(true);
               } else if ("addon_mine_together".equals(var3)) {
                  BoryaEntity var20 = resolveOwnedOrUnowned(var0);
                  if (var20 != null) {
                     BoryaFollowHelper.onClearedStayMode(var20);
                  }
               } else {
                  if ("домой".equals(var3)) {
                     BoryaEntity var19 = resolveOwnedOrUnowned(var0);
                     if (var19 != null) {
                        CoreBugFixHooks.cancelAllPhase8Tasks(var19);
                        BoryaFollowHelper.onSentHome(var19);
                     }
                  }
               }
            } else {
               if (var4 != null && var4.method_37908() instanceof class_3218 var16) {
                  CoreBugFixHooks.stopAllCancellableTasks(var4, var16, var0);
               }

               var2.setReturnValue(true);
            }
         } else {
            var2.setReturnValue(false);
         }
      }
   }

   @Inject(target = @Desc(value = "выбрал", args = {class_3222.class, WheelPick.class}, ret = boolean.class), at = @At("RETURN"), remap = false)
   private static void boryaaddon$afterNativeFollowPick(class_3222 var0, WheelPick var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && "иди".equals(var1.id())) {
         if (Boolean.TRUE.equals(var2.getReturnValue())) {
            BoryaEntity var3 = resolveOwnedOrUnowned(var0);
            if (var3 != null && var3.switched("ходить за мной")) {
               CoreBugFixHooks.cancelAllPhase8Tasks(var3);
               BoryaFollowHelper.onFollowStarted(var3);
            }
         }
      }
   }

   private static int findBestPlayerFoodSlot(class_3222 var0) {
      if (var0 == null) {
         return -1;
      }

      class_1661 var1 = var0.method_31548();
      int var2 = var1.field_7545;
      if (var2 >= 0 && var2 < 9) {
         class_1799 var3 = var1.method_5438(var2);
         if (BoryaCookingHelper.isReadyToEatFood(var3) || BoryaCookingHelper.isCookableRawFood(var3)) {
            return var2;
         }
      }

      int var13 = -1;
      double var4 = -1.0;
      int var6 = -1;
      double var7 = -1.0;

      for (int var9 = 0; var9 < var1.method_5439(); var9++) {
         class_1799 var10 = var1.method_5438(var9);
         if (!var10.method_7960() && !BoryaCookingHelper.isDangerousRawOrBadFood(var10)) {
            if (BoryaCookingHelper.isReadyToEatFood(var10)) {
               double var11 = Food.restores(var10);
               if (var11 > var4) {
                  var4 = var11;
                  var13 = var9;
               }
            } else if (BoryaCookingHelper.isCookableRawFood(var10)) {
               double var14 = Food.restores(var10);
               if (var14 > var7) {
                  var7 = var14;
                  var6 = var9;
               }
            }
         }
      }

      return var13 >= 0 ? var13 : var6;
   }

   private static void invokeGiven(BoryaEntity var0, class_3222 var1, class_1799 var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.method_7960()) {
         try {
            if (!triedGivenMethod) {
               triedGivenMethod = true;
               cachedGivenMethod = BoryaEntity.class.getDeclaredMethod("given", class_1657.class, class_1799.class);
               cachedGivenMethod.setAccessible(true);
            }

            if (cachedGivenMethod != null) {
               cachedGivenMethod.invoke(var0, var1, var2);
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static void clearHungerWaitState(BoryaEntity var0) {
      if (var0 != null && var0.голод() != null) {
         try {
            if (!triedHungerFields) {
               triedHungerFields = true;
               cachedWaitFromField = Голод.class.getDeclaredField("ждётОт");
               cachedWaitFromField.setAccessible(true);
               cachedAnsweredNoField = Голод.class.getDeclaredField("ответилНет");
               cachedAnsweredNoField.setAccessible(true);
            }

            if (cachedWaitFromField != null) {
               cachedWaitFromField.set(var0.голод(), null);
            }

            if (cachedAnsweredNoField != null) {
               cachedAnsweredNoField.setBoolean(var0.голод(), false);
            }
         } catch (Throwable var2) {
         }
      }
   }
}
