package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonReactTask;
import com.boryaaddon.ai.ChestSortTask;
import com.boryaaddon.ai.CraftTasks;
import com.boryaaddon.ai.FishTasks;
import com.boryaaddon.ai.FriendCareTask;
import com.boryaaddon.ai.FriendGiftTask;
import com.boryaaddon.ai.FriendLootRescueTask;
import com.boryaaddon.ai.GardenTasks;
import com.boryaaddon.ai.HerdTasks;
import com.boryaaddon.ai.TargetedMineTask;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tasks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Tasks.class, remap = false)
public final class TasksMixin {
   @Shadow
   @Final
   private List<Task> all;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void boryaaddon$registerAddonTasks(List<Task> tasks, CallbackInfo ci) {
      this.all.add(new AddonReactTask());
      this.all.add(new FriendLootRescueTask());
      this.all.add(new FriendCareTask());
      this.all.add(new FriendGiftTask());
      this.all.add(new HerdTasks.OrderTask());
      this.all.add(new HerdTasks.CoopFeedTask());
      this.all.add(new HerdTasks.AutoTask());
      this.all.add(new GardenTasks.OrderTask());
      this.all.add(new FishTasks.OrderTask());
      this.all.add(new FishTasks.CoopFishTask());
      this.all.add(new CraftTasks.AutoTask());
      this.all.add(new TargetedMineTask());
      this.all.add(new ChestSortTask());
      this.all.sort(Comparator.comparingInt(Task::rank).reversed());
   }
}
