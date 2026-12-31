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
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class BoryaUpdate28Entry implements ModInitializer {
   public void onInitialize() {
      BoryaUpdate28Network.registerCommon();
      BoryaUpdate28Network.registerServerReceivers();
      ServerLivingEntityEvents.AFTER_DEATH.register((AfterDeath)(var0, var1) -> BoryaNetherUpgradeHelper.onEntityDeath(var0, var1));
      ServerTickEvents.END_SERVER_TICK.register(BoryaModCompatHelper::tickServer);
      ServerTickEvents.END_SERVER_TICK.register(BoryaBugfixes281Helper::tickServer);
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> BoryaUpdate28Network.sendWardrobeExtraTo(var0.method_32311()));
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> BoryaPetNetwork.onPlayerDisconnect(var0.method_32311()));
      PlayerBlockBreakEvents.AFTER.register((After)(var0, var1, var2, var3, var4) -> BoryaBugfixes281Helper.onPlayerBrokeBlock(var0, var1, var2, var3));
      UseEntityCallback.EVENT.register((UseEntityCallback)(var0, var1, var2, var3, var4) -> BoryaModCompatHelper.onPlayerUseEntity(var0, var1, var2, var3));
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(var0, var1, var2) -> {
               var0.register((LiteralArgumentBuilder)class_2170.method_9247("boryacompat").executes(var0x -> {
                  List var1x = BoryaModCompatHelper.getCompatEntries();
                  ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§e✦ Совместимость Бори 2.8.1:"), false);

                  for (BoryaModCompatHelper.CompatEntry var3 : var1x) {
                     String var4 = (var3.loaded() ? "§a[+]§r " : "§8[-]§7 ") + var3.name() + " §8(" + var3.desc() + ")";
                     ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470(var4), false);
                  }

                  if (((class_2168)var0x.getSource()).method_9228() instanceof class_3222 var5) {
                     BoryaUpdate28Network.sendControlTo(var5, "settings");
                  }

                  return 1;
               }));
               var0.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                    "borya4thwall"
                                 )
                                 .executes(var0x -> {
                                    class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                                    BoryaUpdate28Network.sendControlTo(var1x, "consent");
                                    return 1;
                                 }))
                              .then(class_2170.method_9247("consent").executes(var0x -> {
                                 class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                                 BoryaUpdate28Network.sendControlTo(var1x, "consent");
                                 return 1;
                              })))
                           .then(class_2170.method_9247("on").executes(var0x -> {
                              class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                              BoryaUpdate28Network.sendControlTo(var1x, "on");
                              return 1;
                           })))
                        .then(class_2170.method_9247("off").executes(var0x -> {
                           class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                           BoryaUpdate28Network.sendControlTo(var1x, "off");
                           return 1;
                        })))
                     .then(class_2170.method_9247("status").executes(var0x -> {
                        class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                        BoryaUpdate28Network.sendControlTo(var1x, "status");
                        return 1;
                     }))
               );
               var0.register(buildMpCommand("boryamp"));
               var0.register(buildMpCommand("борямп"));
               var0.register(
                  (LiteralArgumentBuilder)class_2170.method_9247("боряубрать")
                     .executes(
                        var0x -> {
                           class_3222 var1x = ((class_2168)var0x.getSource()).method_9207();
                           int var2x = BoryaMultiplayerHelper.dismissPlayerBorya(
                              ((class_2168)var0x.getSource()).method_9211(), var1x.method_5667(), var1x, true
                           );
                           ((class_2168)var0x.getSource())
                              .method_9226(
                                 () -> class_2561.method_43470(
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

   private static boolean canManageServerMp(class_2168 var0) {
      if (var0 == null) {
         return false;
      }

      MinecraftServer var1 = var0.method_9211();
      return var1 != null && !var1.method_3816() ? true : var0.method_9259(2);
   }

   private static LiteralArgumentBuilder<class_2168> buildMpCommand(String var0) {
      return (LiteralArgumentBuilder<class_2168>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                    var0
                                 )
                                 .executes(var0x -> sendMpStatus((class_2168)var0x.getSource())))
                              .then(class_2170.method_9247("status").executes(var0x -> sendMpStatus((class_2168)var0x.getSource()))))
                           .then(
                              ((LiteralArgumentBuilder)class_2170.method_9247("single").requires(BoryaUpdate28Entry::canManageServerMp))
                                 .executes(
                                    var0x -> {
                                       class_3222 var1 = ((class_2168)var0x.getSource()).method_9228() instanceof class_3222 var2 ? var2 : null;
                                       int var4 = BoryaMultiplayerHelper.switchMultiplayerMode(((class_2168)var0x.getSource()).method_9211(), var1, true);
                                       ((class_2168)var0x.getSource())
                                          .method_9226(
                                             () -> class_2561.method_43470(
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
                           ((LiteralArgumentBuilder)class_2170.method_9247("personal").requires(BoryaUpdate28Entry::canManageServerMp))
                              .executes(
                                 var0x -> {
                                    class_3222 var1 = ((class_2168)var0x.getSource()).method_9228() instanceof class_3222 var2 ? var2 : null;
                                    BoryaMultiplayerHelper.switchMultiplayerMode(((class_2168)var0x.getSource()).method_9211(), var1, false);
                                    ((class_2168)var0x.getSource())
                                       .method_9226(
                                          () -> class_2561.method_43470("§6✦ §eМультиплеер Бори §8» §bВключён режим «Личный Боря у каждого игрока»!"), true
                                       );
                                    return 1;
                                 }
                              )
                        ))
                     .then(
                        ((LiteralArgumentBuilder)class_2170.method_9247("off").executes(var0x -> dismissSelf((class_2168)var0x.getSource())))
                           .then(
                              ((RequiredArgumentBuilder)class_2170.method_9244("player", StringArgumentType.word()).requires(var0x -> var0x.method_9259(2)))
                                 .executes(var0x -> dismissNamed((class_2168)var0x.getSource(), StringArgumentType.getString(var0x, "player")))
                           )
                     ))
                  .then(class_2170.method_9247("dismiss").executes(var0x -> dismissSelf((class_2168)var0x.getSource()))))
               .then(class_2170.method_9247("on").executes(var0x -> enableSelf((class_2168)var0x.getSource()))))
            .then(class_2170.method_9247("enable").executes(var0x -> enableSelf((class_2168)var0x.getSource()))))
         .then(
            ((LiteralArgumentBuilder)class_2170.method_9247("clean").requires(BoryaUpdate28Entry::canManageServerMp))
               .executes(
                  var0x -> {
                     class_3222 var1 = ((class_2168)var0x.getSource()).method_9228() instanceof class_3222 var2 ? var2 : null;
                     int var4 = BoryaMultiplayerHelper.cleanExtraUnownedBoryas(((class_2168)var0x.getSource()).method_9211(), var1);
                     ((class_2168)var0x.getSource())
                        .method_9226(
                           () -> class_2561.method_43470("§6✦ §eМультиплеер Бори §8» §aОчистка завершена, убрано лишних/отключённых Борь: §f" + var4), true
                        );
                     return 1;
                  }
               )
         );
   }

   private static int sendMpStatus(class_2168 var0) {
      class_3222 var1 = var0.method_9228() instanceof class_3222 var2 ? var2 : null;

      for (String var5 : BoryaMultiplayerHelper.buildStatusLines(var0.method_9211(), var1)) {
         var0.method_9226(() -> class_2561.method_43470(var5), false);
      }

      return 1;
   }

   private static int dismissSelf(class_2168 var0) {
      if (var0.method_9228() instanceof class_3222 var1) {
         int var3 = BoryaMultiplayerHelper.dismissPlayerBorya(var0.method_9211(), var1.method_5667(), var1, true);
         var0.method_9226(
            () -> class_2561.method_43470(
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

   private static int dismissNamed(class_2168 var0, String var1) {
      MinecraftServer var2 = var0.method_9211();
      class_3222 var3 = var2.method_3760().method_14566(var1);
      if (var3 == null) {
         var0.method_9213(class_2561.method_43470("§cИгрок «" + var1 + "» сейчас не в сети."));
         return 0;
      } else {
         class_3222 var4 = var0.method_9228() instanceof class_3222 var5 ? var5 : var3;
         int var7 = BoryaMultiplayerHelper.dismissPlayerBorya(var2, var3.method_5667(), var4, true);
         var0.method_9226(
            () -> class_2561.method_43470(
               "§6✦ §eМультиплеер Бори §8» §aБоря игрока §f" + var3.method_5477().getString() + " §aубран и отключён (удалено: " + var7 + ")."
            ),
            true
         );
         return 1;
      }
   }

   private static int enableSelf(class_2168 var0) {
      if (var0.method_9228() instanceof class_3222 var1) {
         BoryaEntity var3 = BoryaMultiplayerHelper.enablePlayerBorya(var0.method_9211(), var1);
         var0.method_9226(
            () -> class_2561.method_43470(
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
