package com.boryaaddon.command;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class SecretUnlockCommand {
   public static final String COMMAND_NAME = "x7k_borya_unlock";
   private static final List<String> BORYA_NODES = List.of(
      "и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", "печка", "ловк5", "вын1", "вын3", "вын5", "меш2", "меш3", "меш5"
   );
   private static final List<String> FIGHT_NODES = List.of(
      "м1", "м2", "м3", "м4", "м5", "б1", "б2", "б3", "б4", "лук", "скелеты", "крипер", "размах", "щит", "прыжок"
   );
   private static final List<String> MINE_NODES = List.of("к1", "к2", "к3", "к4", "к5", "сам", "удача1", "удача2", "удача3", "находки");
   private static final List<Integer> ALL_WALLS = List.of(1, 2, 3, 4);

   private SecretUnlockCommand() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      var0.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("x7k_borya_unlock").requires(var0x -> var0x.hasPermission(2)))
            .executes(var0x -> execute((CommandSourceStack)var0x.getSource()))
      );
   }

   private static int execute(CommandSourceStack var0) {
      MinecraftServer var1 = var0.getServer();

      for (String var3 : BORYA_NODES) {
         OpenSkills.открыть("borya", var3);
      }

      SkillTiers.показать("borya", 5);
      FightProgress.замокСломан(true);
      int var8 = 0;

      while (FightProgress.уровень() < FightProgress.ПОСЛЕДНИЙ && var8++ < 64) {
         FightProgress.плюсУровень();
      }

      for (String var4 : FIGHT_NODES) {
         FightProgress.взять(var4);
         OpenSkills.открыть("fight", var4);
      }

      FightProgress.показать(ALL_WALLS, FIGHT_NODES);
      FightProgress.показатьСтупень(5);
      var8 = 0;

      while (MineProgress.уровень() < MineProgress.ПОСЛЕДНИЙ && var8++ < 64) {
         MineProgress.плюсУровень();
      }

      for (String var13 : MINE_NODES) {
         MineProgress.взять(var13);
         OpenSkills.открыть("mine", var13);
      }

      MineProgress.показатьКирку();
      MineProgress.первоеКопаниеБыло();
      MineProgress.показать(ALL_WALLS, MINE_NODES);
      MineProgress.показатьСтупень(5);
      AddonSkillsData var12 = AddonSkillsData.get(var1);
      var12.unlockAll(var1);

      for (AddonBranch var7 : AddonBranch.values()) {
         var12.markTierSeen(var1, var7, 5);
      }

      var0.sendSuccess(
         () -> Component.literal("§a[Боря] Открыты ВСЕ навыки и ветки прокачки (Боря, Бой, Шахта, Стадо, Огород, Дружба, Рыбалка, Ад, Энд)!"), true
      );
      return 1;
   }
}
