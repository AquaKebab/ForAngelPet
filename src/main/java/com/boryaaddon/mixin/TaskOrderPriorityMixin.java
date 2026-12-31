package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaOrderController;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Tasks.class, priority = 1100, remap = false)
public abstract class TaskOrderPriorityMixin {
   @Redirect(
      method = "step(Lnet/donila/friend/entity/BoryaEntity;)V",
      at = @At(value = "INVOKE", target = "Lnet/donila/friend/task/Task;claims(Lnet/donila/friend/entity/BoryaEntity;)Z")
   )
   private boolean boryaaddon$respectPlayerOrderPriority(Task var1, BoryaEntity var2) {
      return !BoryaOrderController.shouldAllowTaskClaim(var2, var1) ? false : var1.claims(var2);
   }
}
