package com.boryaaddon.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

@Mixin(BoryaProgress.class)
public final class BoryaProgressExtraMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   private static String[] ЗА_ОЧКО;

   @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
   private static void boryaaddon$appendExtraBoryaSkills(CallbackInfo ci) {
      List<String> list = new ArrayList<>(Arrays.asList(ЗА_ОЧКО));

      for (String id : new String[]{"ловк5", "вын1", "вын3", "вын5", "меш2", "меш3", "меш5"}) {
         if (!list.contains(id)) {
            list.add(id);
         }
      }

      ЗА_ОЧКО = list.toArray(new String[0]);
   }

   @Inject(target = @Desc(value = "доступен", args = String.class, ret = boolean.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$enforcePrereqs(String id, CallbackInfoReturnable<Boolean> cir) {
      if (Boolean.TRUE.equals(cir.getReturnValue()) && id != null) {
         boolean ok = switch (id) {
            case "ловк5" -> OpenSkills.открыт("borya", "добыча");
            case "вын3" -> OpenSkills.открыт("borya", "вын1");
            case "вын5" -> OpenSkills.открыт("borya", "вын3");
            case "меш3" -> OpenSkills.открыт("borya", "меш2");
            case "меш5" -> OpenSkills.открыт("borya", "меш3");
            default -> true;
         };
         if (!ok) {
            cir.setReturnValue(false);
         }
      }
   }
}
