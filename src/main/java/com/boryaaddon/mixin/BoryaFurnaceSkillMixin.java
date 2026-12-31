package com.boryaaddon.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.OpenSkills;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaProgress.class, priority = 1100, remap = false)
public final class BoryaFurnaceSkillMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   private static String[] ЗА_ОЧКО;

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void boryaaddon$appendFurnaceSkillId(CallbackInfo var0) {
      if (ЗА_ОЧКО != null) {
         ArrayList var1 = new ArrayList<>(Arrays.asList(ЗА_ОЧКО));
         if (!var1.contains("печка")) {
            var1.add("печка");
            ЗА_ОЧКО = var1.toArray(new String[0]);
         }
      }
   }

   @Inject(target = @Desc(value = "доступен", args = String.class, ret = boolean.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$checkFurnaceSkillPrereqs(String var0, CallbackInfoReturnable<Boolean> var1) {
      if (var0 != null) {
         if ("печка".equals(var0)) {
            boolean var2 = OpenSkills.открыт("borya", "печка");
            boolean var3 = !var2 && OpenSkills.открыт("borya", "добыча");
            var1.setReturnValue(var3);
         } else if ("ловк5".equals(var0) && Boolean.TRUE.equals(var1.getReturnValue()) && !OpenSkills.открыт("borya", "печка")) {
            var1.setReturnValue(false);
         }
      }
   }
}
