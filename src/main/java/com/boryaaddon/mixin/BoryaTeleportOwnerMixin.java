package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Teleport;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Teleport.class, priority = 1250, remap = false)
public abstract class BoryaTeleportOwnerMixin {
   @Inject(
      target = @Desc(value = "ближний", args = {class_3218.class, BoryaEntity.class}, ret = class_1657.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictTeleportTarget(class_3218 var0, BoryaEntity var1, CallbackInfoReturnable<class_1657> var2) {
      if (var0 != null && var1 != null && !BoryaMultiplayerHelper.isSharedSingleMode(var0.method_8503()) && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var0, var1, -1.0));
      }
   }

   @Inject(
      target = @Desc(value = "перенести", args = {class_3218.class, BoryaEntity.class, class_1657.class, class_2338.class, String.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$preferWalkingOverShortTeleport(
      class_3218 var0, BoryaEntity var1, class_1657 var2, class_2338 var3, String var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (var0 != null && var1 != null && var2 != null && var1.method_37908() == var2.method_37908()) {
         if (CoreBugFixHooks.isAutoTeleportDisabled(var1, var2)) {
            var5.setReturnValue(false);
         } else {
            String var6 = var4 != null ? var4.toLowerCase(Locale.ROOT) : "";
            boolean var7 = var6.contains("выбр") || var6.contains("застр") || var6.contains("шахт") || var6.contains("обвал");
            double var8 = var1.method_5858(var2);
            double var10 = Math.abs(var2.method_23318() - var1.method_23318());
            if (!var7 && var8 < 1296.0 && var10 < 10.0) {
               try {
                  if (!var1.sendTo(var2.method_24515())) {
                     var1.method_5942().method_6335(var2, 1.25);
                  }
               } catch (Throwable var13) {
               }

               var5.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "перенести", args = {class_3218.class, BoryaEntity.class, class_1657.class, class_2338.class, String.class}, ret = boolean.class),
      at = @At("RETURN"),
      remap = false
   )
   private static void boryaaddon$cleanupBurrowAfterTeleport(
      class_3218 var0, BoryaEntity var1, class_1657 var2, class_2338 var3, String var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (Boolean.TRUE.equals(var5.getReturnValue()) && var1 != null && var0 != null) {
         CoreBugFixHooks.onBoryaTeleportedCleanup(var1, var0);
      }
   }
}
