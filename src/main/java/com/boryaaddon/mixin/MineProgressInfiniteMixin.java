package com.boryaaddon.mixin;

import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MineProgress.class, priority = 1500, remap = false)
public final class MineProgressInfiniteMixin {
   private static final int[] BASE_COSTS = new int[]{30, 40, 54, 72, 96, 128, 170, 226, 300, 380};
   private static final String[] ALL_MINE_NODES = new String[]{"к1", "к2", "к3", "к4", "к5", "сам", "удача1", "удача2", "удача3", "находки", "факел"};

   @Inject(target = @Desc(value = "естьНаЧтоПотратить", ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$hideMinePointsWhenAllMaxed(CallbackInfoReturnable<Boolean> var0) {
      if (OpenSkills.шахта() && MineProgress.очки() > 0) {
         for (String var4 : ALL_MINE_NODES) {
            if (!MineProgress.скоро(var4) && !MineProgress.взят(var4) && !OpenSkills.открыт("mine", var4)) {
               return;
            }
         }

         var0.setReturnValue(false);
      } else {
         var0.setReturnValue(false);
      }
   }

   private static int xpNeedForMineLevel(int var0) {
      int var1 = Math.max(1, var0);
      int var2 = var1 - 1;
      if (var2 < BASE_COSTS.length) {
         return BASE_COSTS[var2];
      }

      int var3 = var1 - BASE_COSTS.length;
      return Math.min(100000, 380 + var3 * 60);
   }

   @Inject(target = @Desc(value = "нужноОпыта", ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteMineNeed(CallbackInfoReturnable<Integer> var0) {
      int var1 = MineProgress.уровень();
      var0.setReturnValue(xpNeedForMineLevel(var1));
   }

   @Inject(target = @Desc(value = "добавитьОпыт", args = int.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteMineAddXp(int var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 <= 0) {
         var1.setReturnValue(0);
      } else {
         WorldSkills var2 = WorldSkills.get();
         if (var2 == null) {
            var1.setReturnValue(0);
         } else {
            BoryaWorldSkillsInfiniteAccessor var3 = (BoryaWorldSkillsInfiniteAccessor)var2;
            int var4 = Math.max(0, var3.boryaaddon$getMineLevel());
            int var5 = var4;
            int var6 = var4;
            int var7 = Math.max(0, var3.boryaaddon$getMinePoints());
            int var8 = Math.max(0, var3.boryaaddon$getMineXp()) + var0;
            if (var6 == 0 && MineProgress.взят("к1")) {
               var6 = 1;
            }

            if (var6 >= 1) {
               for (int var9 = 0; var9++ < 500; var7++) {
                  int var10 = xpNeedForMineLevel(var6);
                  if (var10 <= 0 || var8 < var10) {
                     break;
                  }

                  var8 -= var10;
                  var6++;
               }
            }

            var3.boryaaddon$setMineLevel(var6);
            var3.boryaaddon$setMinePoints(var7);
            var3.boryaaddon$setMineXp(var8);
            var3.boryaaddon$markChanged();
            var1.setReturnValue(var6 > var5 ? var6 : 0);
         }
      }
   }

   @Inject(target = @Desc("плюсУровень"), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$infiniteMinePlusLevel(CallbackInfo var0) {
      WorldSkills var1 = WorldSkills.get();
      if (var1 != null) {
         BoryaWorldSkillsInfiniteAccessor var2 = (BoryaWorldSkillsInfiniteAccessor)var1;
         int var3 = Math.max(0, var2.boryaaddon$getMineLevel());
         int var4 = Math.max(0, var2.boryaaddon$getMinePoints());
         int var5 = Math.max(0, var2.boryaaddon$getMineXp());
         if (var3 == 0) {
            var3 = 1;
            OpenSkills.открыть("mine", "к1");
         } else {
            var3++;
            var4++;
         }

         for (int var6 = 0; var6++ < 500; var4++) {
            int var7 = xpNeedForMineLevel(var3);
            if (var7 <= 0 || var5 < var7) {
               break;
            }

            var5 -= var7;
            var3++;
         }

         var2.boryaaddon$setMineLevel(var3);
         var2.boryaaddon$setMinePoints(var4);
         var2.boryaaddon$setMineXp(var5);
         var2.boryaaddon$markChanged();
         var0.cancel();
      }
   }
}
