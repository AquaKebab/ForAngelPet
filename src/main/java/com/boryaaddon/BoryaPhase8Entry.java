package com.boryaaddon;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaAfkAnimHelper;
import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.BoryaCampHelper;
import com.boryaaddon.ai.BoryaCareOfferHelper;
import com.boryaaddon.ai.BoryaCaveEscapeHelper;
import com.boryaaddon.ai.BoryaChunkLoadingHelper;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.BoryaCoopSocialHelper;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaFriendAnimHelper;
import com.boryaaddon.ai.BoryaGuardianHelper;
import com.boryaaddon.ai.BoryaHumanBehaviorHelper;
import com.boryaaddon.ai.BoryaHuntConfirmHelper;
import com.boryaaddon.ai.BoryaInspectDialogueHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaPetHelper;
import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import com.boryaaddon.ai.BoryaReactionAnimHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.BoryaSmartMineHelper;
import com.boryaaddon.ai.BoryaSocialChatHelper;
import com.boryaaddon.ai.BoryaSocialPlayHelper;
import com.boryaaddon.ai.BoryaVehicleHelper;
import com.boryaaddon.ai.CoopHuntHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.CraftWorkLogic;
import com.boryaaddon.ai.CreeperRepairHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.PiglinBarterHelper;
import com.boryaaddon.mixin.WorldSkillsAccessor;
import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonSkillsData;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.AllowChatMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;

public final class BoryaPhase8Entry implements ModInitializer {
   private static String extractMessageText(PlayerChatMessage var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.signedContent();
      if (var1 == null || var1.isBlank()) {
         try {
            var1 = var0.decoratedContent().getString();
         } catch (Throwable var3) {
         }
      }

      return var1;
   }

   private static void suppressAllLegacyChat(ServerLevel var0, ServerPlayer var1, double var2, long var4) {
      if (var0 != null && var1 != null) {
         for (BoryaEntity var7 : var0.getEntitiesOfClass(BoryaEntity.class, var1.getBoundingBox().inflate(var2), var0x -> var0x != null && var0x.isAlive())) {
            BoryaCookingHelper.suppressLegacyFoodChat(var7, var4);

            try {
               AddonBoryaState.Data var8 = AddonBoryaState.of(var7);
               if (var8 != null) {
                  var8.nextChatTriggerTick = Math.max(var8.nextChatTriggerTick, var4 + 20L);
               }
            } catch (Throwable var9) {
            }
         }
      }
   }

   private static boolean isPlayerStillValid(ServerPlayer var0, ServerLevel var1) {
      return var0 != null && var0.isAlive() && !var0.hasDisconnected() && var0.level() == var1;
   }

