package com.boryaaddon.mixin;

import com.boryaaddon.skills.AddonSkillsData;
import com.boryaaddon.skills.ProgressClock;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.WorldSkills;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaProgress.class, remap = false)
public abstract class BoryaProgressMixin {
   @Unique
   private static long boryaaddon$beforeProzhito = -1L;

   @Inject(target = @Desc(value = "тик", args = ServerLevel.class), at = @At("HEAD"), remap = false)
   private static void boryaaddon$captureBefore(ServerLevel level, CallbackInfo ci) {
      boryaaddon$beforeProzhito = ((WorldSkillsAccessor)WorldSkills.get()).boryaaddon$getProzhito();
   }

   @Inject(target = @Desc(value = "тик", args = ServerLevel.class), at = @At("TAIL"), remap = false)
   private static void boryaaddon$boostBoryaProgress(ServerLevel level, CallbackInfo ci) {
      long before = boryaaddon$beforeProzhito;
      if (before >= 0L) {
         WorldSkills ws = WorldSkills.get();
         WorldSkillsAccessor acc = (WorldSkillsAccessor)ws;
         long raw = acc.boryaaddon$getProzhito() - before;
         if (raw > 0L) {
            long credit = ProgressClock.credit(raw, level);
            if (credit <= 200L) {
               credit = AddonSkillsData.applyAllBranchLongBonus("native_borya", credit);
            }

            if (credit != raw) {
               acc.boryaaddon$setProzhito(before + credit);
               ws.setDirty();
            }
         }
      }
   }
}
