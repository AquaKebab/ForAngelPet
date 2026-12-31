package com.boryaaddon.mixin;

import net.donila.friend.skills.WorldSkills;
import net.minecraft.class_2487;
import net.minecraft.class_7225.class_7874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = WorldSkills.class, remap = false)
public interface WorldSkillsAccessor {
   @Accessor("прожито")
   long boryaaddon$getProzhito();

   @Accessor("прожито")
   void boryaaddon$setProzhito(long value);

   @Accessor("сейчас")
   static void boryaaddon$install(WorldSkills value) {
      throw new AssertionError();
   }

   @Invoker("load")
   static WorldSkills boryaaddon$read(class_2487 tag, class_7874 registries) {
      throw new AssertionError();
   }
}
