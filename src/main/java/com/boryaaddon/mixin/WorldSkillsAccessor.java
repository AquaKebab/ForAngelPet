package com.boryaaddon.mixin;

import net.donila.friend.skills.WorldSkills;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup.Provider;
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
   static WorldSkills boryaaddon$read(CompoundTag tag, Provider registries) {
      throw new AssertionError();
   }
}
