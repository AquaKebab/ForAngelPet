package com.boryaaddon.mixin.client;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.donila.friend.client.skills.SkillBranches;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkillBranches.class, priority = 1500, remap = false)
public final class BoryaCoopBranchListMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   public static List<SkillBranches.Ветка> ВСЕ;

   @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
   private static void boryaaddon$makeBranchesMutable(CallbackInfo var0) {
      if (ВСЕ != null && !(ВСЕ instanceof CopyOnWriteArrayList)) {
         ВСЕ = new CopyOnWriteArrayList<>(ВСЕ);
      }
   }
}
