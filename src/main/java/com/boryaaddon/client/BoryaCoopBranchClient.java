package com.boryaaddon.client;

import com.boryaaddon.ai.BoryaCoopSocialHelper;
import com.boryaaddon.client.gui.AddonBranchScreen;
import com.boryaaddon.skills.AddonBranch;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.skills.BranchScreen;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.MineScreen;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillsScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BoryaCoopBranchClient {
   private static final Logger LOGGER = LoggerFactory.getLogger("boryaaddon");
   private static Boolean lastMultiplayerMode = null;
   private static int tickCounter = 0;
   private static WeakReference<SkillsScreen> trackedBranchParent = null;
   private static Method mReleaseParent = null;
   private static boolean releaseParentInit = false;

   private BoryaCoopBranchClient() {
   }

   public static void trackBranchParent(SkillsScreen var0) {
      trackedBranchParent = var0 == null ? null : new WeakReference<>(var0);
   }

   private static void checkReleaseOrphanedBranchParent(Minecraft var0) {
      WeakReference var1 = trackedBranchParent;
      if (var1 != null) {
         if (var0 == null || !(var0.screen instanceof BranchScreen) && !(var0.screen instanceof SkillsScreen)) {
            trackedBranchParent = null;
            SkillsScreen var2 = (SkillsScreen)var1.get();
            if (var2 != null) {
               try {
                  if (!releaseParentInit) {
                     releaseParentInit = true;
                     mReleaseParent = SkillsScreen.class.getDeclaredMethod("отпустить");
                     mReleaseParent.setAccessible(true);
                  }

                  if (mReleaseParent != null) {
                     mReleaseParent.invoke(var2);
                  }
               } catch (Throwable var4) {
               }
            }
         } else {
            if (var0.screen instanceof SkillsScreen) {
               trackedBranchParent = null;
            }
         }
      }
   }

   public static void reset() {
      checkReleaseOrphanedBranchParent(null);
      lastMultiplayerMode = null;
      tickCounter = 0;
   }

   public static boolean shouldShowFriendsBranch(Minecraft var0) {
      if (var0 == null || var0.level == null) {
         return false;
      } else if (!var0.isLocalServer()) {
         return true;
      } else if (var0.getSingleplayerServer() != null && var0.getSingleplayerServer().isPublished()) {
         return true;
      } else {
         return var0.getConnection() != null && var0.getConnection().getOnlinePlayers().size() >= 2 ? true : AddonClientState.get(AddonBranch.COOP).discovered;
      }
   }

   private static boolean hasCoopBranch(List<SkillBranches.Ветка> var0) {
      if (var0 == null) {
         return false;
      }

      for (SkillBranches.Ветка var2 : var0) {
         if (var2 != null && "coop".equals(var2.id())) {
            return true;
         }
      }

      return false;
   }

   public static void tick(Minecraft var0) {
      checkReleaseOrphanedBranchParent(var0);
      if (var0 != null && var0.level != null) {
         if (lastMultiplayerMode == null || ++tickCounter % 20 == 0) {
            if (!(var0.screen instanceof SkillsScreen)
               && !(var0.screen instanceof MineScreen)
               && !(var0.screen instanceof FightScreen)
               && !(var0.screen instanceof BranchScreen)
               && !(var0.screen instanceof AddonBranchScreen)) {
               boolean var1 = shouldShowFriendsBranch(var0);
               boolean var2 = hasCoopBranch(SkillBranches.ВСЕ);
               if (var2 != var1 || lastMultiplayerMode == null || lastMultiplayerMode != var1) {
                  if (applyBranchLayout(var1)) {
                     lastMultiplayerMode = var1;
                  }
               }
            }
         }
      }
   }

   public static void syncBeforeSkillsOpen(Minecraft var0) {
      if (var0 != null && var0.level != null) {
         IntegratedServer var1 = var0.getSingleplayerServer();
         if (var1 != null && var1.isPublished()) {
            var1.execute(() -> BoryaCoopSocialHelper.checkDiscoverCoopBranch(var1));
         }

         boolean var2 = shouldShowFriendsBranch(var0);
         if ((hasCoopBranch(SkillBranches.ВСЕ) != var2 || lastMultiplayerMode == null || lastMultiplayerMode != var2) && applyBranchLayout(var2)) {
            lastMultiplayerMode = var2;
         }
      }
   }

   private static boolean applyBranchLayout(boolean var0) {
      try {
         List var1 = SkillBranches.ВСЕ;
         if (var1 != null && !var1.isEmpty()) {
            ArrayList var2 = new ArrayList(var0 ? 10 : 9);
            SkillBranches.Ветка var3 = null;

            for (SkillBranches.Ветка var5 : var1) {
               if ("coop".equals(var5.id())) {
                  var3 = var5;
               } else {
                  int var6 = var0 ? angleFor10(var5.id(), var5.угол()) : angleFor9(var5.id(), var5.угол());
                  var2.add(new SkillBranches.Ветка(var5.id(), var5.название(), var5.цвет(), var6, var5.уровень(), var5.опыт(), var5.очки(), var5.ступени()));
               }
            }

            if (var0) {
               SkillBranches.Ветка var8 = var3 != null
                  ? new SkillBranches.Ветка(var3.id(), var3.название(), var3.цвет(), 180, var3.уровень(), var3.опыт(), var3.очки(), var3.ступени())
                  : createCoopBranch();
               var2.add(var8);
            }

            var1.clear();
            var1.addAll(var2);
            LOGGER.info("boryaaddon: Friends (coop) branch layout updated: includeCoop={}, totalBranches={}", var0, var1.size());
            return true;
         } else {
            return false;
         }
      } catch (Throwable var7) {
         LOGGER.error("boryaaddon: failed to update Friends (coop) branch layout (includeCoop={})", var0, var7);
         return false;
      }
   }

   private static int angleFor9(String var0, int var1) {
      return switch (var0) {
         case "borya" -> 0;
         case "herd" -> 40;
         case "fight" -> 80;
         case "nether" -> 120;
         case "end" -> 160;
         case "fish" -> -160;
         case "friend" -> -120;
         case "garden" -> -80;
         case "mine" -> -40;
         default -> var1;
      };
   }

   private static int angleFor10(String var0, int var1) {
      return switch (var0) {
         case "borya" -> 0;
         case "herd" -> 36;
         case "fight" -> 72;
         case "nether" -> 108;
         case "end" -> 144;
         case "coop" -> 180;
         case "fish" -> -144;
         case "friend" -> -108;
         case "garden" -> -72;
         case "mine" -> -36;
         default -> var1;
      };
   }

   private static SkillBranches.Ветка createCoopBranch() {
      List var0 = List.of(
         makeTier(
            "writable_book",
            List.of(new SkillBranches.Доля("paper", 40.0), new SkillBranches.Доля("sweet_berries", 35.0), new SkillBranches.Доля("cookie", 25.0))
         ),
         makeTier(
            "sweet_berries",
            List.of(new SkillBranches.Доля("sweet_berries", 35.0), new SkillBranches.Доля("cooked_salmon", 35.0), new SkillBranches.Доля("cake", 30.0))
         ),
         makeTier(
            "campfire", List.of(new SkillBranches.Доля("campfire", 40.0), new SkillBranches.Доля("cooked_beef", 30.0), new SkillBranches.Доля("emerald", 30.0))
         ),
         makeTier(
            "diamond_sword",
            List.of(new SkillBranches.Доля("diamond_sword", 40.0), new SkillBranches.Доля("iron_sword", 35.0), new SkillBranches.Доля("golden_apple", 25.0))
         ),
         makeTier(
            "totem_of_undying",
            List.of(
               new SkillBranches.Доля("totem_of_undying", 45.0),
               new SkillBranches.Доля("golden_apple", 30.0),
               new SkillBranches.Доля("experience_bottle", 25.0)
            )
         )
      );
      return new SkillBranches.Ветка("coop", "Друзья", 5167334, 180, 1, 0.0F, 0, var0);
   }

   private static SkillBranches.Ступень makeTier(String var0, List<SkillBranches.Доля> var1) {
      return new SkillBranches.Ступень(var0, false, var0, false, false, -0.5F, -2.0F, var1, null, false);
   }
}
