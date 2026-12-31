package com.boryaaddon.ai;

import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;

public final class ToolCheckHelper {
   private ToolCheckHelper() {
   }

   public static boolean isNotNearlyBroken(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      }

      if (!var0.isDamageableItem()) {
         return true;
      }

      int var1 = var0.getMaxDamage();
      if (var1 <= 0) {
         return true;
      }

      int var2 = var1 - var0.getDamageValue();
      return var2 > Math.max(4, var1 / 10);
   }

   public static boolean hasWorkingItem(BoryaEntity var0, Predicate<ItemStack> var1) {
      if (var0 != null && var1 != null) {
         ItemStack var2 = var0.getMainHandItem();
         if (var1.test(var2) && isNotNearlyBroken(var2)) {
            return true;
         }

         ItemStack var3 = var0.getOffhandItem();
         if (var1.test(var3) && isNotNearlyBroken(var3)) {
            return true;
         }

         Container var4 = var0.bag();
         if (var4 != null) {
            int var5 = var4.getContainerSize();

            for (int var6 = 0; var6 < var5; var6++) {
               ItemStack var7 = var4.getItem(var6);
               if (var1.test(var7) && isNotNearlyBroken(var7)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasAnyWorkingPickaxe(BoryaEntity var0) {
      return hasWorkingItem(var0, var0x -> !var0x.isEmpty() && var0x.getItem() instanceof PickaxeItem);
   }

   public static int effectiveToolTier(BoryaEntity var0, Predicate<ItemStack> var1, int var2) {
      if (var2 > 0 && hasWorkingItem(var0, var1)) {
         return Math.max(var2, 5);
      } else {
         return hasWorkingItem(var0, var1) ? 5 : var2;
      }
   }

   public static boolean isAnyToolCategory(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         return var1 instanceof PickaxeItem
            || var1 instanceof SwordItem
            || var1 instanceof AxeItem
            || var1 instanceof ShovelItem
            || var1 instanceof HoeItem
            || var1 instanceof TieredItem;
      } else {
         return false;
      }
   }

   public static int toolTierRank(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         if (var0.getItem() instanceof TieredItem var2) {
            Tier var3 = var2.getTier();
            if (var3 == Tiers.NETHERITE) {
               return 5;
            }

            if (var3 == Tiers.DIAMOND) {
               return 4;
            }

            if (var3 == Tiers.IRON) {
               return 3;
            }

            if (var3 == Tiers.STONE) {
               return 2;
            }

            if (var3 != Tiers.WOOD && var3 != Tiers.GOLD) {
               float var4 = var3.getAttackDamageBonus();
               if (var4 >= 4.0F) {
                  return 5;
               } else if (var4 >= 3.0F) {
                  return 4;
               } else if (var4 >= 2.0F) {
                  return 3;
               } else {
                  return var4 >= 1.0F ? 2 : 1;
               }
            } else {
               return 1;
            }
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }
}