   private static boolean isClaimedByAiChat(ServerLevel var0, ServerPlayer var1, long var2) {
      if (var0 != null && var1 != null) {
         for (BoryaEntity var5 : var0.getEntitiesOfClass(BoryaEntity.class, var1.getBoundingBox().inflate(32.0), var0x -> var0x != null && var0x.isAlive())) {
            try {
               AddonBoryaState.Data var6 = AddonBoryaState.of(var5);
               if (var6 != null && var6.nextChatTriggerTick > var2 + 40L) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void onInitialize() {
      CoreBugFixHooks.disableRandomSlitPupilWeight();
      BoryaPetNetwork.registerCommon();
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> {
         if (var0 != null && var0.getPlayer() != null) {
            ServerPlayer var3 = var0.getPlayer();
            BoryaMultiplayerHelper.onPlayerJoin(var3, var2);
            BoryaPetNetwork.sendLockedChestsTo(var3);
            BoryaPetNetwork.sendWorldSkillsTo(var3, var2);
            BoryaPetNetwork.scheduleDelayedWorldSkillsSync(var3, var2);
            BoryaDiaryData var4 = BoryaDiaryData.get(var2);
            if (var4 != null) {
               var4.ensureFirstMeetDay(var2);
               BoryaDiaryData.sendSyncTo(var3, false);
               if (!var4.isBetaPrompted() && (!var2.isDedicatedServer() || var3.hasPermissions(2))) {
                  BoryaPetNetwork.sendBetaPromptTo(var3);
               }
            }
         }
      });
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(var0, var1, var2) -> {
               var0.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("boryamode")
                              .executes(var0x -> {
                                 if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x) {
                                    BoryaPetNetwork.sendBetaPromptTo(var1x);
                                    return 1;
                                 } else {
                                    return 0;
                                 }
                              }))
                           .then(
                              Commands.literal("full")
                                 .executes(
                                    var0x -> {
                                       BoryaDiaryData var1x = BoryaDiaryData.get(((CommandSourceStack)var0x.getSource()).getServer());
                                       if (var1x != null) {
                                          var1x.setBetaChoice(true);

                                          for (ServerPlayer var3 : ((CommandSourceStack)var0x.getSource()).getServer().getPlayerList().getPlayers()) {
                                             BoryaDiaryData.sendSyncTo(var3, false);
                                          }
                                       }

                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(
                                             () -> Component.literal(
                                                "§6✦ §eБоря · Живой Мир §8» §aПолный режим включён! §fДневник и 3D-примерочная доступны в §eR§f, §e/boryadiary §fи §e/boryawardrobe§7."
                                             ),
                                             false
                                          );
                                       return 1;
                                    }
                                 )
                           ))
                        .then(
                           Commands.literal("classic")
                              .executes(
                                 var0x -> {
                                    BoryaDiaryData var1x = BoryaDiaryData.get(((CommandSourceStack)var0x.getSource()).getServer());
                                    if (var1x != null) {
                                       var1x.setBetaChoice(false);

                                       for (ServerPlayer var3 : ((CommandSourceStack)var0x.getSource()).getServer().getPlayerList().getPlayers()) {
                                          BoryaDiaryData.sendSyncTo(var3, false);
                                       }
                                    }

                                    ((CommandSourceStack)var0x.getSource())
                                       .sendSuccess(
                                          () -> Component.literal(
                                             "§6✦ §eБоря §8» §fВключён классический режим (3D-примерочная всё равно доступна в §eR§f и §e/boryawardrobe§7)."
                                          ),
                                          false
                                       );
                                    return 1;
                                 }
                              )
                        ))
                     .then(
                        Commands.literal("status")
                           .executes(
                              var0x -> {
                                 boolean var1x = BoryaDiaryData.isBetaEnabled(((CommandSourceStack)var0x.getSource()).getServer());
                                 ((CommandSourceStack)var0x.getSource())
                                    .sendSuccess(
                                       () -> Component.literal(
                                          var1x
                                             ? "§6✦ §eБоря · Живой Мир §8» §aПОЛНЫЙ §7(Дневник и 3D-примерочная доступны в R и /boryadiary)"
                                             : "§6✦ §eБоря §8» §7Классический режим. Включить полный: §e/boryamode full"
                                       ),
                                       false
                                    );
                                 return 1;
                              }
                           )
                     )
               );
               var0.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("boryabeta")
                              .executes(var0x -> {
                                 if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x) {
                                    BoryaPetNetwork.sendBetaPromptTo(var1x);
                                    return 1;
                                 } else {
                                    return 0;
                                 }
                              }))
                           .then(
                              Commands.literal("on")
                                 .executes(
                                    var0x -> {
                                       BoryaDiaryData var1x = BoryaDiaryData.get(((CommandSourceStack)var0x.getSource()).getServer());
                                       if (var1x != null) {
                                          var1x.setBetaChoice(true);

                                          for (ServerPlayer var3 : ((CommandSourceStack)var0x.getSource()).getServer().getPlayerList().getPlayers()) {
                                             BoryaDiaryData.sendSyncTo(var3, false);
                                          }
                                       }

                                       ((CommandSourceStack)var0x.getSource())
                                          .sendSuccess(
                                             () -> Component.literal(
                                                "§6✦ §eБоря · Живой Мир §8» §aПолный режим включён! §fДневник и 3D-примерочная доступны в §eR§f, §e/boryadiary §fи §e/boryawardrobe§7."
                                             ),
                                             false
                                          );
                                       return 1;
                                    }
                                 )
                           ))
                        .then(Commands.literal("off").executes(var0x -> {
                           BoryaDiaryData var1x = BoryaDiaryData.get(((CommandSourceStack)var0x.getSource()).getServer());
                           if (var1x != null) {
                              var1x.setBetaChoice(false);

                              for (ServerPlayer var3 : ((CommandSourceStack)var0x.getSource()).getServer().getPlayerList().getPlayers()) {
                                 BoryaDiaryData.sendSyncTo(var3, false);
                              }
                           }

                           ((CommandSourceStack)var0x.getSource()).sendSuccess(() -> Component.literal("§6✦ §eБоря §8» §fВключён классический режим."), false);
                           return 1;
                        })))
                     .then(
                        Commands.literal("status")
                           .executes(
                              var0x -> {
                                 boolean var1x = BoryaDiaryData.isBetaEnabled(((CommandSourceStack)var0x.getSource()).getServer());
                                 ((CommandSourceStack)var0x.getSource())
                                    .sendSuccess(
                                       () -> Component.literal(
                                          var1x
                                             ? "§6✦ §eБоря · Живой Мир §8» §aПОЛНЫЙ §7(Дневник доступен в R и /boryadiary)"
                                             : "§6✦ §eБоря §8» §7Классический режим. Включить полный: §e/boryamode full"
                                       ),
                                       false
                                    );
                                 return 1;
                              }
                           )
                     )
               );
               var0.register(
                  (LiteralArgumentBuilder)Commands.literal("boryadiary")
                     .executes(
                        var0x -> {
                           if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x) {
                              if (!BoryaDiaryData.isBetaEnabled(((CommandSourceStack)var0x.getSource()).getServer())) {
                                 var1x.sendSystemMessage(
                                    Component.literal("§6✦ §eДневник Бори §8» §7Доступен в режиме «Живой Мир». Включи его командой §e/boryamode full§7.")
                                 );
                                 return 0;
                              } else {
                                 BoryaDiaryData.sendSyncTo(var1x, true);
                                 return 1;
                              }
                           } else {
                              return 0;
                           }
                        }
                     )
               );
               var0.register((LiteralArgumentBuilder)Commands.literal("boryaoutfit").executes(var0x -> {
                  if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x) {
                     BoryaDiaryData.sendOutfitSyncTo(var1x, true);
                     return 1;
                  } else {
                     return 0;
                  }
               }));
               var0.register((LiteralArgumentBuilder)Commands.literal("boryawardrobe").executes(var0x -> {
                  if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x) {
                     BoryaDiaryData.sendOutfitSyncTo(var1x, true);
                     return 1;
                  } else {
                     return 0;
                  }
               }));
               var0.register(
                  (LiteralArgumentBuilder)Commands.literal("boryareturn")
                     .executes(
                        var0x -> ((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x
                           ? BoryaPortalAndSleepHelper.recoverOrRespawnBorya(var1x)
                           : 0
                     )
               );
               var0.register(
                  (LiteralArgumentBuilder)Commands.literal("борявернуть")
                     .executes(
                        var0x -> ((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var1x
                           ? BoryaPortalAndSleepHelper.recoverOrRespawnBorya(var1x)
                           : 0
                     )
               );
               var0.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("boryaskills")
                        .executes(
                           var0x -> {
                              MinecraftServer var1x = ((CommandSourceStack)var0x.getSource()).getServer();
                              ServerLevel var2x = var1x != null ? var1x.overworld() : null;
                              if (var2x != null && CoreBugFixHooks.getLiveBoryaCount() > 0) {
                                 BoryaProgress.боряЕсть(var2x);
                              }

                              WorldSkills var3 = WorldSkills.get();
                              long var4 = var3 instanceof WorldSkillsAccessor var6 ? var6.boryaaddon$getProzhito() : -1L;
                              boolean var9 = var2x == null || var2x.getGameRules().getBoolean(GameRules.ADVANCE_TIME);
                              if (((CommandSourceStack)var0x.getSource()).getEntity() instanceof ServerPlayer var10) {
                                 BoryaPetNetwork.sendWorldSkillsTo(var10, var1x);
                                 AddonSkillsData var11 = AddonSkillsData.get(var1x);
                                 if (var11 != null) {
                                    AddonNetworking.syncTo(var10, var11);
                                 }
                              }

                              ((CommandSourceStack)var0x.getSource())
                                 .sendSuccess(
                                    () -> Component.literal(
                                       "§6✦ §eНавыки Бори §8» §7тики="
                                          + var4
                                          + ", заработано очков="
                                          + BoryaProgress.заработано()
                                          + ", доступно="
                                          + BoryaProgress.очки()
                                          + ", цикл дня="
                                          + (var9 ? "§aВКЛ" : "§eВЫКЛ (серверный фолбек)")
                                    ),
                                    false
                                 );
                              return 1;
                           }
                        ))
                     .then(
                        Commands.literal("sync")
                           .executes(
                              var0x -> {
                                 MinecraftServer var1x = ((CommandSourceStack)var0x.getSource()).getServer();
                                 BoryaPetNetwork.clearServerSyncCache();
                                 BoryaPetNetwork.tickWorldSkillsSync(var1x, true);
                                 AddonSkillsData var2x = AddonSkillsData.get(var1x);
                                 if (var2x != null && var1x != null) {
                                    for (ServerPlayer var4 : var1x.getPlayerList().getPlayers()) {
                                       AddonNetworking.syncTo(var4, var2x);
                                    }
                                 }

                                 ((CommandSourceStack)var0x.getSource())
                                    .sendSuccess(
                                       () -> Component.literal("§6✦ §eНавыки Бори §8» §aПринудительная синхронизация всем игрокам выполнена!"), false
                                    );
                                 return 1;
                              }
                           )
                     )
               );
            }
         );
      ServerTickEvents.END_SERVER_TICK.register((EndTick)var0 -> {
         BoryaPortalAndSleepHelper.onServerTick(var0);
         BoryaMultiplayerHelper.onServerTick(var0);
         BoryaPetNetwork.tickServerMainBranchProgress(var0);
         BoryaPetNetwork.tickWorldSkillsSync(var0);
      });
      PlayerBlockBreakEvents.AFTER.register((After)(var0, var1, var2, var3, var4) -> {
         if (var0 instanceof ServerLevel var5) {
            CreeperRepairHelper.recordPlayerBrokeBlock(var5, var2);
            BoryaSmartChestHelper.onBlockBroken(var5, var2);
            CoreBugFixHooks.recordPlayerBlockBreak(var5, var1, var2);
            BoryaSmartMineHelper.onPlayerBrokeBlock(var5, var1, var2, var3);
            if (var3 != null && (var3.is(Blocks.DIAMOND_ORE) || var3.is(Blocks.DEEPSLATE_DIAMOND_ORE)) && var1 instanceof ServerPlayer var6) {
               BoryaDiaryData.onDiamondFound(var5, var6);
            }
         }
      });
      UseEntityCallback.EVENT
         .register(
            (UseEntityCallback)(var0, var1, var2, var3, var4) -> var1 instanceof ServerLevel var5
               ? BoryaCoopSocialHelper.handleNameTagUse(var0, var5, var2, var3)
               : InteractionResult.PASS
         );
      ServerMessageEvents.ALLOW_CHAT_MESSAGE
         .register(
            (AllowChatMessage)(var0, var1, var2) -> {
               if (var1 != null && var0 != null) {
                  String var3 = extractMessageText(var0);
                  if (var3 != null && !var3.isBlank()) {
                     String var4 = var3.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[!?,.;:«»\"'()]", " ").replaceAll("\\s+", " ").trim();
                     ServerLevel var5 = var1.level();
                     if (var5 != null) {
                        long var6 = var5.getGameTime();
                        if (BoryaHuntConfirmHelper.isPendingChatReply(var5, var1, var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaHuntConfirmHelper.tryHandleChatReply(var5, var1, var4);
                              }
                           });
                        } else if (BoryaPortalAndSleepHelper.shouldInterceptFarRecall(var5, var1, var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaPortalAndSleepHelper.tryHandleFarRecallChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaCoopSocialHelper.isCoopChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaCoopSocialHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaMultiplayerHelper.isMultiplayerChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaMultiplayerHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaSocialChatHelper.isPromptTalkCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaSocialChatHelper.tryTriggerPairChatNow(var5, var1);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaCookingHelper.isCookingChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaCookingHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaSmartChestHelper.isSmartChestChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaSmartChestHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaFollowHelper.isStopFollowChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaFollowHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaVehicleHelper.isMinecartChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaVehicleHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaVehicleHelper.isPlainExitChatCommand(var4)) {
                           BoryaEntity var8 = BoryaCookingHelper.findNearestBorya(var5, var1, 28.0);
                           if (var8 != null && BoryaVehicleHelper.isRidingMinecart(var8)) {
                              suppressAllLegacyChat(var5, var1, 32.0, var6);
                              var5.getServer().execute(() -> {
                                 if (isPlayerStillValid(var1, var5)) {
                                    BoryaVehicleHelper.tryHandleChat(var5, var1, var4);
                                 }
                              });
                           }
                        } else if (BoryaPetHelper.isPetChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaPetHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaCareOfferHelper.isCareChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaCareOfferHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaFriendAnimHelper.isFriendAnimChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaFriendAnimHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaHumanBehaviorHelper.isMoodChat(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaHumanBehaviorHelper.tryHandleMoodChat(var5, var1, var4);
                              }
                           });
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaCampHelper.isCampChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaCampHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (BoryaChunkLoadingHelper.isChunkChatCommand(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaChunkLoadingHelper.tryHandleChat(var5, var1, var4);
                              }
                           });
                        } else if (var4.equals("дневник бори") || var4.equals("открой дневник") || var4.equals("дневник")) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer()
                              .execute(
                                 () -> {
                                    if (isPlayerStillValid(var1, var5)) {
                                       if (BoryaDiaryData.isBetaEnabled(var5.getServer())) {
                                          BoryaDiaryData.sendSyncTo(var1, true);
                                       } else {
                                          var1.sendSystemMessage(
                                             Component.literal(
                                                "§6✦ §eДневник Бори §8» §7Доступен в режиме «Живой Мир». Включи командой §e/boryamode full§7."
                                             )
                                          );
                                       }
                                    }
                                 }
                              );
                        } else if (!isClaimedByAiChat(var5, var1, var6) && BoryaReactionAnimHelper.isSocialOrEmoteChat(var4)) {
                           suppressAllLegacyChat(var5, var1, 32.0, var6);
                           var5.getServer().execute(() -> {
                              if (isPlayerStillValid(var1, var5)) {
                                 BoryaReactionAnimHelper.tryHandleSocialChat(var5, var1, var4);
                              }
                           });
                        }
                     }
                  }
               }

               return true;
            }
         );
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)var0 -> {
         if (var0 != null) {
            for (ServerLevel var2 : var0.getAllLevels()) {
               if (var2 != null) {
                  for (Entity var4 : var2.getAllEntities()) {
                     if (var4 instanceof BoryaEntity var5) {
                        try {
                           var5.stop();
                        } catch (Throwable var9) {
                        }

                        CoreBugFixHooks.cancelAllPhase8Tasks(var5);
                        CoopHuntHelper.cancelHunt(var5);
                        PiglinBarterHelper.stopBarter(var5);
                        ElytraFlightHelper.forceLandIfFlying(var5);
                        AddonBoryaState.Data var6 = AddonBoryaState.of(var5);
                        if (var6 != null && var6.targetedMineCollected != null && !var6.targetedMineCollected.isEmpty()) {
                           for (ItemStack var8 : var6.targetedMineCollected) {
                              if (var8 != null && !var8.isEmpty()) {
                                 AddonBoryaState.stowOrDrop(var5, var8.copy());
                              }
                           }

                           var6.targetedMineCollected.clear();
                        }
                     }
                  }
               }
            }
         }

         BoryaPetHelper.clearAll();
         BoryaCareOfferHelper.clearAll();
         BoryaDiaryData.clearOnServerStop();
         CreeperRepairHelper.clearAll();
         BoryaCookingHelper.clearAll();
         BoryaSmartChestHelper.clearAll();
         BoryaVehicleHelper.clearAll();
         BoryaFollowHelper.clearAll();
         BoryaReactionAnimHelper.clearAll();
         BoryaInspectDialogueHelper.clearAll();
         BoryaPortalAndSleepHelper.clearAll();
         BoryaMultiplayerHelper.clearAll();
         BoryaSocialChatHelper.clearAll();
         BoryaCoopSocialHelper.clearAll();
         BoryaCaveEscapeHelper.clearAll();
         BoryaSmartMineHelper.clearAll();
         BoryaHuntConfirmHelper.clearAll();
         BoryaAfkAnimHelper.clearAll();
         BoryaFriendAnimHelper.clearAll();
         BoryaHumanBehaviorHelper.clearAll();
         BoryaBaseFixesHelper.clearAll();
         BoryaGuardianHelper.clearAll();
         BoryaSocialPlayHelper.clearAll();
         BoryaCampHelper.clearAll();
         BoryaChunkLoadingHelper.clearAll();
         PiglinBarterHelper.clearAll();
         CraftWorkLogic.clearAskMemory();
         CoreBugFixHooks.clearAll();
         BoryaPetNetwork.clearServerSyncCache();
      });
   }
}
