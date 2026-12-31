package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.BoryaCampHelper;
import com.boryaaddon.ai.BoryaChunkLoadingHelper;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaHuntConfirmHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.BoryaVehicleHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 1550, remap = false)
public final class BoryaSmartWheelPostMixin {
   @Inject(
      target = @Desc(value = "ответы", args = {ServerPlayer.class, BoryaEntity.class, BlockPos.class}, ret = List.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$postProcessWheelOptions(
      ServerPlayer var0, BoryaEntity var1, BlockPos var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3
   ) {
      if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var1)) {
         if (BoryaHuntConfirmHelper.hasPendingAsk(var1, var0)) {
            String var29 = BoryaHuntConfirmHelper.getPendingMobPlural(var1);
            boolean var31 = BoryaHuntConfirmHelper.isPendingNearFarm(var1);
            ArrayList var35 = new ArrayList(2);
            var35.add(new WheelShow.Ответ("addon_hunt_yes", "Да, помоги с охотой", true, "Помочь поохотиться на " + var29, ""));
            var35.add(
               new WheelShow.Ответ(
                  "addon_hunt_no",
                  var31 ? "Нет, не трогай ферму" : "Нет, я сам",
                  true,
                  var31 ? "Не трогать животных в загоне" : "Не трогать животных рядом",
                  ""
               )
            );
            var3.setReturnValue(var35);
         } else {
            List var4 = (List)var3.getReturnValue();
            if (var4 != null) {
               if (var1.голод() != null && var1.голод().ждётОтвета()) {
                  WheelShow.Ответ var30 = null;

                  for (WheelShow.Ответ var38 : var4) {
                     if (var38 != null && "еда_нет".equals(var38.id())) {
                        var30 = var38;
                        break;
                     }
                  }

                  if (var30 != null) {
                     int var34 = findBestPlayerFoodSlot(var0);
                     boolean var39 = var34 >= 0;
                     String var42 = var39 ? "" : "В инвентаре нет еды (или брось Q)";
                     WheelShow.Ответ var43 = new WheelShow.Ответ("addon_give_food_answer", "Да, держи еду", var39, var42, "");
                     ArrayList var44 = new ArrayList(2);
                     var44.add(var43);
                     var44.add(var30);
                     var3.setReturnValue(var44);
                  }
               } else {
                  AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
                  if (var1.level() != null && var5.craftAskUntilTick > var1.level().getGameTime() && var5.craftAskReply == null) {
                     boolean var32 = false;

                     for (WheelShow.Ответ var40 : var4) {
                        if (var40 != null && "addon_craft_yes".equals(var40.id())) {
                           var32 = true;
                           break;
                        }
                     }

                     if (!var32) {
                        String var37 = var5.craftAskHasReadyChest ? "Можно, бери и крафти!" : "Можно, крафти!";
                        ArrayList var41 = new ArrayList(2);
                        var41.add(new WheelShow.Ответ("addon_craft_yes", var37, true, "", ""));
                        var41.add(new WheelShow.Ответ("addon_craft_no", "Нет, не трогай", true, "", ""));
                        var3.setReturnValue(var41);
                     }
                  } else if (!Wheel.ждётОтвета(var1)) {
                     boolean var6 = false;
                     boolean var7 = false;
                     boolean var8 = false;
                     boolean var9 = false;
                     boolean var10 = false;
                     boolean var11 = false;

                     for (WheelShow.Ответ var13 : var4) {
                        if (var13 != null && var13.id() != null) {
                           if ("addon_craft_yes".equals(var13.id()) || "addon_craft_no".equals(var13.id())) {
                              return;
                           }

                           if ("addon_smart_stash".equals(var13.id())) {
                              var6 = true;
                           }

                           if ("addon_minecart_toggle".equals(var13.id())) {
                              var7 = true;
                           }

                           if ("addon_camp_toggle".equals(var13.id())) {
                              var8 = true;
                           }

                           if ("addon_mark_home".equals(var13.id())) {
                              var9 = true;
                           }

                           if ("addon_chunk_radius".equals(var13.id())) {
                              var10 = true;
                           }

                           if ("addon_stop_all".equals(var13.id())) {
                              var11 = true;
                           }
                        }
                     }

                     if (!var11 && CoreBugFixHooks.hasAnyCancellableTask(var1)) {
                        try {
                           var4.removeIf(var0x -> var0x != null && ("дрова_хватит".equals(var0x.id()) || "addon_stop_farm".equals(var0x.id())));
                           var4.add(0, new WheelShow.Ответ("addon_stop_all", "Хватит", true, "Остановить текущую задачу Бори", ""));
                        } catch (UnsupportedOperationException var28) {
                        }
                     }

                     boolean var45 = BoryaFollowHelper.isFollowingPlayer(var1);
                     boolean var46 = false;

                     for (int var14 = 0; var14 < var4.size(); var14++) {
                        WheelShow.Ответ var15 = (WheelShow.Ответ)var4.get(var14);
                        if (var15 != null && var15.id() != null) {
                           String var16 = var15.id();
                           if ("не_ходи".equals(var16) || "addon_stop_follow".equals(var16)) {
                              var46 = true;
                           } else if (var45 && ("иди".equals(var16) || "addon_follow_toggle".equals(var16))) {
                              try {
                                 if (!var46) {
                                    var4.set(var14, new WheelShow.Ответ("addon_stop_follow", "Не ходи за мной", true, "", ""));
                                    var46 = true;
                                 } else {
                                    var4.remove(var14--);
                                 }
                              } catch (UnsupportedOperationException var27) {
                              }
                           }
                        }
                     }

                     if (var45 && !var46) {
                        try {
                           var4.add(0, new WheelShow.Ответ("addon_stop_follow", "Не ходи за мной", true, "", ""));
                        } catch (UnsupportedOperationException var26) {
                        }
                     }

                     String var47 = "Дом и быт…";
                     if (!var6) {
                        boolean var48 = BoryaSmartChestHelper.isActive(var1);
                        String var53 = var48 ? "Остановить разбор" : "Разложи вещи";
                        WheelShow.Ответ var17 = new WheelShow.Ответ("addon_smart_stash", var53, true, "", var48 ? "" : var47);

                        try {
                           var4.add(var17);
                        } catch (UnsupportedOperationException var25) {
                        }
                     }

                     if (!var9 && var1.level() != null && Level.OVERWORLD.equals(var1.level().dimension())) {
                        boolean var49 = BoryaBaseFixesHelper.hasManualHome(var1);
                        String var54 = var49 ? "Перенести дом сюда" : "Пометить дом здесь";
                        String var58 = "Запомнить это место как наш настоящий дом с Борей";
                        if (var49 && var1.дом() != null && var1.дом().дом() != null) {
                           HomeMemory.Дом var18 = var1.дом().дом();
                           var58 = "Текущий дом: X=" + Math.round(var18.x()) + ", Z=" + Math.round(var18.z());
                        }

                        try {
                           var4.add(new WheelShow.Ответ("addon_mark_home", var54, true, var58, var47));
                        } catch (UnsupportedOperationException var24) {
                        }
                     }

                     if (!var8) {
                        boolean var50 = BoryaCampHelper.isActive(var1);
                        String var55 = var50 ? "Свернуть привал" : "Привал (костер)";
                        WheelShow.Ответ var59 = new WheelShow.Ответ(
                           "addon_camp_toggle", var55, true, "Разбить временный костер и отдохнуть", var50 ? "" : var47
                        );

                        try {
                           var4.add(var59);
                        } catch (UnsupportedOperationException var23) {
                        }
                     }

                     if (!var10) {
                        WheelShow.Ответ var51 = new WheelShow.Ответ(
                           "addon_chunk_radius", BoryaChunkLoadingHelper.getWheelLabel(), true, BoryaChunkLoadingHelper.getWheelHint(), var47
                        );

                        try {
                           var4.add(var51);
                        } catch (UnsupportedOperationException var22) {
                        }
                     }

                     if (var1.level() instanceof ServerLevel var52) {
                        boolean var57 = BoryaVehicleHelper.isRidingMinecart(var1);
                        if (var57) {
                           try {
                              var4.removeIf(var0x -> var0x != null && "addon_boat_toggle".equals(var0x.id()));
                           } catch (UnsupportedOperationException var21) {
                           }
                        }

                        if (!var7 && (var57 || BoryaVehicleHelper.hasNearbyFreeMinecart(var1, var0, var52))) {
                           String var60 = var57 ? "Вылезь из вагонетки" : "Сядь в вагонетку";
                           WheelShow.Ответ var61 = new WheelShow.Ответ("addon_minecart_toggle", var60, true, "", "");

                           try {
                              var4.add(var61);
                           } catch (UnsupportedOperationException var20) {
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int findBestPlayerFoodSlot(ServerPlayer var0) {
      if (var0 == null) {
         return -1;
      }

      Inventory var1 = var0.getInventory();
      int var2 = var1.getSelectedSlot();
      if (var2 >= 0 && var2 < 9) {
         ItemStack var3 = var1.getItem(var2);
         if (BoryaCookingHelper.isReadyToEatFood(var3) || BoryaCookingHelper.isCookableRawFood(var3)) {
            return var2;
         }
      }

      int var13 = -1;
      double var4 = -1.0;
      int var6 = -1;
      double var7 = -1.0;

      for (int var9 = 0; var9 < var1.getContainerSize(); var9++) {
         ItemStack var10 = var1.getItem(var9);
         if (!var10.isEmpty() && !BoryaCookingHelper.isDangerousRawOrBadFood(var10)) {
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
}
