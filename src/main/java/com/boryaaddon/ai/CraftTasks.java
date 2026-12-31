package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;

public final class CraftTasks {
   private CraftTasks() {
   }

   public static final class AutoTask implements Task {
      private final CraftWorkLogic logic = new CraftWorkLogic();

      @Override
      public String name() {
         return "addon_craft_auto";
      }

      @Override
      public int rank() {
         return 8;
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
}
