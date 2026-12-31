package com.boryaaddon.command;

import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.mixin.WorldSkillsAccessor;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.skills.WorldSkills;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class AddonCommands {
   private static final List<String> ALL_BORYA_NODES = List.of(
      "и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", "ловк5", "вын1", "вын3", "вын5", "меш2", "меш3", "меш5"
   );
   private static final List<String> ALL_FIGHT_NODES = List.of(
      "м1", "м2", "м3", "м4", "м5", "б1", "б2", "б3", "б4", "лук", "скелеты", "крипер", "размах", "щит", "прыжок"
   );
   private static final List<String> ALL_MINE_NODES = List.of("к1", "к2", "к3", "к4", "к5", "сам", "удача1", "удача2", "удача3", "находки", "факел");
   private static final List<Integer> ALL_WALLS = List.of(1, 2, 3, 4);

   private AddonCommands() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      var0.register(buildRoot("boryaaddon"));
      var0.register(buildRoot("борядоп"));

      for (String var4 : new String[]{"боря", "гдеборя", "borya"}) {
         var0.register((LiteralArgumentBuilder)Commands.literal(var4).executes(var0x -> {
            ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
            return FriendshipPerks.pingAndHighlightBorya(var1, 100.0) ? 1 : 0;
         }));
      }

      SecretUnlockCommand.register(var0);
   }

   public static void unlockEverything(MinecraftServer var0) {
      for (String var2 : ALL_BORYA_NODES) {
         OpenSkills.открыть("borya", var2);
      }

      WorldSkills var9 = WorldSkills.get();
      if (var9 != null) {
         if (var9 instanceof WorldSkillsAccessor var3) {
            long var4 = 720000L;
            if (var3.boryaaddon$getProzhito() < var4) {
               var3.boryaaddon$setProzhito(var4);
            }
         }

         BoryaProgress.новоеОчко();
      }

      SkillTiers.показать("borya", 5);
      FightProgress.замокСломан(true);
      int var11 = Math.max(15, FightProgress.ПОСЛЕДНИЙ);

      for (int var12 = 0; FightProgress.уровень() < var11 && var12 < 64; var12++) {
         FightProgress.плюсУровень();
      }

      for (String var15 : ALL_FIGHT_NODES) {
         if (!FightProgress.взят(var15) && FightProgress.очки() <= 0) {
            FightProgress.плюсУровень();
         }

         FightProgress.взять(var15);
         OpenSkills.открыть("fight", var15);
      }

      FightProgress.показать(ALL_WALLS, ALL_FIGHT_NODES);
      FightProgress.показатьСтупень(5);
      int var14 = Math.max(11, MineProgress.ПОСЛЕДНИЙ + 1);

      for (int var16 = 0; MineProgress.уровень() < var14 && var16 < 64; var16++) {
         MineProgress.плюсУровень();
      }

      for (String var5 : ALL_MINE_NODES) {
         if (!MineProgress.взят(var5) && MineProgress.очки() <= 0) {
            MineProgress.плюсУровень();
         }

         MineProgress.взять(var5);
         OpenSkills.открыть("mine", var5);
      }

      MineProgress.показатьКирку();
      MineProgress.первоеКопаниеБыло();
      MineProgress.показать(ALL_WALLS, ALL_MINE_NODES);
      MineProgress.показатьСтупень(5);
      AddonSkillsData var18 = AddonSkillsData.get(var0);
      if (var18 != null) {
         var18.unlockAll(var0);

         for (AddonBranch var8 : AddonBranch.values()) {
            var18.markTierSeen(var0, var8, 5);
         }
      }
   }

   private static LiteralArgumentBuilder<CommandSourceStack> buildRoot(String var0) {
      return (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                           var0
                        )
                        .then(Commands.literal("find").executes(var0x -> {
                           ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                           return FriendshipPerks.pingAndHighlightBorya(var1, 100.0) ? 1 : 0;
                        })))
                     .then(
                        Commands.literal("status")
                           .executes(
                              var0x -> {
                                 MinecraftServer var1 = ((CommandSourceStack)var0x.getSource()).getServer();
                                 AddonSkillsData var2 = AddonSkillsData.get(var1);
                                 if (var2 == null) {
                                    return 0;
                                 }

                                 ((CommandSourceStack)var0x.getSource()).sendSuccess(() -> Component.literal("§6=== Боря: 6 Веток (Дополнение) ==="), false);

                                 for (AddonBranch var6 : AddonBranch.values()) {
                                    AddonSkillsData.BranchState var7 = var2.state(var6);
                                    if (!var7.discovered) {
                                       String var8 = var6 == AddonBranch.GARDEN && OpenSkills.инструменты() < 1
                                          ? ", нужны деревянные инструменты в «Боре»"
                                          : "";
                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(
                                             () -> Component.literal(
                                                "§e" + var6.ruTitle + "§7: §8[закрыта — наблюдений " + var7.observations + "/14" + var8 + "]"
                                             ),
                                             false
                                          );
                                    } else {
                                       int var12 = var7.xpNeededForNext(var6);
                                       int var9 = AddonSkillsData.maxLevelFor(var6);
                                       String var10 = var12 > 0 ? var7.xp + "/" + var12 : "МАКС";
                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(
                                             () -> Component.literal(
                                                "§e"
                                                   + var6.ruTitle
                                                   + "§7: ур. §f"
                                                   + var7.level
                                                   + "§7 | опыт §b"
                                                   + var10
                                                   + "§7 | очков: §a"
                                                   + var7.availablePoints()
                                                   + "§7 | открыто: §f"
                                                   + var7.unlocked.size()
                                                   + "/"
                                                   + var9
                                             ),
                                             false
                                          );
                                    }
                                 }

                                 String var11 = var2.plantedCount >= 60
                                    ? "Мастер (сажает на бегу!)"
                                    : (var2.plantedCount >= 25 ? "Опытный" : (var2.plantedCount >= 8 ? "Ученик" : "Новичок (экспериментирует)"));
                                 ((CommandSourceStack)var0x.getSource())
                                    .sendSuccess(
                                       () -> Component.literal(
                                          "§aОпыт посадки Бори§7: §f"
                                             + var2.plantedCount
                                             + "§7 ("
                                             + var11
                                             + ", изучено семян: "
                                             + var2.learnedSeeds.size()
                                             + ", неудачных проб: "
                                             + var2.failedPlantItems.size()
                                             + ") | §7Взрывов криперов рядом: §f"
                                             + var2.creeperPenalties
                                       ),
                                       false
                                    );
                                 return 1;
                              }
                           )
                     ))
                  .then(
                     ((LiteralArgumentBuilder)Commands.literal("open").requires(var0x -> var0x.hasPermission(2)))
                        .then(Commands.argument("branch", StringArgumentType.word()).suggests((var0x, var1) -> {
                           var1.suggest("herd");
                           var1.suggest("garden");
                           var1.suggest("friend");
                           var1.suggest("fish");
                           var1.suggest("nether");
                           var1.suggest("end");
                           return var1.buildFuture();
                        }).executes(var0x -> {
                           AddonBranch var1 = AddonBranch.byId(StringArgumentType.getString(var0x, "branch"));
                           if (var1 == null) {
                              ((CommandSourceStack)var0x.getSource())
                                 .sendFailure(Component.literal("Неизвестная ветка (нужно: herd, garden, friend, fish, nether, end)"));
                              return 0;
                           }

                           AddonSkillsData var2 = AddonSkillsData.get(((CommandSourceStack)var0x.getSource()).getServer());
                           if (var2 != null) {
                              var2.discoverBranch(((CommandSourceStack)var0x.getSource()).getServer(), var1);
                           }

                           return 1;
                        }))
                  ))
               .then(
                  ((LiteralArgumentBuilder)Commands.literal("xp").requires(var0x -> var0x.hasPermission(2)))
                     .then(
                        Commands.argument("branch", StringArgumentType.word())
                           .suggests((var0x, var1) -> {
                              var1.suggest("herd");
                              var1.suggest("garden");
                              var1.suggest("friend");
                              var1.suggest("fish");
                              var1.suggest("nether");
                              var1.suggest("end");
                              return var1.buildFuture();
                           })
                           .then(
                              Commands.argument("amount", IntegerArgumentType.integer(1, 5000))
                                 .executes(
                                    var0x -> {
                                       AddonBranch var1 = AddonBranch.byId(StringArgumentType.getString(var0x, "branch"));
                                       int var2 = IntegerArgumentType.getInteger(var0x, "amount");
                                       if (var1 == null) {
                                          ((CommandSourceStack)var0x.getSource())
                                             .sendFailure(Component.literal("Неизвестная ветка (нужно: herd, garden, friend, fish, nether, end)"));
                                          return 0;
                                       }

                                       AddonSkillsData var3 = AddonSkillsData.get(((CommandSourceStack)var0x.getSource()).getServer());
                                       if (var3 != null) {
                                          var3.addXp(((CommandSourceStack)var0x.getSource()).getServer(), var1, var2);
                                          ((CommandSourceStack)var0x.getSource())
                                             .sendSuccess(
                                                () -> Component.literal("§aДобавлено +" + var2 + " опыта в ветку «" + var1.ruTitle + "»."), true
                                             );
                                       }

                                       return 1;
                                    }
                                 )
                           )
                     )
               ))
            .then(
               ((LiteralArgumentBuilder)Commands.literal("unlockall").requires(var0x -> var0x.hasPermission(2)))
                  .executes(
                     var0x -> {
                        MinecraftServer var1 = ((CommandSourceStack)var0x.getSource()).getServer();
                        unlockEverything(var1);
                        ((CommandSourceStack)var0x.getSource())
                           .sendSuccess(
                              () -> Component.literal(
                                 "§aОткрыты ВСЕ ветки и навыки Бори (Боря, Бой, Шахта, Животноводство, Садовничество, Дружба, Рыбалка, Ад, Энд)! Открой K."
                              ),
                              true
                           );
                        return 1;
                     }
                  )
            ))
         .then(
            ((LiteralArgumentBuilder)Commands.literal("reset").requires(var0x -> var0x.hasPermission(2)))
               .executes(
                  var0x -> {
                     MinecraftServer var1 = ((CommandSourceStack)var0x.getSource()).getServer();
                     resetEverything(var1);
                     ((CommandSourceStack)var0x.getSource())
                        .sendSuccess(
                           () -> Component.literal("§eВся прокачка Бори (все 9 веток: Боря, Бой, Шахта и 6 веток дополнения) сброшена до начала!"), true
                        );
                     return 1;
                  }
               )
         );
   }

   public static void resetEverything(MinecraftServer var0) {
      AddonSkillsData var1 = AddonSkillsData.get(var0);
      if (var1 != null) {
         var1.resetAll(var0);
      }

      try {
         OpenSkills.закрытьВетку("borya");
         OpenSkills.закрытьВетку("fight");
         OpenSkills.закрытьВетку("mine");
      } catch (Throwable var13) {
      }

      try {
         WorldSkills var2 = WorldSkills.get();
         if (var2 != null) {
            String[] var3 = new String[]{"очкиБоя", "уровеньБоя", "опытБоя", "очкиБориВзято", "очкиБориПоказано", "очкиШахты", "уровеньШахты", "опытШахты"};

            for (String var7 : var3) {
               Field var8 = WorldSkills.class.getDeclaredField(var7);
               var8.setAccessible(true);
               var8.setInt(var2, 0);
            }

            String[] var15 = new String[]{"прожито", "часыБыли", "вместеВШахте"};

            for (String var25 : var15) {
               Field var9 = WorldSkills.class.getDeclaredField(var25);
               var9.setAccessible(true);
               var9.setLong(var2, 0L);
            }

            String[] var17 = new String[]{"замокБояСломан", "киркаШахтыПоказана", "первыйУголь", "первоеЖелезо", "первыйЛазурит", "первоеКопаниеЖдёт"};

            for (String var29 : var17) {
               Field var10 = WorldSkills.class.getDeclaredField(var29);
               var10.setAccessible(true);
               var10.setBoolean(var2, false);
            }

            String[] var20 = new String[]{"открытые", "стенкиПоказаны", "узлыПоказаны", "стенкиШахтыПоказаны", "узлыШахтыПоказаны", "рудыУчёбы", "первыеРуды"};

            for (String var32 : var20) {
               Field var11 = WorldSkills.class.getDeclaredField(var32);
               var11.setAccessible(true);
               var11.set(var2, new ArrayList());
            }

            String[] var24 = new String[]{"ступеньБояПоказана", "ступеньБориПоказана", "ступеньШахтыПоказана"};

            for (String var34 : var24) {
               Field var12 = WorldSkills.class.getDeclaredField(var34);
               var12.setAccessible(true);
               var12.set(var2, null);
            }

            var2.setDirty();
         }
      } catch (Throwable var14) {
      }
   }
}
