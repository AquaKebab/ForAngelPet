package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.ArrayList;
import java.util.Comparator;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponents;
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
   private BlockPos сундук;
   @Shadow(remap = false)
   private ItemStack еда;
   @Shadow(remap = false)
   private ItemStack костюм;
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
            if (var1.level() instanceof ServerLevel var3
               && !BoryaCookingHelper.hasReadyFoodInBag(var1)
               && BoryaCookingHelper.hasRawFoodInBag(var1)
               && var1.meters() != null) {
               double var6 = var1.meters().value("сытость");
               if (var6 < 6.5 && BoryaCookingHelper.canCookNearbyOrField(var1, var3) && BoryaCookingHelper.tryStartHungryCook(var1, var3)) {
                  var2.setReturnValue(false);
                  return;
               }

               if (BoryaCookingHelper.pickBestFoodToEat(var1, var6).isEmpty() && BoryaCookingHelper.shouldBlockFoodHunting(var1, var3)) {
                  var2.setReturnValue(false);
               }
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "можноОхотиться", args = {BoryaEntity.class, ServerLevel.class, double.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$noHuntWhenAlreadyHasFood(BoryaEntity var0, ServerLevel var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      if (BoryaCookingHelper.shouldBlockFoodHunting(var0, var1)) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "выбрать", args = {BoryaEntity.class, double.class}, ret = ItemStack.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$pickCookedFoodFirst(BoryaEntity var0, double var1, CallbackInfoReturnable<ItemStack> var3) {
      if (var0 != null) {
         ItemStack var4 = BoryaCookingHelper.pickBestFoodToEat(var0, var1);
         var3.setReturnValue(var4 != null ? var4 : ItemStack.EMPTY);
      }
   }

   @Inject(
      target = @Desc(value = "начатьЕсть", args = {BoryaEntity.class, ItemStack.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$interceptRawEating(BoryaEntity var1, ItemStack var2, CallbackInfo var3) {
      if (var1 != null && var2 != null && !var2.isEmpty()) {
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

               if (var1.level() instanceof ServerLevel var4 && BoryaCookingHelper.tryStartHungryCook(var1, var4)) {
                  this.кончил = true;
                  var3.cancel();
                  return;
               }

               double var6 = var1.meters() != null ? var1.meters().value("сытость") : 10.0;
               if (var2.is(Items.CHICKEN) && var6 >= 1.5 && var1.getHealth() > 6.0F) {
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

   @Inject(target = @Desc(value = "начатьЕсть", args = {BoryaEntity.class, ItemStack.class}, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$markEatingPropActive(BoryaEntity var1, ItemStack var2, CallbackInfo var3) {
      if (var1 != null && !var1.getMainHandItem().isEmpty() && var1.getMainHandItem().has(DataComponents.FOOD)) {
         CoreBugFixHooks.setEatingPropActive(var1, true);
      }
   }

   @Inject(target = @Desc(value = "есть", args = BoryaEntity.class, ret = void.class), at = @At("HEAD"), remap = false)
   private void boryaaddon$protectEatingFromAbort(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && this.вРуке && this.еда != null && !this.еда.isEmpty()) {
         if (this.ждал >= this.пауза && !var1.isUsingItem()) {
            ItemStack var3 = var1.getMainHandItem();
            if (this.жевал < this.жевать - 1) {
               if (!var3.isEmpty() && var3.has(DataComponents.FOOD)) {
                  var1.startUsingItem(InteractionHand.MAIN_HAND);
               }
            } else {
               this.вРуке = false;
               if (var3 == this.костюм
                  || !var3.isEmpty() && var3.getCount() == 1 && var3.has(DataComponents.FOOD) && CoreBugFixHooks.isEatingPropActive(var1)) {
                  var1.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                  var1.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
               }
            }
         }
      }
   }

   @Inject(target = @Desc(value = "end", args = BoryaEntity.class, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$clearEatingPropOnEnd(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && CoreBugFixHooks.isEatingPropActive(var1)) {
         CoreBugFixHooks.setEatingPropActive(var1, false);
         ItemStack var3 = var1.getMainHandItem();
         if (!var3.isEmpty() && var3.getCount() == 1 && var3.has(DataComponents.FOOD)) {
            var1.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         }
      }
   }

   @Inject(
      target = @Desc(value = "взятьЕду", args = {BoryaEntity.class, ServerLevel.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$takeCookedFoodFromChestFirst(BoryaEntity var1, ServerLevel var2, CallbackInfo var3) {
      if (var1 != null && var2 != null && this.сундук != null) {
         if (CoreBugFixHooks.isChestProtectedLevel(var2, this.сундук)) {
            var3.cancel();
         } else {
            Container var4 = Box.at(var2, this.сундук);
            if (var4 != null) {
               double var5 = BoryaCookingHelper.computeFoodReserve(var1);
               ArrayList var7 = new ArrayList();
               ArrayList var8 = new ArrayList();

               for (int var9 = 0; var9 < var4.getContainerSize(); var9++) {
                  ItemStack var10 = var4.getItem(var9);
                  if (!var10.isEmpty()) {
                     if (BoryaCookingHelper.isReadyToEatFood(var10)) {
                        var7.add(var9);
                     } else if (BoryaCookingHelper.isCookableRawFood(var10) && Food.edible(var10) && Food.restores(var10) > 0.0) {
                        var8.add(var9);
                     }
                  }
               }

               var7.sort(Comparator.<Integer>comparingDouble(var1x -> Food.restores(var4.getItem(var1x))).reversed());
               var8.sort(Comparator.<Integer>comparingDouble(var1x -> {
                  ItemStack var2x = var4.getItem(var1x);
                  return var2x.is(Items.CHICKEN) ? -1.0 : Food.restores(var2x);
               }).reversed());
               ArrayList var17 = !var7.isEmpty() ? var7 : var8;
               if (var7.isEmpty() && var1.bag() != null) {
                  for (int var18 = 0; var18 < var1.bag().getContainerSize(); var18++) {
                     ItemStack var11 = var1.bag().getItem(var18);
                     if (!var11.isEmpty() && BoryaCookingHelper.isCookableRawFood(var11) && Food.edible(var11) && Food.restores(var11) > 0.0) {
                        var5 += Food.restores(var11) * var11.getCount();
                     }
                  }
               }

               for (int var20 : var17) {
                  ItemStack var12 = var4.getItem(var20);

                  while (var5 < 10.0 && !var12.isEmpty()) {
                     double var13 = Food.restores(var12);
                     if (var13 <= 0.0) {
                        break;
                     }

                     ItemStack var15 = var12.split(1);
                     ItemStack var16 = var1.stow(var15);
                     if (!var16.isEmpty()) {
                        var12.grow(1);
                        var5 = 10.0;
                        break;
                     }

                     var5 += var13;
                  }

                  var4.setItem(var20, var12.isEmpty() ? ItemStack.EMPTY : var12);
                  if (var5 >= 10.0) {
                     break;
                  }
               }

               var4.setChanged();
               var3.cancel();
            }
         }
      }
   }
}
