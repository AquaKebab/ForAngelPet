package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;

public final class GardenTasks {
   private GardenTasks() {
   }

   public static final class OrderTask implements Task {
      private final GardenWorkLogic logic = new GardenWorkLogic();

      @Override
      public String name() {
         return "addon_garden_order";
      }

      @Override
      public int rank() {
         return 11;
      }

      @Override
      public boolean claims(BoryaEntity b) {
         return this.logic.canRun(b, true);
      }

      @Override
      public void begin(BoryaEntity b) {
         this.logic.begin(b, true);
      }

      @Override
      public void tick(BoryaEntity b) {
         this.logic.tick(b, true);
      }

      @Override
      public void end(BoryaEntity b) {
         this.logic.end(b);
      }

      @Override
      public boolean done(BoryaEntity b) {
         return this.logic.isDone(b, true);
      }

      @Override
      public String doing() {
         return "занимается огородом";
      }
   }
}
