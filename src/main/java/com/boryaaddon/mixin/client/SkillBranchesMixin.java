package com.boryaaddon.mixin.client;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.skills.SkillBranches;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkillBranches.class, remap = false)
public final class SkillBranchesMixin {
   @Shadow
   @Final
   @Mutable
   public static List<SkillBranches.Ветка> ВСЕ;

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void boryaaddon$addFishingBranch(CallbackInfo ci) {
      if (ВСЕ != null) {
         for (SkillBranches.Ветка existing : ВСЕ) {
            if ("fish".equals(existing.id())) {
               return;
            }
         }

         List<SkillBranches.Ветка> rebuilt = new ArrayList<>(ВСЕ.size() + 1);

         for (SkillBranches.Ветка b : ВСЕ) {
            int newAngle = switch (b.id()) {
               case "borya" -> 0;
               case "herd" -> 51;
               case "fight" -> 103;
               case "friend" -> -154;
               case "garden" -> -103;
               case "mine" -> -51;
               default -> b.угол();
            };
            rebuilt.add(new SkillBranches.Ветка(b.id(), b.название(), b.цвет(), newAngle, b.уровень(), b.опыт(), b.очки(), b.ступени()));
         }

         List<SkillBranches.Ступень> fishTiers = List.of(
            fishTier(
               false,
               List.of(
                  new SkillBranches.Доля("cod", 45.0),
                  new SkillBranches.Доля("salmon", 30.0),
                  new SkillBranches.Доля("kelp", 15.0),
                  new SkillBranches.Доля("lily_pad", 10.0)
               )
            ),
            fishTier(
               false,
               List.of(
                  new SkillBranches.Доля("cod", 30.0),
                  new SkillBranches.Доля("salmon", 35.0),
                  new SkillBranches.Доля("tropical_fish", 15.0),
                  new SkillBranches.Доля("pufferfish", 10.0),
                  new SkillBranches.Доля("ink_sac", 10.0)
               )
            ),
            fishTier(
               false,
               List.of(
                  new SkillBranches.Доля("salmon", 25.0),
                  new SkillBranches.Доля("tropical_fish", 20.0),
                  new SkillBranches.Доля("pufferfish", 15.0),
                  new SkillBranches.Доля("nautilus_shell", 14.0),
                  new SkillBranches.Доля("name_tag", 13.0),
                  new SkillBranches.Доля("saddle", 13.0)
               )
            ),
            fishTier(
               true,
               List.of(
                  new SkillBranches.Доля("tropical_fish", 20.0),
                  new SkillBranches.Доля("nautilus_shell", 20.0),
                  new SkillBranches.Доля("prismarine_crystals", 16.0),
                  new SkillBranches.Доля("enchanted_book", 16.0),
                  new SkillBranches.Доля("name_tag", 14.0),
                  new SkillBranches.Доля("saddle", 14.0)
               )
            ),
            fishTier(
               true,
               List.of(
                  new SkillBranches.Доля("heart_of_the_sea", 20.0),
                  new SkillBranches.Доля("nautilus_shell", 22.0),
                  new SkillBranches.Доля("enchanted_book", 18.0),
                  new SkillBranches.Доля("tropical_fish", 16.0),
                  new SkillBranches.Доля("prismarine_crystals", 14.0),
                  new SkillBranches.Доля("pufferfish", 10.0)
               )
            )
         );
         rebuilt.add(new SkillBranches.Ветка("fish", "Рыбалка", 3909887, 154, 1, 0.25F, 0, fishTiers));
         ВСЕ = List.copyOf(rebuilt);
      }
   }

   private static SkillBranches.Ступень fishTier(boolean glint, List<SkillBranches.Доля> loot) {
      return new SkillBranches.Ступень("fishing_rod", false, "fishing_rod", glint, false, -0.5F, -2.0F, loot, null, false);
   }
}
