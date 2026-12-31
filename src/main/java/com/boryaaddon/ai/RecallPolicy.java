package com.boryaaddon.ai;

import java.util.Set;
import java.util.UUID;

final class RecallPolicy {
   private static final Set<String> FAR_FOLLOW = Set.of(
      "боря за мной",
      "боря иди за мной",
      "боря следуй за мной",
      "боря пошли со мной",
      "боря пойдем со мной",
      "боря ходи за мной",
      "боря идем со мной",
      "за мной боря",
      "иди за мной боря",
      "следуй за мной боря"
   );

   static boolean namedFollow(String var0) {
      return var0 != null && FAR_FOLLOW.contains(var0);
   }

   static boolean roomToRetry(double var0, int var2, boolean var3) {
      return var0 > 3.99 && var0 <= 22.0 && (Math.abs(var2) >= 2 || !var3);
   }

   static boolean mayUse(UUID var0, UUID var1, UUID var2, UUID var3) {
      return var2 != null && !var2.equals(var0) ? false : var3 == null || var3.equals(var1);
   }

   static boolean mayAutobind(UUID var0, UUID var1) {
      return var0 == null || var0.equals(var1);
   }
}
