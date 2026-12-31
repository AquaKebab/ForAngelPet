package net.donila.friend.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;

public final class Чары {
   private Чары() {
   }

   public static int уровень(ItemStack вещь, ResourceKey<Enchantment> чары) {
      for (Entry<Holder<Enchantment>> ч : вещь.getEnchantments().entrySet()) {
         if (((Holder)ч.getKey()).is(чары)) {
            return ч.getIntValue();
         }
      }

      return 0;
   }

   public static double эффективность(ItemStack вещь) {
      int у = уровень(вещь, Enchantments.EFFICIENCY);
      return у > 0 ? у * у + 1.0 : 0.0;
   }
}
