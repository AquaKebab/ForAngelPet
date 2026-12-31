package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.ДелоСтрокой;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ДелоСтрокой.class, remap = false)
public final class TaskStatusMixin {
   @Inject(target = @Desc(value = "из", args = BoryaEntity.class, ret = ДелоСтрокой.Дело.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$statusForAddonTask(BoryaEntity borya, CallbackInfoReturnable<ДелоСтрокой.Дело> cir) {
      if (borya != null && borya.tasks() != null) {
         String now = borya.tasks().now();
         if (now != null && now.startsWith("addon_")) {
            AddonBoryaState.Data d = AddonBoryaState.of(borya);
            if (d.statusText != null && !d.statusText.isEmpty()) {
               cir.setReturnValue(new ДелоСтрокой.Дело(d.statusText, new ItemStack(d.statusIcon), 0));
            }
         }
      }
   }
}
