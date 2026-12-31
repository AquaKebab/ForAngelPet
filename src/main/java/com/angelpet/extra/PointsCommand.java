package com.angelpet.extra;

import com.boryaaddon.mixin.BoryaWorldSkillsInfiniteAccessor;
import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.network.WorldSkillsRelay;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.lang.reflect.Field;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class PointsCommand implements ModInitializer {
   private static final String[] BRANCHES = new String[]{"fight", "mine", "borya", "herd", "garden", "friend", "fish", "nether", "end", "coop"};

   public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(var0, var1, var2) -> register(var0));
   }

   private static void register(CommandDispatcher<CommandSourceStack> var0) {
      LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)Commands.literal("points").requires(var0x -> var0x.hasPermission(2));
      var1.then(mode("give", true));
      var1.then(mode("take", false));
      var0.register(var1);
   }

   private static ArgumentBuilder<CommandSourceStack, ?> mode(String var0, boolean var1) {
      RequiredArgumentBuilder var2 = Commands.argument("amount", IntegerArgumentType.integer(0, 1000));
      var2.executes(var1x -> run(var1x, var1, "all"));

      for (String var6 : BRANCHES) {
         var2.then(Commands.literal(var6).executes(var2x -> run(var2x, var1, var6)));
      }

      var2.then(Commands.literal("all").executes(var1x -> run(var1x, var1, "all")));
      return Commands.literal(var0).then(var2);
   }

   private static int run(CommandContext<CommandSourceStack> var0, boolean var1, String var2) {
      CommandSourceStack var3 = (CommandSourceStack)var0.getSource();
      MinecraftServer var4 = var3.getServer();
      int var5 = IntegerArgumentType.getInteger(var0, "amount");
      int var6 = 0;
      StringBuilder var7 = new StringBuilder();
      boolean var8 = var2.equals("all");

      for (String var12 : BRANCHES) {
         if (var8 || var12.equals(var2)) {
            int var13;
            try {
               var13 = apply(var4, var12, var1, var5);
            } catch (Throwable var15) {
               var13 = 0;
            }

            var6 += var13;
            var7.append("§7").append(var12).append("§f:").append(var13).append(' ');
         }
      }

      syncFightMine(var4);
      String var16 = (var1 ? "§a+" : "§c-") + var6 + " §fочков §7(" + (var8 ? "все ветки" : var2) + ")§f  " + var7;
      var3.sendSuccess(() -> Component.literal(var16), true);
      return var6;
   }

   private static int apply(MinecraftServer var0, String var1, boolean var2, int var3) throws Exception {
      switch (var1) {
         case "fight":
            BoryaWorldSkillsInfiniteAccessor var15 = (BoryaWorldSkillsInfiniteAccessor)WorldSkills.get();
            int var18 = Math.max(0, var15.boryaaddon$getFightPoints());
            int var21 = var2 ? var18 + var3 : Math.max(0, var18 - var3);
            var15.boryaaddon$setFightPoints(var21);
            var15.boryaaddon$markChanged();
            return Math.abs(var21 - var18);
         case "mine":
            BoryaWorldSkillsInfiniteAccessor var14 = (BoryaWorldSkillsInfiniteAccessor)WorldSkills.get();
            int var17 = Math.max(0, var14.boryaaddon$getMinePoints());
            int var20 = var2 ? var17 + var3 : Math.max(0, var17 - var3);
            var14.boryaaddon$setMinePoints(var20);
            var14.boryaaddon$markChanged();
            return Math.abs(var20 - var17);
         case "borya":
            WorldSkills var13 = WorldSkills.get();
            Field var16 = WorldSkills.class.getDeclaredField("очкиБориВзято");
            var16.setAccessible(true);
            int var19 = var16.getInt(var13);
            int var22 = BoryaProgress.очки();
            int var10 = var2 ? var3 : Math.min(var3, var22);
            var16.setInt(var13, var2 ? var19 - var10 : var19 + var10);
            ((BoryaWorldSkillsInfiniteAccessor)var13).boryaaddon$markChanged();
            return var10;
         default:
            AddonBranch var6 = AddonBranch.byId(var1);
            if (var6 == null) {
               return 0;
            } else {
               AddonSkillsData var7 = AddonSkillsData.get(var0);
               AddonSkillsData.BranchState var8 = var7.state(var6);
               int var9;
               synchronized (var7) {
                  if (var2) {
                     var8.discovered = true;
                     var8.level += var3;
                     var9 = var3;
                  } else {
                     var9 = Math.min(var3, var8.availablePoints());
                     var8.level -= var9;
                  }
               }

               var7.setDirty();
               AddonNetworking.syncToAll(var0, var7);
               return var9;
            }
      }
   }

   private static void syncFightMine(MinecraftServer var0) {
      try {
         for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
            try {
               WorldSkillsRelay.send(var2, var0);
            } catch (Throwable var4) {
            }
         }
      } catch (Throwable var5) {
      }
   }
}
