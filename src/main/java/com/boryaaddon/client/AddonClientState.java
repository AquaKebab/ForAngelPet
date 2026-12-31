package com.boryaaddon.client;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_3532;

public final class AddonClientState {
   private static final Map<AddonBranch, AddonClientState.ClientBranch> BRANCHES = new EnumMap<>(AddonBranch.class);

   private AddonClientState() {
   }

   public static synchronized AddonClientState.ClientBranch get(AddonBranch var0) {
      return BRANCHES.computeIfAbsent(var0, var0x -> new AddonClientState.ClientBranch());
   }

   public static synchronized AddonClientState.ClientBranch byId(String var0) {
      AddonBranch var1 = AddonBranch.byId(var0);
      return var1 == null ? null : get(var1);
   }

   public static synchronized void applySync(AddonBranch var0, boolean var1, int var2, int var3, int var4, Set<String> var5) {
      AddonClientState.ClientBranch var6 = get(var0);
      var6.discovered = var1;
      var6.level = var2;
      var6.xp = var3;
      var6.shownTier = var4;
      var6.unlocked.clear();
      var6.unlocked.addAll(var5);
   }

   public static synchronized void resetOnDisconnect() {
      for (AddonBranch var3 : AddonBranch.values()) {
         AddonClientState.ClientBranch var4 = get(var3);
         var4.discovered = false;
         var4.level = 0;
         var4.xp = 0;
         var4.shownTier = 1;
         var4.unlocked.clear();
      }
   }

   public static synchronized boolean has(AddonSkill var0) {
      return var0 != null && get(var0.branch).unlocked.contains(var0.id);
   }

   public static synchronized boolean canUnlock(AddonSkill var0) {
      if (var0 == null) {
         return false;
      }

      AddonClientState.ClientBranch var1 = get(var0.branch);
      if (!var1.discovered) {
         return false;
      }

      if (var1.unlocked.contains(var0.id)) {
         return false;
      }

      if (AddonSkillsData.remainingForTier(var0.branch, var1.unlocked, var0.tier) > 0) {
         return false;
      }

      if (var1.availablePoints() <= 0) {
         return false;
      }

      for (String var5 : var0.parents) {
         if (!var1.unlocked.contains(var5)) {
            return false;
         }
      }

      return true;
   }

   public static synchronized boolean isTierWallUnlocked(AddonBranch var0, int var1) {
      AddonClientState.ClientBranch var2 = get(var0);
      return var2.discovered && AddonSkillsData.remainingForTier(var0, var2.unlocked, var1) == 0;
   }

   public static synchronized boolean parentsMet(AddonSkill var0) {
      if (var0 == null) {
         return false;
      }

      AddonClientState.ClientBranch var1 = get(var0.branch);

      for (String var5 : var0.parents) {
         if (!var1.unlocked.contains(var5)) {
            return false;
         }
      }

      return true;
   }

   public static synchronized void markLocalTierSeen(AddonBranch var0, int var1) {
      if (var0 != null) {
         AddonClientState.ClientBranch var2 = get(var0);
         if (var1 > var2.shownTier) {
            var2.shownTier = class_3532.method_15340(var1, 1, 5);
         }
      }
   }

   static {
      for (AddonBranch var3 : AddonBranch.values()) {
         BRANCHES.put(var3, new AddonClientState.ClientBranch());
      }
   }

   public static final class ClientBranch {
      public boolean discovered = false;
      public int level = 0;
      public int xp = 0;
      public int shownTier = 1;
      public final Set<String> unlocked = new HashSet<>();

      public int availablePoints() {
         return !this.discovered ? 0 : Math.max(0, this.level - this.unlocked.size());
      }

      public int xpNeeded(AddonBranch var1) {
         return !this.discovered ? 0 : AddonSkillsData.xpNeededForLevel(this.level);
      }

      public float xpFraction(AddonBranch var1) {
         if (!this.discovered) {
            return 0.0F;
         }

         int var2 = this.xpNeeded(var1);
         return var2 <= 0 ? 1.0F : class_3532.method_15363((float)this.xp / var2, 0.0F, 1.0F);
      }

      public int tier(AddonBranch var1) {
         int var2 = 1;

         for (AddonSkill var4 : AddonSkill.forBranch(var1)) {
            if (this.unlocked.contains(var4.id) && var4.tier > var2) {
               var2 = var4.tier;
            }
         }

         return var2;
      }
   }
}
