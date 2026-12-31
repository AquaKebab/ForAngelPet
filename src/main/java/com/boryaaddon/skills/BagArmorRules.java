package com.boryaaddon.skills;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_5151;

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

   public static boolean permits(int slot, class_1799 stack, boolean clientPreview, boolean writing) {
      if (stack == null || slot < 0 || slot >= 4) {
         return false;
      }

      if (stack.method_7960()) {
         return writing;
      }

      try {
         class_5151 equipment = class_5151.method_48957(stack);
         if (equipment == null || equipment.method_7685() != ОкноБори.БРОНЯ[slot]) {
            return false;
         }

         if (stack.method_31574(class_1802.field_8833)) {
            return clientPreview ? clientWings.getAsBoolean() : AddonSkillsData.has(AddonSkill.END_ELYTRA_FLIGHT);
         }

         int tier = Снаряжение.ступеньБрони(stack);
         return tier == 0 || tierReady(tier);
      } catch (RuntimeException | LinkageError var6) {
         return false;
      }
   }
}
