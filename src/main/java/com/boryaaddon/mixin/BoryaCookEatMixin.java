package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.ArrayList;
import java.util.Comparator;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Поесть", priority = 1200, remap = false)
public final class BoryaCookEatMixin {
   @Shadow(remap = false)
   private boolean кончил;
   @Shadow(remap = false)
   private class_2338 сундук;
   @Shadow(remap = false)
   private class_1799 еда;
   @Shadow(remap = false)
   private class_1799 костюм;
   @Shadow(remap = false)
   private boolean вРуке;
   @Shadow(remap = false)
   private int пауза;
   @Shadow(remap = false)
   private int ждал;
   @Shadow(remap = false)
   private int жевал;
   @Shadow(remap = false)
   private int жевать;

   @Inject(target = @Desc(value = "claims", args = BoryaEntity.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$yieldWhileCooking(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null) {
         if (BoryaCookingHelper.isCookingActive(var1)) {
            var2.setReturnValue(false);
         } else {
            if (var1.method_37908() instanceof class_3218 var3
               && !BoryaCookingHelper.hasReadyFoodInBag(var1)
               && BoryaCookingHelper.hasRawFoodInBag(var1)
               && var1.meters() != null) {
               double var6 = var1.meters().value("сытость");
               if (var6 < 6.5 && BoryaCookingHelper.canCookNearbyOrField(var1, var3) && BoryaCookingHelper.tryStartHungryCook(var1, var3)) {
                  var2.setReturnValue(false);
                  return;
               }

               if (BoryaCookingHelper.pickBestFoodToEat(var1, var6).method_7960() && BoryaCookingHelper.shouldBlockFoodHunting(var1, var3)) {
                  var2.setReturnValue(false);
               }
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "можноОхотиться", args = {BoryaEntity.class, class_3218.class, double.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$noHuntWhenAlreadyHasFood(BoryaEntity var0, class_3218 var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      if (BoryaCookingHelper.shouldBlockFoodHunting(var0, var1)) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "выбрать", args = {BoryaEntity.class, double.class}, ret = class_1799.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$pickCookedFoodFirst(BoryaEntity var0, double var1, CallbackInfoReturnable<class_1799> var3) {
      if (var0 != null) {
         class_1799 var4 = BoryaCookingHelper.pickBestFoodToEat(var0, var1);
         var3.setReturnValue(var4 != null ? var4 : class_1799.field_8037);
      }
   }

   @Inject(
      target = @Desc(value = "начатьЕсть", args = {BoryaEntity.class, class_1799.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$interceptRawEating(BoryaEntity var1, class_1799 var2, CallbackInfo var3) {
      if (var1 != null && var2 != null && !var2.method_7960()) {
         if (BoryaCookingHelper.isDangerousRawOrBadFood(var2)) {
            this.кончил = true;
            var3.cancel();
         } else {
            if (BoryaCookingHelper.isCookableRawFood(var2)) {
               if (BoryaCookingHelper.hasReadyFoodInBag(var1)) {
                  this.кончил = true;
                  var3.cancel();
                  return;
               }

               if (var1.method_37908() instanceof class_3218 var4 && BoryaCookingHelper.tryStartHungryCook(var1, var4)) {
                  this.кончил = true;
                  var3.cancel();
                  return;
               }

               double var6 = var1.meters() != null ? var1.meters().value("сытость") : 10.0;
               if (var2.method_31574(class_1802.field_8726) && var6 >= 1.5 && var1.method_6032() > 6.0F) {
                  if (BoryaCookingHelper.canSpeakRawChickenWarning(var1)) {
                     AddonSpeech.speakExact(var1, "Сырую курицу есть не буду, от неё живот заболит!", "грусть", 8, null, null);
                  }

                  this.кончил = true;
                  var3.cancel();
               }
            }
         }
      }
   }

   @Inject(target = @Desc(value = "начатьЕсть", args = {BoryaEntity.class, class_1799.class}, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$markEatingPropActive(BoryaEntity var1, class_1799 var2, CallbackInfo var3) {
      if (var1 != null && !var1.method_6047().method_7960() && var1.method_6047().method_57826(class_9334.field_50075)) {
         CoreBugFixHooks.setEatingPropActive(var1, true);
      }
   }

   @Inject(target = @Desc(value = "есть", args = BoryaEntity.class, ret = void.class), at = @At("HEAD"), remap = false)
   private void boryaaddon$protectEatingFromAbort(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && this.вРуке && this.еда != null && !this.еда.method_7960()) {
         if (this.ждал >= this.пауза && !var1.method_6115()) {
            class_1799 var3 = var1.method_6047();
            if (this.жевал < this.жевать - 1) {
               if (!var3.method_7960() && var3.method_57826(class_9334.field_50075)) {
                  var1.method_6019(class_1268.field_5808);
               }
            } else {
               this.вРуке = false;
               if (var3 == this.костюм
                  || !var3.method_7960() && var3.method_7947() == 1 && var3.method_57826(class_9334.field_50075) && CoreBugFixHooks.isEatingPropActive(var1)) {
                  var1.method_6122(class_1268.field_5808, class_1799.field_8037);
                  var1.method_5946(class_1304.field_6173, 2.0F);
               }
            }
         }
      }
   }

   @Inject(target = @Desc(value = "end", args = BoryaEntity.class, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$clearEatingPropOnEnd(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && CoreBugFixHooks.isEatingPropActive(var1)) {
         CoreBugFixHooks.setEatingPropActive(var1, false);
         class_1799 var3 = var1.method_6047();
         if (!var3.method_7960() && var3.method_7947() == 1 && var3.method_57826(class_9334.field_50075)) {
            var1.method_6122(class_1268.field_5808, class_1799.field_8037);
         }
      }
   }

   @Inject(
      target = @Desc(value = "взятьЕду", args = {BoryaEntity.class, class_3218.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$takeCookedFoodFromChestFirst(BoryaEntity var1, class_3218 var2, CallbackInfo var3) {
      if (var1 != null && var2 != null && this.сундук != null) {
         if (CoreBugFixHooks.isChestProtectedLevel(var2, this.сундук)) {
            var3.cancel();
         } else {
            class_1263 var4 = Box.at(var2, this.сундук);
            if (var4 != null) {
               double var5 = BoryaCookingHelper.computeFoodReserve(var1);
               ArrayList var7 = new ArrayList();
               ArrayList var8 = new ArrayList();

               for (int var9 = 0; var9 < var4.method_5439(); var9++) {
                  class_1799 var10 = var4.method_5438(var9);
                  if (!var10.method_7960()) {
                     if (BoryaCookingHelper.isReadyToEatFood(var10)) {
                        var7.add(var9);
                     } else if (BoryaCookingHelper.isCookableRawFood(var10) && Food.edible(var10) && Food.restores(var10) > 0.0) {
                        var8.add(var9);
                     }
                  }
               }

               var7.sort(Comparator.<Integer>comparingDouble(var1x -> Food.restores(var4.method_5438(var1x))).reversed());
               var8.sort(Comparator.<Integer>comparingDouble(var1x -> {
                  class_1799 var2x = var4.method_5438(var1x);
                  return var2x.method_31574(class_1802.field_8726) ? -1.0 : Food.restores(var2x);
               }).reversed());
               ArrayList var17 = !var7.isEmpty() ? var7 : var8;
               if (var7.isEmpty() && var1.bag() != null) {
                  for (int var18 = 0; var18 < var1.bag().method_5439(); var18++) {
                     class_1799 var11 = var1.bag().method_5438(var18);
                     if (!var11.method_7960() && BoryaCookingHelper.isCookableRawFood(var11) && Food.edible(var11) && Food.restores(var11) > 0.0) {
                        var5 += Food.restores(var11) * var11.method_7947();
                     }
                  }
               }

               for (int var20 : var17) {
                  class_1799 var12 = var4.method_5438(var20);

                  while (var5 < 10.0 && !var12.method_7960()) {
                     double var13 = Food.restores(var12);
                     if (var13 <= 0.0) {
                        break;
                     }

                     class_1799 var15 = var12.method_7971(1);
                     class_1799 var16 = var1.stow(var15);
                     if (!var16.method_7960()) {
                        var12.method_7933(1);
                        var5 = 10.0;
                        break;
                     }

                     var5 += var13;
                  }

                  var4.method_5447(var20, var12.method_7960() ? class_1799.field_8037 : var12);
                  if (var5 >= 10.0) {
                     break;
                  }
               }

               var4.method_5431();
               var3.cancel();
            }
         }
      }
   }
}
