package com.boryaaddon.mixin;

import net.donila.friend.skills.WorldSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = WorldSkills.class, remap = false)
public interface BoryaWorldSkillsInfiniteAccessor {
   @Accessor("уровеньБоя")
   int boryaaddon$getFightLevel();

   @Accessor("уровеньБоя")
   void boryaaddon$setFightLevel(int var1);

   @Accessor("очкиБоя")
   int boryaaddon$getFightPoints();

   @Accessor("очкиБоя")
   void boryaaddon$setFightPoints(int var1);

   @Accessor("опытБоя")
   int boryaaddon$getFightXp();

   @Accessor("опытБоя")
   void boryaaddon$setFightXp(int var1);

   @Accessor("уровеньШахты")
   int boryaaddon$getMineLevel();

   @Accessor("уровеньШахты")
   void boryaaddon$setMineLevel(int var1);

   @Accessor("очкиШахты")
   int boryaaddon$getMinePoints();

   @Accessor("очкиШахты")
   void boryaaddon$setMinePoints(int var1);

   @Accessor("опытШахты")
   int boryaaddon$getMineXp();

   @Accessor("опытШахты")
   void boryaaddon$setMineXp(int var1);

   @Invoker("изменено")
   void boryaaddon$markChanged();
}
