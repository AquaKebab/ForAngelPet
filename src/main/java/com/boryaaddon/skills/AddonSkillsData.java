package com.boryaaddon.skills;

import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.network.AddonNetworking;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class AddonSkillsData extends SavedData {
   private static final String DATA_NAME = "borya_addon_skills";
   public static final int MAX_LEVEL = 8;
   public static final int[] XP_PER_LEVEL = new int[]{75, 120, 180, 260, 360, 490, 650};
   public static final int REQUIRED_OBSERVATIONS = 14;
   public static final int[] TIER_REQUIRED_UNLOCKS = new int[]{0, 0, 1, 2, 4, 6};
   public static final int[] TIER_REQUIRED_UNLOCKS_HERD = new int[]{0, 0, 1, 3, 4, 6};
   public static final int[] TIER_REQUIRED_UNLOCKS_FISH = new int[]{0, 0, 1, 2, 5, 6};
   private static volatile AddonSkillsData active;
   private final Map<AddonBranch, AddonSkillsData.BranchState> branches = new EnumMap<>(AddonBranch.class);
   public int plantedCount = 0;
   public int creeperPenalties = 0;
   public final Set<String> learnedSeeds = new HashSet<>();
   public final Set<String> failedPlantItems = new HashSet<>();
   public boolean autoGardenEnabled = false;
   public boolean autoHerdEnabled = false;
   private static final Map<String, Double> XP_FRAC_CARRY = new ConcurrentHashMap<>();

   public static int maxLevelFor(AddonBranch var0) {
      if (var0 == null) {
         return 8;
      }

      int var1 = AddonSkill.forBranch(var0).size();
      return Math.max(1, var1);
   }

   public static int xpNeededForLevel(int var0) {
      int var1 = Math.max(1, var0);
      int var2 = var1 - 1;
      if (var2 < XP_PER_LEVEL.length) {
         return XP_PER_LEVEL[var2];
      }

      int var3 = var1 - XP_PER_LEVEL.length;
      return Math.min(50000, XP_PER_LEVEL[XP_PER_LEVEL.length - 1] + var3 * 85);
   }

   public static int requiredUnlocksForTier(AddonBranch var0, int var1) {
      int[] var2 = var0 == AddonBranch.HERD ? TIER_REQUIRED_UNLOCKS_HERD : (var0 == AddonBranch.FISH ? TIER_REQUIRED_UNLOCKS_FISH : TIER_REQUIRED_UNLOCKS);
      return var2[Mth.clamp(var1, 1, 5)];
   }

   public static int requiredUnlocksForTier(int var0) {
      return TIER_REQUIRED_UNLOCKS[Mth.clamp(var0, 1, 5)];
   }

   public static int unlockedBeforeTier(AddonBranch var0, Set<String> var1, int var2) {
      int var3 = 0;

      for (AddonSkill var5 : AddonSkill.forBranch(var0)) {
         if (var5.tier < var2 && var1.contains(var5.id)) {
            var3++;
         }
      }

      return var3;
   }

   public static int remainingForTier(AddonBranch var0, Set<String> var1, int var2) {
      return Math.max(0, requiredUnlocksForTier(var0, var2) - unlockedBeforeTier(var0, var1, var2));
   }

   public AddonSkillsData() {
      for (AddonBranch var4 : AddonBranch.values()) {
         this.branches.put(var4, new AddonSkillsData.BranchState());
      }
   }

   public static Factory<AddonSkillsData> factory() {
      return new Factory(AddonSkillsData::new, AddonSkillsData::load, (DataFixTypes)null);
   }

   public static void loadForServer(MinecraftServer var0) {
      ServerLevel var1 = var0.overworld();
      active = (AddonSkillsData)var1.getDataStorage().computeIfAbsent(factory(), "borya_addon_skills");
   }

   public static double getAllBranchXpBonusRate() {
      double var0 = 0.0;
      if (has(AddonSkill.FRIEND_GIFT)) {
         var0 += 0.35;
      }

      if (has(AddonSkill.FRIEND_SOULBOUND)) {
         var0 += 0.25;
      }

      return var0;
   }

   public static int applyAllBranchXpBonus(String var0, int var1) {
      if (var1 <= 0) {
         return var1;
      }

      double var2 = getAllBranchXpBonusRate();
      if (var2 <= 0.0) {
         return var1;
      }

      double var4 = XP_FRAC_CARRY.getOrDefault(var0, 0.0) + var1 * var2;
      int var6 = (int)Math.floor(var4);
      XP_FRAC_CARRY.put(var0, var4 - var6);
      return var1 + var6;
   }

   public static long applyAllBranchLongBonus(String var0, long var1) {
      if (var1 <= 0L) {
         return var1;
      }

      double var3 = getAllBranchXpBonusRate();
      if (var3 <= 0.0) {
         return var1;
      }

      double var5 = XP_FRAC_CARRY.getOrDefault(var0, 0.0) + var1 * var3;
      long var7 = (long)Math.floor(var5);
      XP_FRAC_CARRY.put(var0, var5 - var7);
      return var1 + var7;
   }

   public static void clearOnServerStop() {
      active = null;
      XP_FRAC_CARRY.clear();
   }

   public static AddonSkillsData get(MinecraftServer var0) {
      if (active == null && var0 != null) {
         loadForServer(var0);
      }

      return active;
   }

   public static AddonSkillsData getActive() {
      return active;
   }

   public AddonSkillsData.BranchState state(AddonBranch var1) {
      return this.branches.computeIfAbsent(var1, var0 -> new AddonSkillsData.BranchState());
   }

   public static boolean has(AddonSkill var0) {
      AddonSkillsData var1 = active;
      return var1 != null && var0 != null ? var1.state(var0.branch).unlocked.contains(var0.id) : false;
   }

   public boolean canUnlock(AddonSkill var1) {
      if (var1 == null) {
         return false;
      }

      AddonSkillsData.BranchState var2 = this.state(var1.branch);
      if (!var2.discovered) {
         return false;
      }

      if (var2.unlocked.contains(var1.id)) {
         return false;
      }

      if (remainingForTier(var1.branch, var2.unlocked, var1.tier) > 0) {
         return false;
      }

      if (var2.availablePoints() <= 0) {
         return false;
      }

      for (String var6 : var1.parents) {
         if (!var2.unlocked.contains(var6)) {
            return false;
         }
      }

      return true;
   }

   public static boolean isAutoGardenEnabled() {
      AddonSkillsData var0 = active;
      return var0 != null && var0.autoGardenEnabled;
   }

   public static boolean isAutoHerdEnabled() {
      AddonSkillsData var0 = active;
      return var0 != null && var0.autoHerdEnabled;
   }

   public synchronized boolean toggleAutoGarden() {
      this.autoGardenEnabled = !this.autoGardenEnabled;
      this.setDirty();
      return this.autoGardenEnabled;
   }

   public synchronized boolean toggleAutoHerd() {
      this.autoHerdEnabled = !this.autoHerdEnabled;
      this.setDirty();
      return this.autoHerdEnabled;
   }

   public static boolean isDiscovered(AddonBranch var0) {
      AddonSkillsData var1 = active;
      return var1 != null && var0 != null && var1.state(var0).discovered;
   }

   public synchronized int recordObservation(AddonBranch var1, int var2, boolean var3) {
      if (var1 == null) {
         return -1;
      }

      AddonSkillsData.BranchState var4 = this.state(var1);
      if (var4.discovered) {
         return -1;
      }

      var4.observations = Math.min(14, var4.observations + Math.max(1, var2));
      if (var3) {
         var4.sawSpecialEvent = true;
      }

      this.setDirty();
      return var4.observations;
   }

   public synchronized boolean discoverBranch(MinecraftServer var1, AddonBranch var2) {
      if (var2 == null) {
         return false;
      }

      AddonSkillsData.BranchState var3 = this.state(var2);
      if (var3.discovered) {
         return false;
      }

      var3.discovered = true;
      var3.observations = 14;
      if (var3.level < 1) {
         var3.level = 1;
      }

      var3.xp = 0;
      this.setDirty();
      if (var1 != null) {
         for (ServerPlayer var5 : var1.getPlayerList().getPlayers()) {
            var5.displayClientMessage(Component.literal("§6[Боря] §aОткрыта ветка " + var2.ruTitle + "! §7Нажми K, чтобы выбрать первый навык."), false);
            var5.level().playSound((Player)null, var5.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.75F, 1.15F);
         }

         AddonNetworking.syncToAll(var1, this);
      }

      return true;
   }

   public synchronized boolean unlock(MinecraftServer var1, ServerPlayer var2, AddonSkill var3) {
      if (!this.canUnlock(var3)) {
         return false;
      }

      AddonSkillsData.BranchState var4 = this.state(var3.branch);
      var4.unlocked.add(var3.id);
      if (var3.tier > var4.shownTier) {
         var4.shownTier = var3.tier;
      }

      this.setDirty();
      if (var2 != null) {
         var2.displayClientMessage(Component.literal("§6[Боря] §eОткрыт навык " + var3.title + " §7(" + var3.branch.ruTitle + ")"), true);
      }

      if (var1 != null) {
         AddonNetworking.syncToAll(var1, this);
      }

      return true;
   }

   public synchronized void addXp(MinecraftServer var1, AddonBranch var2, int var3) {
      var3 = CoreBugFixHooks.scaleAndThrottleAddonXp(var1, var2, var3);
      if (var3 > 0 && var2 != null) {
         AddonSkillsData.BranchState var4 = this.state(var2);
         if (var4.discovered) {
            if (var4.level < 1) {
               var4.level = 1;
            }

            int var5 = applyAllBranchXpBonus("addon_" + var2.id, var3);
            var4.xp += var5;
            boolean var6 = false;

            for (int var7 = 0; var7++ < 500; var6 = true) {
               int var8 = var4.xpNeededForNext(var2);
               if (var8 <= 0 || var4.xp < var8) {
                  break;
               }

               var4.xp -= var8;
               var4.level++;
            }

            this.setDirty();
            if (var1 != null) {
               if (var6) {
                  boolean var13 = var4.unlocked.size() < AddonSkill.forBranch(var2).size();
                  String var9 = var13 ? " §7Нажми K, чтобы открыть навыки." : " §eБесконечная прокачка!";

                  for (ServerPlayer var11 : var1.getPlayerList().getPlayers()) {
                     var11.displayClientMessage(Component.literal("§6[Боря] §aНовый уровень в ветке " + var2.ruTitle + " (ур. " + var4.level + ")!" + var9), false);
                     var11.level().playSound((Player)null, var11.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.25F);
                  }
               }

               AddonNetworking.syncToAll(var1, this);
            }
         }
      }
   }

   public synchronized void markTierSeen(MinecraftServer var1, AddonBranch var2, int var3) {
      if (var2 != null) {
         AddonSkillsData.BranchState var4 = this.state(var2);
         int var5 = Mth.clamp(var3, 1, 5);
         if (var5 > var4.shownTier) {
            var4.shownTier = var5;
            this.setDirty();
            if (var1 != null) {
               AddonNetworking.syncToAll(var1, this);
            }
         }
      }
   }

   public synchronized void unlockAll(MinecraftServer var1) {
      for (AddonBranch var5 : AddonBranch.values()) {
         AddonSkillsData.BranchState var6 = this.state(var5);
         var6.discovered = true;
         var6.level = Math.max(var6.level, maxLevelFor(var5));
         var6.xp = 0;

         for (AddonSkill var8 : AddonSkill.forBranch(var5)) {
            var6.unlocked.add(var8.id);
         }
      }

      this.setDirty();
      if (var1 != null) {
         AddonNetworking.syncToAll(var1, this);
      }
   }

   public synchronized int recordPlanted(String var1) {
      this.plantedCount++;
      if (var1 != null && !var1.isEmpty()) {
         this.learnedSeeds.add(var1);
      }

      this.setDirty();
      return this.plantedCount;
   }

   public synchronized void recordFailedPlantItem(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         this.failedPlantItems.add(var1);
         this.setDirty();
      }
   }

   public synchronized int recordCreeperPenalty() {
      this.creeperPenalties++;
      this.setDirty();
      return this.creeperPenalties;
   }

   public synchronized void resetAll(MinecraftServer var1) {
      for (AddonBranch var5 : AddonBranch.values()) {
         AddonSkillsData.BranchState var6 = this.state(var5);
         var6.discovered = false;
         var6.observations = 0;
         var6.sawSpecialEvent = false;
         var6.level = 0;
         var6.xp = 0;
         var6.shownTier = 1;
         var6.unlocked.clear();
      }

      this.plantedCount = 0;
      this.learnedSeeds.clear();
      this.failedPlantItems.clear();
      this.autoGardenEnabled = false;
      this.autoHerdEnabled = false;
      this.setDirty();
      if (var1 != null) {
         AddonNetworking.syncToAll(var1, this);
      }
   }

   public CompoundTag save(CompoundTag var1, Provider var2) {
      for (AddonBranch var6 : AddonBranch.values()) {
         AddonSkillsData.BranchState var7 = this.state(var6);
         CompoundTag var8 = new CompoundTag();
         var8.putBoolean("discovered", var7.discovered);
         var8.putInt("observations", var7.observations);
         var8.putBoolean("sawSpecial", var7.sawSpecialEvent);
         var8.putInt("level", var7.level);
         var8.putInt("xp", var7.xp);
         var8.putInt("shownTier", var7.shownTier);
         ListTag var9 = new ListTag();

         for (String var11 : var7.unlocked) {
            var9.add(StringTag.valueOf(var11));
         }

         var8.put("unlocked", var9);
         var1.put(var6.id, var8);
      }

      var1.putInt("plantedCount", this.plantedCount);
      var1.putInt("creeperPenalties", this.creeperPenalties);
      var1.putBoolean("autoGardenEnabled", this.autoGardenEnabled);
      var1.putBoolean("autoHerdEnabled", this.autoHerdEnabled);
      ListTag var12 = new ListTag();

      for (String var15 : this.learnedSeeds) {
         var12.add(StringTag.valueOf(var15));
      }

      var1.put("learnedSeeds", var12);
      ListTag var14 = new ListTag();

      for (String var17 : this.failedPlantItems) {
         var14.add(StringTag.valueOf(var17));
      }

      var1.put("failedPlantItems", var14);
      return var1;
   }

   private static AddonSkillsData load(CompoundTag var0, Provider var1) {
      AddonSkillsData var2 = new AddonSkillsData();

      for (AddonBranch var6 : AddonBranch.values()) {
         if (var0.contains(var6.id)) {
            CompoundTag var7 = var0.getCompoundOrEmpty(var6.id);
            AddonSkillsData.BranchState var8 = var2.state(var6);
            var8.unlocked.clear();
            ListTag var9 = var7.getListOrEmpty("unlocked");

            for (int var10 = 0; var10 < var9.size(); var10++) {
               String var11 = var9.getStringOr(var10, "");
               if (AddonSkill.byId(var11) != null) {
                  var8.unlocked.add(var11);
               }
            }

            boolean var16 = var7.contains("discovered");
            if (var16) {
               var8.discovered = var7.getBooleanOr("discovered", false);
            } else {
               var8.discovered = !var8.unlocked.isEmpty() || var7.getIntOr("xp", 0) > 0 || var7.getIntOr("level", 0) > 1;
            }

            var8.observations = Mth.clamp(var7.getIntOr("observations", 0), 0, 14);
            var8.sawSpecialEvent = var7.getBooleanOr("sawSpecial", false);
            var8.level = var8.discovered ? Math.max(1, var7.getIntOr("level", 0)) : 0;
            var8.xp = var8.discovered ? Math.max(0, var7.getIntOr("xp", 0)) : 0;
            var8.shownTier = Mth.clamp(Math.max(var7.getIntOr("shownTier", 0), var8.computedTier(var6)), 1, 5);
         }
      }

      var2.plantedCount = Math.max(0, var0.getIntOr("plantedCount", 0));
      var2.creeperPenalties = Math.max(0, var0.getIntOr("creeperPenalties", 0));
      var2.autoGardenEnabled = var0.getBooleanOr("autoGardenEnabled", false);
      var2.autoHerdEnabled = var0.getBooleanOr("autoHerdEnabled", false);
      ListTag var12 = var0.getListOrEmpty("learnedSeeds");

      for (int var13 = 0; var13 < var12.size(); var13++) {
         var2.learnedSeeds.add(var12.getStringOr(var13, ""));
      }

      ListTag var14 = var0.getListOrEmpty("failedPlantItems");

      for (int var15 = 0; var15 < var14.size(); var15++) {
         var2.failedPlantItems.add(var14.getStringOr(var15, ""));
      }

      return var2;
   }

   public static final class BranchState {
      public boolean discovered = false;
      public int observations = 0;
      public boolean sawSpecialEvent = false;
      public int level = 0;
      public int xp = 0;
      public int shownTier = 1;
      public final Set<String> unlocked = new HashSet<>();

      public int availablePoints() {
         return !this.discovered ? 0 : Math.max(0, this.level - this.unlocked.size());
      }

      public int xpNeededForNext(AddonBranch var1) {
         return !this.discovered ? 0 : AddonSkillsData.xpNeededForLevel(this.level);
      }

      public float xpFraction(AddonBranch var1) {
         if (!this.discovered) {
            return 0.0F;
         }

         int var2 = this.xpNeededForNext(var1);
         return var2 <= 0 ? 1.0F : Mth.clamp((float)this.xp / var2, 0.0F, 1.0F);
      }

      public int computedTier(AddonBranch var1) {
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
