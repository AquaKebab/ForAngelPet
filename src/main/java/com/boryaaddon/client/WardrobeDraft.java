package com.boryaaddon.client;

import java.util.ArrayDeque;
import java.util.Random;

final class WardrobeDraft {
   static final int PIECES = 1023;
   static final int BACK = 544;
   static final int LIMIT = 32;
   static final int[] PRESETS = new int[]{13, 9355, 3192, 5516, 10904, 6729};
   private final ArrayDeque<Integer> past = new ArrayDeque<>();
   private final ArrayDeque<Integer> future = new ArrayDeque<>();
   private int baseline;
   private int current;
   private int confirmed = -1;

   WardrobeDraft(int live) {
      this.baseline = this.current = normalize(live);
   }

   int value() {
      return this.current;
   }

   boolean dirty() {
      return this.baseline != this.current;
   }

   boolean canUndo() {
      return !this.past.isEmpty();
   }

   boolean canRedo() {
      return !this.future.isEmpty();
   }

   static int normalize(int v) {
      v &= 16383;
      return (v & 544) == 544 ? v & -513 : v;
   }

   static int colored(int value, int palette) {
      return value & 1023 | (palette & 15) << 10;
   }

   void toggle(int bit) {
      int next = this.current ^ bit;
      if ((bit & 544) != 0 && (next & bit) != 0) {
         next &= ~(544 ^ bit);
      }

      this.change(next);
   }

   void change(int v) {
      int next = normalize(v);
      if (next != this.current) {
         if (this.past.size() == 32) {
            this.past.removeFirst();
         }

         this.past.addLast(this.current);
         this.future.clear();
         this.current = next;
         this.confirmed = -1;
      }
   }

   void undo() {
      if (!this.past.isEmpty()) {
         this.future.addLast(this.current);
         this.current = this.past.removeLast();
         this.confirmed = -1;
      }
   }

   void redo() {
      if (!this.future.isEmpty()) {
         this.past.addLast(this.current);
         this.current = this.future.removeLast();
         this.confirmed = -1;
      }
   }

   void shuffle(Random random) {
      int next = 0;

      for (int i = 0; i < 10; i++) {
         int bit = 1 << i;
         if ((bit & 544) == 0 && random.nextFloat() < (bit == 8 ? 0.8F : 0.35F)) {
            next |= bit;
         }
      }
      next |= switch (random.nextInt(3)) {
         case 1 -> 32;
         case 2 -> 512;
         default -> 0;
      };
      if (next == 0) {
         next = 1;
      }

      next = colored(next, random.nextInt(16));
      if (next == this.current) {
         next ^= 1024;
      }

      this.change(next);
   }

   void observe(int live) {
      live = normalize(live);
      if (live != this.confirmed) {
         this.confirmed = -1;
      }

      if (live != this.baseline && (!this.dirty() || live == this.current)) {
         this.baseline = this.current = live;
         this.past.clear();
         this.future.clear();
         this.confirmed = -1;
      }
   }

   boolean pending(int live) {
      return this.confirmed == normalize(live);
   }

   WardrobeDraft.Result request(int live) {
      this.observe(live);
      live = normalize(live);
      if (!this.dirty()) {
         return WardrobeDraft.Result.CLOSE;
      } else if (live != this.baseline && live != this.confirmed) {
         this.confirmed = live;
         return WardrobeDraft.Result.CONFLICT;
      } else {
         return WardrobeDraft.Result.APPLY;
      }
   }

   enum Result {
      CLOSE,
      APPLY,
      CONFLICT;
   }
}
