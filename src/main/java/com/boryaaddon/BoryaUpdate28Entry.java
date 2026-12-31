package com.boryaaddon;

import com.boryaaddon.ai.BoryaBugfixes281Helper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaNetherUpgradeHelper;
import com.boryaaddon.compat.BoryaModCompatHelper;
import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.network.BoryaUpdate28Network;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class BoryaUpdate28Entry implements ModInitializer {
   public void onInitialize() {
      BoryaUpdate28Network.registerCommon();
      BoryaUpdate28Network.registerServerReceivers();
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(var0, var1) -> BoryaNetherUpgradeHelper.onEntityDeath(var0, var1));
      ServerTickEvents.END_SERVER_TICK.register(BoryaModCompatHelper::tickServer);
      ServerTickEvents.END_SERVER_TICK.register(BoryaBugfixes281Helper::tickServer);
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> BoryaUpdate28Network.sendWardrobeExtraTo(var0.getPlayer()));
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> BoryaPetNetwork.onPlayerDisconnect(var0.getPlayer()));
      PlayerBlockBreakEvents.AFTER.register((After)(var0, var1, var2, var3, var4) -> BoryaBugfixes281Helper.onPlayerBrokeBlock(var0, var1, var2, var3));
      UseEntityCallback.EVENT.register((UseEntityCallback)(var0, var1, var2, var3, var4) -> BoryaModCompatHelper.onPlayerUseEntity(var0, var1, var2, var3));
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(var0, var1, var2) -> {
               var0.register((LiteralArgumentBuilder)Commands.literal("boryacompat").executes(var0x -> {
                  List var1x = BoryaModCompatHelper.getCompatEntries();
                  ((CommandSourceStack)var0x.getSource()).sendSuccess(() -> Component.literal("§e✦ Совместимость Бори 2.8.1:"), false);

                  for (BoryaModCompatHelper.CompatEntry var3 : var1x) {
                     String var4 = (var3.loaded() ? "§a[+]§r " : "§8[-]§7 ") + var3.name() + " §8(" + var3.desc() + ")";
                     ((CommandSourceStack)var0x.getSource()).sendSuccess(() -> Component.literal(var4), false);
                  }

                  if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var5) {
                     BoryaUpdate28Network.sendControlTo(var5, "settings");
                  }

                  return 1;
               }));
               var0.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                    "borya4thwall"
                                 )
                                 .executes(var0x -> {
                                    ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                                    BoryaUpdate28Network.sendControlTo(var1x, "consent");
                                    return 1;
                                 }))
                              .then(Commands.literal("consent").executes(var0x -> {
                                 ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                                 BoryaUpdate28Network.sendControlTo(var1x, "consent");
                                 return 1;
                              })))
                           .then(Commands.literal("on").executes(var0x -> {
                              ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                              BoryaUpdate28Network.sendControlTo(var1x, "on");
                              return 1;
                           })))
                        .then(Commands.literal("off").executes(var0x -> {
                           ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                           BoryaUpdate28Network.sendControlTo(var1x, "off");
                           return 1;
                        })))
                     .then(Commands.literal("status").executes(var0x -> {
                        ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                        BoryaUpdate28Network.sendControlTo(var1x, "status");
                        return 1;
                     }))
               );
               var0.register(buildMpCommand("boryamp"));
               var0.register(buildMpCommand("борямп"));
               var0.register(
                  (LiteralArgumentBuilder)Commands.literal("боряубрать")
                     .executes(
                        var0x -> {
                           ServerPlayer var1x = ((CommandSourceStack)var0x.getSource()).getPlayerOrException();
                           int var2x = BoryaMultiplayerHelper.dismissPlayerBorya(
                              ((CommandSourceStack)var0x.getSource()).getServer(), var1x.getUUID(), var1x, true
                           );
                           ((CommandSourceStack)var0x.getSource())
                              .sendSuccess(
                                 () -> Component.literal(
                                    var2x > 0
                                       ? "§6✦ §eБоря §8» §aТвой Боря убран и отключён, все его вещи возвращены. Вернуть: §e/boryamp on"
                                       : "§6✦ §eБоря §8» §eАвтоспавн твоего Бори отключён (активного Бори не было). Вернуть: §e/boryamp on"
                                 ),
                                 false
                              );
                           return 1;
                        }
                     )
               );
            }
         );
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)var0 -> {
         BoryaNetherUpgradeHelper.clearAll();
         BoryaModCompatHelper.clearAll();
         BoryaUpdate28Network.clearAll();
         BoryaBugfixes281Helper.clearAll();
      });
   }

   private static boolean canManageServerMp(CommandSourceStack var0) {
      if (var0 == null) {
         return false;
      }

      MinecraftServer var1 = var0.getServer();
      return var1 != null && !var1.isDedicatedServer() ? true : var0.hasPermission(2);
   }

   private static LiteralArgumentBuilder<CommandSourceStack> buildMpCommand(String var0) {
      return (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                    var0
                                 )
                                 .executes(var0x -> sendMpStatus((CommandSourceStack)var0x.getSource())))
                              .then(Commands.literal("status").executes(var0x -> sendMpStatus((CommandSourceStack)var0x.getSource()))))
                           .then(
                              ((LiteralArgumentBuilder)Commands.literal("single").requires(BoryaUpdate28Entry::canManageServerMp))
                                 .executes(
                                    var0x -> {
                                       ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var2 ? var2 : null;
                                       int var4 = BoryaMultiplayerHelper.switchMultiplayerMode(((CommandSourceStack)var0x.getSource()).getServer(), var1, true);
                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(
                                             () -> Component.literal(
                                                "§6✦ §eМультиплеер Бори §8» §aВключён режим «1 общий Боря на всех»! §7Убрано лишних Борь: §f"
                                                   + var4
                                                   + "§7 (все вещи сохранены)."
                                             ),
                                             true
                                          );
                                       return 1;
                                    }
                                 )
                           ))
                        .then(
                           ((LiteralArgumentBuilder)Commands.literal("personal").requires(BoryaUpdate28Entry::canManageServerMp))
                              .executes(
                                 var0x -> {
                                    ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var2 ? var2 : null;
                                    BoryaMultiplayerHelper.switchMultiplayerMode(((CommandSourceStack)var0x.getSource()).getServer(), var1, false);
                                    ((CommandSourceStack)var0x.getSource())
                                       .sendSuccess(
                                          () -> Component.literal("§6✦ §eМультиплеер Бори §8» §bВключён режим «Личный Боря у каждого игрока»!"), true
                                       );
                                    return 1;
                                 }
                              )
                        ))
                     .then(
                        ((LiteralArgumentBuilder)Commands.literal("off").executes(var0x -> dismissSelf((CommandSourceStack)var0x.getSource())))
                           .then(
                              ((RequiredArgumentBuilder)Commands.argument("player", StringArgumentType.word()).requires(var0x -> var0x.hasPermission(2)))
                                 .executes(var0x -> dismissNamed((CommandSourceStack)var0x.getSource(), StringArgumentType.getString(var0x, "player")))
                           )
                     ))
                  .then(Commands.literal("dismiss").executes(var0x -> dismissSelf((CommandSourceStack)var0x.getSource()))))
               .then(Commands.literal("on").executes(var0x -> enableSelf((CommandSourceStack)var0x.getSource()))))
            .then(Commands.literal("enable").executes(var0x -> enableSelf((CommandSourceStack)var0x.getSource()))))
         .then(
            ((LiteralArgumentBuilder)Commands.literal("clean").requires(BoryaUpdate28Entry::canManageServerMp))
               .executes(
                  var0x -> {
                     ServerPlayer var1 = ((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var2 ? var2 : null;
                     int var4 = BoryaMultiplayerHelper.cleanExtraUnownedBoryas(((CommandSourceStack)var0x.getSource()).getServer(), var1);
                     ((CommandSourceStack)var0x.getSource())
                        .sendSuccess(
                           () -> Component.literal("§6✦ §eМультиплеер Бори §8» §aОчистка завершена, убрано лишних/отключённых Борь: §f" + var4), true
                        );
                     return 1;
                  }
               )
         );
   }

   private static int sendMpStatus(CommandSourceStack var0) {
      ServerPlayer var1 = var0.getEntity() instanceof ServerPlayer var2 ? var2 : null;

      for (String var5 : BoryaMultiplayerHelper.buildStatusLines(var0.getServer(), var1)) {
         var0.sendSuccess(() -> Component.literal(var5), false);
      }

      return 1;
   }

   private static int dismissSelf(CommandSourceStack var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         int var3 = BoryaMultiplayerHelper.dismissPlayerBorya(var0.getServer(), var1.getUUID(), var1, true);
         var0.sendSuccess(
            () -> Component.literal(
               var3 > 0
                  ? "§6✦ §eБоря §8» §aТвой Боря убран и отключён, вещи возвращены. Вернуть: §e/boryamp on"
                  : "§6✦ §eБоря §8» §eАвтоспавн твоего Бори отключён. Вернуть: §e/boryamp on"
            ),
            false
         );
         return 1;
      } else {
         return 0;
      }
   }

   private static int dismissNamed(CommandSourceStack var0, String var1) {
      MinecraftServer var2 = var0.getServer();
      ServerPlayer var3 = var2.getPlayerList().getPlayerByName(var1);
      if (var3 == null) {
         var0.sendFailure(Component.literal("§cИгрок «" + var1 + "» сейчас не в сети."));
         return 0;
      } else {
         ServerPlayer var4 = var0.getEntity() instanceof ServerPlayer var5 ? var5 : var3;
         int var7 = BoryaMultiplayerHelper.dismissPlayerBorya(var2, var3.getUUID(), var4, true);
         var0.sendSuccess(
            () -> Component.literal(
               "§6✦ §eМультиплеер Бори §8» §aБоря игрока §f" + var3.getName().getString() + " §aубран и отключён (удалено: " + var7 + ")."
            ),
            true
         );
         return 1;
      }
   }

   private static int enableSelf(CommandSourceStack var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         BoryaEntity var3 = BoryaMultiplayerHelper.enablePlayerBorya(var0.getServer(), var1);
         var0.sendSuccess(
            () -> Component.literal(
               var3 != null ? "§6✦ §eБоря §8» §aТвой Боря снова с тобой!" : "§6✦ §eБоря §8» §eНе удалось призвать Борю — проверь §e/boryareturn§e."
            ),
            false
         );
         return var3 != null ? 1 : 0;
      } else {
         return 0;
      }
   }
}
