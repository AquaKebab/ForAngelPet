package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;

public final class ChestSortTask implements Task {
   private final ChestSortLogic logic = new ChestSortLogic();

   @Override
   public String name() {
      return "addon_sort_chests";
   }

   @Override
   public int rank() {
      return 14;
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      return this.logic.canRun(var1);
   }

   @Override
   public void begin(BoryaEntity var1) {
      this.logic.begin(var1);
   }

   @Override
   public void tick(BoryaEntity var1) {
      this.logic.tick(var1);
   }

   @Override
   public boolean done(BoryaEntity var1) {
      return this.logic.isDone(var1);
   }

   @Override
   public void end(BoryaEntity var1) {
      this.logic.end(var1);
   }
}
