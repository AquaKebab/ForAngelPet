package com.boryaaddon.skills;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Equipable;

public final class BagArmorRules {
   private static volatile BooleanSupplier clientWings = () -> false;

   private BagArmorRules() {
   }

   public static void registerWingsPreview(BooleanSupplier preview) {
      clientWings = Objects.requireNonNull(preview);
   }

   public static boolean tierReady(int tier) {
      try {
         return tier >= 1 && tier <= 4 && OpenSkills.бой() && OpenSkills.открыт("fight", "б" + tier);
      } catch (RuntimeException | LinkageError var1) {
         return false;
      }
   }

   public static boolean permits(int slot, ItemStack stack, boolean clientPreview, boolean writing) {
      if (stack == null || slot < 0 || slot >= 4) {
         return false;
      }

      if (stack.isEmpty()) {
         return writing;
      }

      try {
         Equipable equipment = Equipable.get(stack);
         if (equipment == null || equipment.getEquipmentSlot() != ОкноБори.БРОНЯ[slot]) {
            return false;
         }

         if (stack.is(Items.ELYTRA)) {
            return clientPreview ? clientWings.getAsBoolean() : AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT);
         }

         int tier = Снаряжение.ступеньБрони(stack);
         return tier == 0 || tierReady(tier);
      } catch (RuntimeException | LinkageError var6) {
         return false;
      }
   }
}
