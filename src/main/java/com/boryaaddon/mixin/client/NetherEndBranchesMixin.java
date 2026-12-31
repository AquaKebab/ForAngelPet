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

@Mixin(value = SkillBranches.class, priority = 1200, remap = false)
public final class NetherEndBranchesMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   public static List<SkillBranches.Ветка> ВСЕ;

   @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
   private static void boryaaddon$addNetherEndAndFixGlint(CallbackInfo var0) {
      if (ВСЕ != null) {
         boolean var1 = false;
         boolean var2 = false;

         for (SkillBranches.Ветка var4 : ВСЕ) {
            if ("nether".equals(var4.id())) {
               var1 = true;
            } else if ("end".equals(var4.id())) {
               var2 = true;
            }
         }

         ArrayList var13 = new ArrayList(ВСЕ.size() + 2);

         for (SkillBranches.Ветка var5 : ВСЕ) {
            int var6 = switch (var5.id()) {
               case "borya" -> 0;
               case "herd" -> 40;
               case "fight" -> 80;
               case "nether" -> 120;
               case "end" -> 160;
               case "fish" -> -160;
               case "friend" -> -120;
               case "garden" -> -80;
               case "mine" -> -40;
               default -> var5.угол();
            };
            ArrayList var17 = new ArrayList(var5.ступени().size());
            boolean var18 = "friend".equals(var5.id());
            List var9 = List.of(
               new SkillBranches.Доля("cooked_salmon", 30.0),
               new SkillBranches.Доля("sweet_berries", 24.0),
               new SkillBranches.Доля("poppy", 20.0),
               new SkillBranches.Доля("cookie", 16.0),
               new SkillBranches.Доля("golden_apple", 10.0)
            );

            for (SkillBranches.Ступень var11 : var5.ступени()) {
               List var12 = !var18 || var11.лут() != null && !var11.лут().isEmpty() ? var11.лут() : var9;
               var17.add(
                  new SkillBranches.Ступень(
                     var11.значок(), var11.спрайт(), var11.текстура(), false, false, var11.dx(), var11.dy(), var12, var11.звукМеча(), false
                  )
               );
            }

            var13.add(new SkillBranches.Ветка(var5.id(), var5.название(), var5.цвет(), var6, var5.уровень(), var5.опыт(), var5.очки(), List.copyOf(var17)));
         }

         if (!var1) {
            List var15 = List.of(
               makeTier(
                  "blaze_powder",
                  List.of(new SkillBranches.Доля("blaze_powder", 40.0), new SkillBranches.Доля("quartz", 35.0), new SkillBranches.Доля("gold_nugget", 25.0))
               ),
               makeTier(
                  "magma_cream",
                  List.of(new SkillBranches.Доля("magma_cream", 40.0), new SkillBranches.Доля("blaze_powder", 35.0), new SkillBranches.Доля("quartz", 25.0))
               ),
               makeTier(
                  "ghast_tear",
                  List.of(new SkillBranches.Доля("ghast_tear", 35.0), new SkillBranches.Доля("gold_ingot", 35.0), new SkillBranches.Доля("blaze_rod", 30.0))
               ),
               makeTier(
                  "netherite_scrap",
                  List.of(
                     new SkillBranches.Доля("netherite_scrap", 40.0), new SkillBranches.Доля("gold_ingot", 30.0), new SkillBranches.Доля("ghast_tear", 30.0)
                  )
               ),
               makeTier(
                  "nether_star",
                  List.of(
                     new SkillBranches.Доля("nether_star", 30.0), new SkillBranches.Доля("netherite_scrap", 40.0), new SkillBranches.Доля("blaze_rod", 30.0)
                  )
               )
            );
            var13.add(new SkillBranches.Ветка("nether", "Ад", 15094016, 120, 1, 0.0F, 0, var15));
         }

         if (!var2) {
            List var16 = List.of(
               makeTier("ender_pearl", List.of(new SkillBranches.Доля("ender_pearl", 55.0), new SkillBranches.Доля("chorus_fruit", 45.0))),
               makeTier(
                  "ender_eye",
                  List.of(new SkillBranches.Доля("ender_eye", 45.0), new SkillBranches.Доля("ender_pearl", 35.0), new SkillBranches.Доля("chorus_fruit", 20.0))
               ),
               makeTier(
                  "shulker_shell",
                  List.of(
                     new SkillBranches.Доля("shulker_shell", 45.0), new SkillBranches.Доля("ender_eye", 30.0), new SkillBranches.Доля("phantom_membrane", 25.0)
                  )
               ),
               makeTier(
                  "chorus_fruit",
                  List.of(
                     new SkillBranches.Доля("shulker_shell", 40.0),
                     new SkillBranches.Доля("popped_chorus_fruit", 35.0),
                     new SkillBranches.Доля("ender_pearl", 25.0)
                  )
               ),
               makeTier(
                  "dragon_breath",
                  List.of(
                     new SkillBranches.Доля("dragon_breath", 45.0), new SkillBranches.Доля("shulker_shell", 35.0), new SkillBranches.Доля("ender_eye", 20.0)
                  )
               )
            );
            var13.add(new SkillBranches.Ветка("end", "Энд", 11158783, 160, 1, 0.0F, 0, var16));
         }

         ВСЕ = List.copyOf(var13);
      }
   }

   private static SkillBranches.Ступень makeTier(String var0, List<SkillBranches.Доля> var1) {
      return new SkillBranches.Ступень(var0, false, var0, false, false, -0.5F, -2.0F, var1, null, false);
   }
}
