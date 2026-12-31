package com.boryaaddon.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

final class TrailMemory {
   static final int CAPACITY = 36;
   static final int MAX_AGE = 240;
   static final int MAX_VISITS = 72;
   static final int MAX_EDGES = 8;
   static final int MAX_PROBES = 256;
   private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
   private static final int[] HEIGHTS = new int[]{0, 1, -1};
   private final ArrayDeque<TrailMemory.Mark> trail = new ArrayDeque<>();
   private UUID owner;
   private Object dimension;
   private TrailMemory.Cell prevOwner;
   private TrailMemory.Cell lastAim;
   private TrailMemory.Cell attemptedFrom;
   private long sampledAt;
   private long attemptedAt;
   private long searchStarted = -1L;
   private boolean lastSearching;
   boolean closeDetour;
   private long committedAt = -1L;
   private TrailMemory.Cell committedGoal;

   void sample(UUID var1, Object var2, long var3, TrailMemory.Cell var5, boolean var6) {
      if (!var1.equals(this.owner)
         || !var2.equals(this.dimension)
         || var3 < this.sampledAt
         || var3 - this.sampledAt > 15L
         || this.prevOwner != null && var5.d2(this.prevOwner) > 144.0) {
         this.trail.clear();
         this.owner = var1;
         this.dimension = var2;
         this.lastAim = this.attemptedFrom = null;
         this.lastSearching = false;
         this.resetGrace();
      }

      this.prevOwner = var5;
      this.sampledAt = var3;

      while (!this.trail.isEmpty() && var3 - this.trail.getFirst().tick > 240L) {
         this.trail.removeFirst();
      }

      if (var6) {
         if (!this.trail.isEmpty() && this.trail.getLast().cell.equals(var5)) {
            this.trail.removeLast();
         }

         if (this.trail.size() == 36) {
            this.trail.removeFirst();
         }

         this.trail.addLast(new TrailMemory.Mark(var5, var3));
      }
   }

   boolean waitForSearch(boolean var1, long var2) {
      if (var1 && !this.lastSearching) {
         this.searchStarted = var2;
      }

      this.lastSearching = var1;
      return var1 && var2 >= this.searchStarted && var2 - this.searchStarted < 30L;
   }

   void commit(TrailMemory.Cell var1, long var2) {
      this.committedAt = var2;
      this.committedGoal = var1;
   }

   void resetGrace() {
      this.committedAt = -1L;
      this.committedGoal = null;
   }

   int grace(TrailMemory.Cell var1, long var2) {
      if (this.committedGoal != null && this.committedGoal.equals(var1) && var2 >= this.committedAt && var2 - this.committedAt <= 5L) {
         int var4 = 14 - (int)(var2 - this.committedAt);
         this.resetGrace();
         return var4;
      } else {
         return 0;
      }
   }

   int size() {
      return this.trail.size();
   }

   TrailMemory.Cell next(TrailMemory.Cell var1, TrailMemory.Cell var2, TrailMemory.Grid var3, long var4) {
      if (var4 == this.sampledAt && !(var2.d2(var1) <= (this.closeDetour ? 3 : 22)) && var3.safe(var1)) {
         double var6 = Math.sqrt(var2.d2(var1));
         ArrayList var8 = new ArrayList<>(this.trail);
         int var9 = -1;

         for (int var10 = 0; var10 < var8.size(); var10++) {
            if (((TrailMemory.Mark)var8.get(var10)).cell.d2(var1) <= 2.0) {
               var9 = var10;
            }
         }

         HashMap var32 = new HashMap();

         for (int var11 = var9 + 1; var11 < var8.size(); var11++) {
            TrailMemory.Cell var12 = ((TrailMemory.Mark)var8.get(var11)).cell;
            if (var12.d2(var1) <= 96.0 && var12.d2(var2) >= (this.closeDetour ? 1 : 4)) {
               var32.put(var12, var11);
            }
         }

         HashSet var33 = new HashSet();
         HashMap var34 = new HashMap();
         ArrayDeque var13 = new ArrayDeque();
         var33.add(var1);
         var13.addLast(new TrailMemory.Step(var1, 0));
         TrailMemory.Cell var14 = null;
         double var15 = Double.NEGATIVE_INFINITY;
         boolean var17 = this.lastAim != null && var4 - this.attemptedAt < 80L && this.attemptedFrom.d2(var1) <= 2.0;

         while (!var13.isEmpty()) {
            TrailMemory.Step var18 = (TrailMemory.Step)var13.removeFirst();
            TrailMemory.Cell var19 = var18.cell;
            int var20 = var18.depth;
            if (var20 >= (this.closeDetour ? 1 : 2)
               && var19.d2(var1) >= (this.closeDetour ? 1 : 4)
               && var19.d2(var2) >= (this.closeDetour ? 1 : 4)
               && (!var17 || !var19.equals(this.lastAim))) {
               Integer var21 = (Integer)var32.get(var19);
               double var22 = var6 - Math.sqrt(var19.d2(var2));
               if (var21 != null && var22 >= -2.0 || var22 > 0.9) {
                  double var24 = var22 - var20 * 0.14 - Math.abs(var19.y - var1.y) * 0.1;
                  if (var21 != null) {
                     var24 += 9.0 + (var21 - var8.size()) * 0.2;
                  }

                  if (var24 > var15) {
                     var15 = var24;
                     var14 = var19;
                  }
               }
            }

            if (var20 != 8 && var33.size() < 72 && var34.size() < 256) {
               label163:
               for (int[] var37 : SIDES) {
                  if (var33.size() >= 72) {
                     break;
                  }

                  int[] var25 = HEIGHTS;
                  int var26 = var25.length;
                  int var27 = 0;

                  TrailMemory.Cell var29;
                  while (true) {
                     if (var27 >= var26) {
                        continue label163;
                     }

                     int var28 = var25[var27];
                     if (var34.size() >= 256) {
                        continue label163;
                     }

                     var29 = new TrailMemory.Cell(var19.x + var37[0], var19.y + var28, var19.z + var37[1]);
                     if (Math.abs(var29.y - var1.y) <= 3) {
                        if (var33.contains(var29)) {
                           continue label163;
                        }

                        Boolean var30 = (Boolean)var34.get(var29);
                        if (var30 == null) {
                           var30 = var3.safe(var29);
                           var34.put(var29, var30);
                        }

                        if (var30) {
                           if (var28 == 0) {
                              break;
                           }

                           TrailMemory.Cell var31 = var28 > 0 ? var19 : var29;
                           if (var3.headClear(new TrailMemory.Cell(var31.x, var31.y + 2, var31.z))) {
                              break;
                           }
                        }
                     }

                     var27++;
                  }

                  var33.add(var29);
                  var13.addLast(new TrailMemory.Step(var29, var20 + 1));
               }
            }
         }

         if (var14 != null) {
            this.attemptedAt = var4;
            this.attemptedFrom = var1;
            this.lastAim = var14;
         }

         return var14;
      } else {
         return null;
      }
   }

   record Cell(int x, int y, int z) {
      double d2(TrailMemory.Cell var1) {
         double var2 = (double)this.x - var1.x;
         double var4 = (double)this.y - var1.y;
         double var6 = (double)this.z - var1.z;
         return var2 * var2 + var4 * var4 + var6 * var6;
      }
   }

   interface Grid {
      boolean safe(TrailMemory.Cell var1);

      boolean headClear(TrailMemory.Cell var1);
   }

   record Mark(TrailMemory.Cell cell, long tick) {
   }

   record Step(TrailMemory.Cell cell, int depth) {
   }
}
