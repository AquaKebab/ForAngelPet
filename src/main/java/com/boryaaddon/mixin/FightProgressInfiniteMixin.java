package com.boryaaddon.mixin;

import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FightProgress.class, priority = 1500, remap = false)
public final class FightProgressInfiniteMixin {
   private static final int[] BASE_ZOMBIES = new int[]{2, 3, 4, 5, 6, 8, 11, 15, 20, 27, 36, 47, 63, 84, 112};
   private static final String[] ALL_FIGHT_NODES = new String[]{
      "м1", "м2", "м3", "м4", "м5", "б1", "б2", "б3", "б4", "лук", "скелеты", "крипер", "размах", "щит", "прыжок"
   };

   @Inject(target = @Desc(value = "естьНаЧтоПотратить", ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$hideFightPointsWhenAllMaxed(CallbackInfoReturnable<Boolean> var0) {
      if (OpenSkills.бой() && FightProgress.очки() > 0) {
         for (String var4 : ALL_FIGHT_NODES) {
            if (!FightProgress.взят(var4) && !OpenSkills.открыт("fight", var4)) {
               return;
            }
         }

         var0.setReturnValue(false);
      } else {
         var0.setReturnValue(false);
      }
   }

   private static int xpNeedForFightLevel(int var0) {
      int var1 = Math.max(0, var0);
      if (var1 < BASE_ZOMBIES.length) {
         return BASE_ZOMBIES[var1] * 6;
      }

      int var2 = var1 - (BASE_ZOMBIES.length - 1);
      return Math.min(100000, 672 + var2 * 90);
   }

   @Inject(target = @Desc(value = "нужноОпыта", ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteFightNeed(CallbackInfoReturnable<Integer> var0) {
      int var1 = FightProgress.уровень();
      var0.setReturnValue(xpNeedForFightLevel(var1));
   }

   @Inject(target = @Desc(value = "добавитьОпыт", args = int.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteFightAddXp(int var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 <= 0) {
         var1.setReturnValue(0);
      } else {
         WorldSkills var2 = WorldSkills.get();
         if (var2 == null) {
            var1.setReturnValue(0);
         } else {
            BoryaWorldSkillsInfiniteAccessor var3 = (BoryaWorldSkillsInfiniteAccessor)var2;
            int var4 = Math.max(0, var3.boryaaddon$getFightLevel());
            int var5 = var4;
            int var6 = Math.max(0, var3.boryaaddon$getFightPoints());
            int var7 = Math.max(0, var3.boryaaddon$getFightXp()) + var0;

            for (int var8 = 0; var8++ < 500; var6++) {
               int var9 = xpNeedForFightLevel(var5);
               if (var9 <= 0 || var7 < var9) {
                  break;
               }

               var7 -= var9;
               var5++;
            }

            var3.boryaaddon$setFightLevel(var5);
            var3.boryaaddon$setFightPoints(var6);
            var3.boryaaddon$setFightXp(var7);
            var3.boryaaddon$markChanged();
            var1.setReturnValue(var5 > var4 ? var5 : 0);
         }
      }
   }

   @Inject(target = @Desc("плюсУровень"), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteFightPlusLevel(CallbackInfo var0) {
      WorldSkills var1 = WorldSkills.get();
      if (var1 != null) {
         BoryaWorldSkillsInfiniteAccessor var2 = (BoryaWorldSkillsInfiniteAccessor)var1;
         var2.boryaaddon$setFightLevel(Math.max(0, var2.boryaaddon$getFightLevel()) + 1);
         var2.boryaaddon$setFightPoints(Math.max(0, var2.boryaaddon$getFightPoints()) + 1);
         var2.boryaaddon$markChanged();
         var0.cancel();
      }
   }
}
