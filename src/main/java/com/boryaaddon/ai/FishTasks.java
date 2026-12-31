package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;

public final class FishTasks {
   private FishTasks() {
   }

   public static final class CoopFishTask implements Task {
      private final FishWorkLogic logic = new FishWorkLogic();

      @Override
      public String name() {
         return "addon_fish_coop";
      }

      @Override
      public int rank() {
         return 5;
      }

      @Override
      public boolean claims(BoryaEntity b) {
         return this.logic.canRun(b, false);
      }

      @Override
      public void begin(BoryaEntity b) {
         this.logic.begin(b, false);
      }

      @Override
      public void tick(BoryaEntity b) {
         this.logic.tick(b, false);
      }

      @Override
      public void end(BoryaEntity b) {
         this.logic.end(b);
      }

      @Override
      public boolean done(BoryaEntity b) {
         return this.logic.isDone(b, false);
      }

      @Override
      public String doing() {
         return "рыбачит за компанию";
      }
   }

   public static final class OrderTask implements Task {
      private final FishWorkLogic logic = new FishWorkLogic();

      @Override
      public String name() {
         return "addon_fish_order";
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
         return "рыбачит у воды";
      }
   }
}
