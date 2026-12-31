package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.ai.BoryaCareOfferHelper;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaFriendAnimHelper;
import com.boryaaddon.ai.BoryaMultiplayerData;
import com.boryaaddon.ai.BoryaPetHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.mixin.WorldSkillsAccessor;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;

public final class BoryaPetNetwork {
   private static boolean registered = false;
   public static final int SCENE_PET = 0;
   public static final int SCENE_HIGH_FIVE = 1;
   public static final int SCENE_HUG = 2;
   public static final int SCENE_CARE_HEAL = 4;
   public static final int SCENE_WAKE_FISH = 5;
   public static final int ACTION_PET_REACTION = 1;
   public static final int ACTION_CANCEL_SOCIAL = 5;
   private static volatile String lastSyncedWorldSkillsKey = "";
   private static int worldSkillsSyncTickCounter = 0;
   private static long lastServerProgressGameTime = -1L;
   private static long lastObservedProzhito = Long.MIN_VALUE;
   private static int lastSyncedPlayerCount = -1;
   private static int lastObservedBoryaEarned = -1;
   private static int lastObservedMineLevel = -1;
   private static int lastObservedFightLevel = -1;
   private static long firstDigWaitStartedMs = -1L;
   private static long nextSyncWarnMs = 0L;
   private static final Map<UUID, Long> PENDING_DELAYED_SKILL_SYNC = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PENDING_SECOND_SKILL_SYNC = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_SYNCED_KEY_BY_PLAYER = new ConcurrentHashMap<>();

   private BoryaPetNetwork() {
   }

   public static void registerCommon() {
      if (!registered) {
         registered = true;
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.PetScenePayload.TYPE, BoryaPetNetwork.PetScenePayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.SocialScenePayload.TYPE, BoryaPetNetwork.SocialScenePayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.EmotePayload.TYPE, BoryaPetNetwork.EmotePayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.FurColorPayload.TYPE, BoryaPetNetwork.FurColorPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.LockedChestsSyncPayload.TYPE, BoryaPetNetwork.LockedChestsSyncPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.CareOfferPayload.TYPE, BoryaPetNetwork.CareOfferPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.BetaPromptPayload.TYPE, BoryaPetNetwork.BetaPromptPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.DiarySyncPayload.TYPE, BoryaPetNetwork.DiarySyncPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.OutfitSyncPayload.TYPE, BoryaPetNetwork.OutfitSyncPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaPetNetwork.WorldSkillsSyncPayload.TYPE, BoryaPetNetwork.WorldSkillsSyncPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.PetCancelPayload.TYPE, BoryaPetNetwork.PetCancelPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.ToggleNoTeleportPayload.TYPE, BoryaPetNetwork.ToggleNoTeleportPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.TouchActionPayload.TYPE, BoryaPetNetwork.TouchActionPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.CareResponsePayload.TYPE, BoryaPetNetwork.CareResponsePayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.BetaChoicePayload.TYPE, BoryaPetNetwork.BetaChoicePayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.DiaryRequestPayload.TYPE, BoryaPetNetwork.DiaryRequestPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.SetOutfitPayload.TYPE, BoryaPetNetwork.SetOutfitPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaPetNetwork.WorldSkillBuyPayload.TYPE, BoryaPetNetwork.WorldSkillBuyPayload.CODEC);
         ServerPlayNetworking.registerGlobalReceiver(BoryaPetNetwork.PetCancelPayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null && var1.server() != null) {
               var1.server().execute(() -> {
                  BoryaPetHelper.cancelByPlayer(var2, var0.boryaId());
                  BoryaFriendAnimHelper.cancelByPlayer(var2, var0.boryaId());
                  BoryaCareOfferHelper.cancelByPlayer(var2, var0.boryaId());
               });
            }
         });
         ServerPlayNetworking.registerGlobalReceiver(BoryaPetNetwork.CareResponsePayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null && var1.server() != null) {
               var1.server().execute(() -> {
                  if (var2.isAlive() && !var2.hasDisconnected()) {
                     BoryaCareOfferHelper.onPlayerResponse(var2, var0.boryaId(), var0.accepted());
                  }
               });
            }
         });
         ServerPlayNetworking.registerGlobalReceiver(BoryaPetNetwork.TouchActionPayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null && var1.server() != null) {
               var1.server().execute(() -> {
                  if (var2.isAlive() && !var2.hasDisconnected()) {
                     int var2x = var0.boryaId();
                     int var3 = var0.action();
                     int var4 = var0.param();
                     if (var3 == 1) {
                        BoryaPetHelper.onTouchInteraction(var2, var2x, var4);
                     } else if (var3 == 5) {
                        BoryaPetHelper.cancelByPlayer(var2, var2x);
                     }
                  }
               });
            }
         });
         ServerPlayNetworking.registerGlobalReceiver(
            BoryaPetNetwork.ToggleNoTeleportPayload.TYPE,
            (var0, var1) -> {
               ServerPlayer var2 = var1.player();
               if (var2 != null && var1.server() != null) {
                  var1.server()
                     .execute(
                        () -> {
                           if (var2.isAlive() && !var2.hasDisconnected()) {
                              BoryaMultiplayerData var2x = BoryaMultiplayerData.get(var1.server());
                              if (var2x != null) {
                                 boolean var3 = var2x.toggleNoTeleport(var2.getUUID());
                                 var2.displayClientMessage(
                                    Component.literal(
                                       var3
                                          ? "§cТелепортация Бори: ВЫКЛ (не будет телепортироваться за тобой)"
                                          : "§aТелепортация Бори: ВКЛ (снова может телепортироваться за тобой)"
                                    ),
                                    true
                                 );
                                 var2.level()
                                    .playSound(
                                       null,
                                       var2.blockPosition(),
                                       var3 ? (SoundEvent)SoundEvents.UI_BUTTON_CLICK.comp_349() : SoundEvents.EXPERIENCE_ORB_PICKUP,
                                       SoundSource.PLAYERS,
                                       0.45F,
                                       var3 ? 0.85F : 1.25F
                                    );
                              }
                           }
                        }
                     );
               }
            }
         );
         ServerPlayNetworking.registerGlobalReceiver(
            BoryaPetNetwork.BetaChoicePayload.TYPE,
            (var0, var1) -> {
               ServerPlayer var2 = var1.player();
               if (var2 != null && var1.server() != null) {
                  var1.server()
                     .execute(
                        () -> {
                           if (!var2.hasDisconnected()) {
                              BoryaDiaryData var3 = BoryaDiaryData.get(var1.server());
                              if (var3 != null) {
                                 boolean var4 = var0.enableBeta();
                                 var3.setBetaChoice(var4);
                                 var3.ensureFirstMeetDay(var1.server());
                                 BoryaDiaryData.sendSyncTo(var2, false);
                                 var2.sendSystemMessage(
                                    Component.literal(
                                       var4
                                          ? "§6✦ §eБоря · Живой Мир §8» §aПолный режим включён! §fДневник и 3D-примерочная доступны в колесе §eR§f, §e/boryadiary §fи §e/boryawardrobe§7."
                                          : "§6✦ §eБоря §8» §fВыбран классический режим (3D-примерочная доступна по §e/boryawardrobe§f). Полный режим: §e/boryamode full§7."
                                    )
                                 );
                              }
                           }
                        }
                     );
               }
            }
         );
         ServerPlayNetworking.registerGlobalReceiver(
            BoryaPetNetwork.SetOutfitPayload.TYPE,
            (var0, var1) -> {
               ServerPlayer var2 = var1.player();
               if (var2 != null && var1.server() != null) {
                  var1.server()
                     .execute(
                        () -> {
                           if (!var2.hasDisconnected()) {
                              BoryaDiaryData var3 = BoryaDiaryData.get(var1.server());
                              if (var3 != null) {
                                 var3.setOutfitMask(var0.outfitMask());
                                 BoryaDiaryData.broadcastOutfit(var1.server());
                                 var2.level()
                                    .playSound(null, var2.blockPosition(), (SoundEvent)SoundEvents.ARMOR_EQUIP_LEATHER.comp_349(), SoundSource.PLAYERS, 0.55F, 1.15F);
                              }
                           }
                        }
                     );
               }
            }
         );
         ServerPlayNetworking.registerGlobalReceiver(BoryaPetNetwork.DiaryRequestPayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null && var1.server() != null) {
               var1.server().execute(() -> {
                  if (!var2.hasDisconnected()) {
                     if (!BoryaDiaryData.isBetaEnabled(var1.server())) {
                        var2.sendSystemMessage(Component.literal("§6✦ §eДневник Бори §8» §7Доступен в режиме «Живой Мир». Включить: §e/boryamode full§7."));
                     } else {
                        BoryaDiaryData.sendSyncTo(var2, true);
                     }
                  }
               });
            }
         });
         ServerPlayNetworking.registerGlobalReceiver(
            BoryaPetNetwork.WorldSkillBuyPayload.TYPE,
            (var0, var1) -> {
               ServerPlayer var2 = var1.player();
               MinecraftServer var3 = var1.server();
               if (var2 != null && var3 != null) {
                  var3.execute(
                     () -> {
                        if (!var2.hasDisconnected()) {
                           boolean var3x = false;
                           String var4 = var0.branch();
                           String var5 = var0.node();

                           try {
                              if (var3.overworld() != null) {
                                 BoryaProgress.боряЕсть(var3.overworld());
                              }

                              if ("borya".equals(var4)) {
                                 var3x = BoryaProgress.взять(var5);
                              } else if ("fight".equals(var4)) {
                                 var3x = FightProgress.взять(var5);
                              } else if ("mine".equals(var4)) {
                                 var3x = MineProgress.взять(var5);
                              }

                              BoryaAddonMod.LOGGER
                                 .info(
                                    "[BoryaMP] Skill buy from {}: branch={}, node={}, ok={}, boryaPoints={}",
                                    new Object[]{var2.getName().getString(), var4, var5, var3x, BoryaProgress.очки()}
                                 );
                           } catch (Throwable var7) {
                              BoryaAddonMod.LOGGER.warn("[BoryaMP] Skill buy error (branch={}, node={}): {}", new Object[]{var4, var5, var7.toString()});
                           }

                           if (var3x) {
                              var2.level().playSound(null, var2.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.15F);
                           }

                           lastSyncedWorldSkillsKey = "";
                           LAST_SYNCED_KEY_BY_PLAYER.clear();
                           tickWorldSkillsSync(var3, true);
                        }
                     }
                  );
               }
            }
         );
      }
   }

   public static void broadcastScene(ServerLevel var0, int var1, UUID var2, boolean var3, int var4) {
      if (var0 != null && var2 != null) {
         BoryaPetNetwork.PetScenePayload var5 = new BoryaPetNetwork.PetScenePayload(var1, var2, var3, var4);
         boolean var6 = false;

         for (ServerPlayer var8 : var0.players()) {
            if (var8 != null && ServerPlayNetworking.canSend(var8, BoryaPetNetwork.PetScenePayload.TYPE)) {
               ServerPlayNetworking.send(var8, var5);
               if (var2.equals(var8.getUUID())) {
                  var6 = true;
               }
            }
         }

         if (!var3 && !var6 && var0.getServer() != null) {
            ServerPlayer var9 = var0.getServer().getPlayerList().getPlayer(var2);
            if (var9 != null && ServerPlayNetworking.canSend(var9, BoryaPetNetwork.PetScenePayload.TYPE)) {
               ServerPlayNetworking.send(var9, var5);
            }
         }
      }
   }

   public static void broadcastSocialScene(ServerLevel var0, int var1, UUID var2, int var3, boolean var4, int var5, float var6) {
      if (var0 != null && var2 != null) {
         BoryaPetNetwork.SocialScenePayload var7 = new BoryaPetNetwork.SocialScenePayload(var1, var2, var3, var4, var5, var6);
         boolean var8 = false;

         for (ServerPlayer var10 : var0.players()) {
            if (var10 != null && ServerPlayNetworking.canSend(var10, BoryaPetNetwork.SocialScenePayload.TYPE)) {
               ServerPlayNetworking.send(var10, var7);
               if (var2.equals(var10.getUUID())) {
                  var8 = true;
               }
            }
         }

         if (!var4 && !var8 && var0.getServer() != null) {
            ServerPlayer var11 = var0.getServer().getPlayerList().getPlayer(var2);
            if (var11 != null && ServerPlayNetworking.canSend(var11, BoryaPetNetwork.SocialScenePayload.TYPE)) {
               ServerPlayNetworking.send(var11, var7);
            }
         }
      }
   }

   public static void broadcastEmote(ServerLevel var0, int var1, int var2, int var3) {
      if (var0 != null) {
         BoryaPetNetwork.EmotePayload var4 = new BoryaPetNetwork.EmotePayload(var1, var2, var3);

         for (ServerPlayer var6 : var0.players()) {
            if (var6 != null && ServerPlayNetworking.canSend(var6, BoryaPetNetwork.EmotePayload.TYPE)) {
               ServerPlayNetworking.send(var6, var4);
            }
         }
      }
   }

   public static void broadcastFurColor(ServerLevel var0, int var1, int var2) {
      if (var0 != null) {
         BoryaPetNetwork.FurColorPayload var3 = new BoryaPetNetwork.FurColorPayload(var1, var2);

         for (ServerPlayer var5 : var0.players()) {
            if (var5 != null && ServerPlayNetworking.canSend(var5, BoryaPetNetwork.FurColorPayload.TYPE)) {
               ServerPlayNetworking.send(var5, var3);
            }
         }
      }
   }

   public static void sendFurColorTo(ServerPlayer var0, int var1, int var2) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.FurColorPayload.TYPE)) {
         ServerPlayNetworking.send(var0, new BoryaPetNetwork.FurColorPayload(var1, var2));
      }
   }

   public static void sendLockedChestsTo(ServerPlayer var0) {
      if (var0 != null && var0.level() != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.LockedChestsSyncPayload.TYPE)) {
         ServerLevel var1 = var0.level();
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var1.getServer());
         List var3 = var2 != null ? var2.getLockedPositionsInDim(var1) : List.of();
         ServerPlayNetworking.send(var0, new BoryaPetNetwork.LockedChestsSyncPayload(var1.dimension().identifier().toString(), var3));
      }
   }

   public static void broadcastLockedChests(ServerLevel var0) {
      if (var0 != null) {
         BoryaMultiplayerData var1 = BoryaMultiplayerData.get(var0.getServer());
         List var2 = var1 != null ? var1.getLockedPositionsInDim(var0) : List.of();
         BoryaPetNetwork.LockedChestsSyncPayload var3 = new BoryaPetNetwork.LockedChestsSyncPayload(var0.dimension().identifier().toString(), var2);

         for (ServerPlayer var5 : var0.players()) {
            if (var5 != null && ServerPlayNetworking.canSend(var5, BoryaPetNetwork.LockedChestsSyncPayload.TYPE)) {
               ServerPlayNetworking.send(var5, var3);
            }
         }
      }
   }

   public static void sendCareOfferTo(ServerPlayer var0, int var1, int var2, String var3, String var4, int var5) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.CareOfferPayload.TYPE)) {
         ServerPlayNetworking.send(var0, new BoryaPetNetwork.CareOfferPayload(var1, var2, var3 != null ? var3 : "", var4 != null ? var4 : "", var5));
      }
   }

   public static void sendBetaPromptTo(ServerPlayer var0) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.BetaPromptPayload.TYPE)) {
         ServerPlayNetworking.send(var0, new BoryaPetNetwork.BetaPromptPayload());
      }
   }

   public static void sendDiarySyncTo(
      ServerPlayer var0,
      boolean var1,
      boolean var2,
      long var3,
      long var5,
      int var7,
      int var8,
      int var9,
      int var10,
      List<String> var11,
      List<Long> var12,
      List<String> var13,
      List<String> var14
   ) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.DiarySyncPayload.TYPE)) {
         ServerPlayNetworking.send(
            var0,
            new BoryaPetNetwork.DiarySyncPayload(
               var1,
               var2,
               var3,
               var5,
               var7,
               var8,
               var9,
               var10,
               var11 != null ? var11 : List.of(),
               var12 != null ? var12 : List.of(),
               var13 != null ? var13 : List.of(),
               var14 != null ? var14 : List.of()
            )
         );
      }
   }

   public static void sendOutfitSyncTo(ServerPlayer var0, int var1, boolean var2) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaPetNetwork.OutfitSyncPayload.TYPE)) {
         ServerPlayNetworking.send(var0, new BoryaPetNetwork.OutfitSyncPayload(var1 & 65535, var2));
      }
   }

   public static void clearServerSyncCache() {
      lastSyncedWorldSkillsKey = "";
      worldSkillsSyncTickCounter = 0;
      lastServerProgressGameTime = -1L;
      lastObservedProzhito = Long.MIN_VALUE;
      lastSyncedPlayerCount = -1;
      lastObservedBoryaEarned = -1;
      lastObservedMineLevel = -1;
      lastObservedFightLevel = -1;
      firstDigWaitStartedMs = -1L;
      PENDING_DELAYED_SKILL_SYNC.clear();
      PENDING_SECOND_SKILL_SYNC.clear();
      LAST_SYNCED_KEY_BY_PLAYER.clear();
   }

   public static void onPlayerDisconnect(ServerPlayer var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         PENDING_DELAYED_SKILL_SYNC.remove(var1);
         PENDING_SECOND_SKILL_SYNC.remove(var1);
         LAST_SYNCED_KEY_BY_PLAYER.remove(var1);
      }
   }

   private static void warnSync(String var0, Throwable var1) {
      long var2 = System.currentTimeMillis();
      if (var2 >= nextSyncWarnMs) {
         nextSyncWarnMs = var2 + 30000L;
         BoryaAddonMod.LOGGER.warn("[BoryaMP] {} failed: {}", var0, var1.toString());
      }
   }

   public static void scheduleDelayedWorldSkillsSync(ServerPlayer var0, MinecraftServer var1) {
      if (var0 != null && var1 != null && var1.overworld() != null) {
         long var2 = var1.overworld().getGameTime();
         UUID var4 = var0.getUUID();
         PENDING_DELAYED_SKILL_SYNC.put(var4, var2 + 20L);
         PENDING_SECOND_SKILL_SYNC.put(var4, var2 + 80L);
         LAST_SYNCED_KEY_BY_PLAYER.remove(var4);
         lastSyncedWorldSkillsKey = "";
      }
   }

   private static boolean hasAnyBorya(MinecraftServer var0) {
      if (CoreBugFixHooks.getLiveBoryaCount() > 0) {
         return true;
      }

      if (var0 == null) {
         return false;
      }

      BoryaMultiplayerData var1 = BoryaMultiplayerData.get(var0);
      if (var1 != null) {
         for (BoryaMultiplayerData.Profile var3 : var1.allProfiles()) {
            if (var3 != null && var3.boryaUuid != null) {
               return true;
            }
         }
      }

      return false;
   }

   public static void tickServerMainBranchProgress(MinecraftServer var0) {
      if (var0 != null) {
         ServerLevel var1 = var0.overworld();
         if (var1 != null) {
            boolean var2 = hasAnyBorya(var0);
            if (var2) {
               BoryaProgress.боряЕсть(var1);
            }

            WorldSkills var3 = WorldSkills.get();
            if (var3 instanceof WorldSkillsAccessor var4) {
               long var17 = var1.getGameTime();
               long var7 = var4.boryaaddon$getProzhito();
               if (var7 >= 0L && lastServerProgressGameTime >= 0L && lastObservedProzhito >= 0L) {
                  long var9 = var17 - lastServerProgressGameTime;
                  if (var9 > 0L && var7 <= lastObservedProzhito && !var0.getPlayerList().getPlayers().isEmpty() && var2) {
                     long var11 = Math.min(var9, 200L);
                     long var13 = AddonSkillsData.applyAllBranchLongBonus("native_borya", var11);
                     long var15 = var7 + Math.max(1L, var13);
                     var4.boryaaddon$setProzhito(var15);
                     var3.setDirty();
                     var7 = var15;
                  }
               }

               lastServerProgressGameTime = var17;
               lastObservedProzhito = var7;
               if (var0.isDedicatedServer()) {
                  if (!MineProgress.первоеКопаниеМожно()) {
                     long var18 = System.currentTimeMillis();
                     if (firstDigWaitStartedMs < 0L) {
                        firstDigWaitStartedMs = var18;
                     } else if (var18 - firstDigWaitStartedMs >= 8000L) {
                        MineProgress.первоеКопаниеБыло();
                        firstDigWaitStartedMs = -1L;
                     }
                  } else {
                     firstDigWaitStartedMs = -1L;
                  }
               }

               int var19 = BoryaProgress.заработано();
               int var10 = MineProgress.уровень();
               int var20 = FightProgress.уровень();
               boolean var12 = lastObservedBoryaEarned >= 0 && var19 != lastObservedBoryaEarned
                  || lastObservedMineLevel >= 0 && var10 != lastObservedMineLevel
                  || lastObservedFightLevel >= 0 && var20 != lastObservedFightLevel;
               lastObservedBoryaEarned = var19;
               lastObservedMineLevel = var10;
               lastObservedFightLevel = var20;
               if (var12) {
                  lastSyncedWorldSkillsKey = "";
                  LAST_SYNCED_KEY_BY_PLAYER.clear();
                  tickWorldSkillsSync(var0, true);
               }
            }
         }
      }
   }

   private static boolean shouldReceiveWorldSkillsSync(ServerPlayer var0, MinecraftServer var1) {
      if (var0 == null || var1 == null || var0.hasDisconnected()) {
         return false;
      } else {
         return !ServerPlayNetworking.canSend(var0, BoryaPetNetwork.WorldSkillsSyncPayload.TYPE)
            ? false
            : var1.isDedicatedServer() || !var1.isSingleplayer() || var1.isPublished() || var1.getPlayerList().getPlayerCount() > 1;
      }
   }

   public static void forceSendWorldSkillsTo(ServerPlayer var0, MinecraftServer var1) {
      if (var0 != null && var1 != null && !var0.hasDisconnected()) {
         try {
            if (!ServerPlayNetworking.canSend(var0, BoryaPetNetwork.WorldSkillsSyncPayload.TYPE)) {
               return;
            }

            if (var1.overworld() != null && hasAnyBorya(var1)) {
               BoryaProgress.боряЕсть(var1.overworld());
            }

            WorldSkills var2 = WorldSkills.get();
            if (var2 == null) {
               return;
            }

            CompoundTag var3 = var2.save(new CompoundTag(), var1.registryAccess());
            ServerPlayNetworking.send(var0, new BoryaPetNetwork.WorldSkillsSyncPayload(var3));
            LAST_SYNCED_KEY_BY_PLAYER.put(var0.getUUID(), var3.toString());
         } catch (Throwable var4) {
            warnSync("forceSendWorldSkillsTo", var4);
         }
      }
   }

   public static void sendWorldSkillsTo(ServerPlayer var0, MinecraftServer var1) {
      if (var0 != null && var1 != null) {
         try {
            if (!shouldReceiveWorldSkillsSync(var0, var1)) {
               return;
            }

            if (var1.overworld() != null && hasAnyBorya(var1)) {
               BoryaProgress.боряЕсть(var1.overworld());
            }

            WorldSkills var2 = WorldSkills.get();
            if (var2 == null) {
               return;
            }

            CompoundTag var3 = var2.save(new CompoundTag(), var1.registryAccess());
            ServerPlayNetworking.send(var0, new BoryaPetNetwork.WorldSkillsSyncPayload(var3));
            LAST_SYNCED_KEY_BY_PLAYER.put(var0.getUUID(), var3.toString());
         } catch (Throwable var4) {
            warnSync("sendWorldSkillsTo", var4);
         }
      }
   }

   private static void flushPendingMap(MinecraftServer var0, Map<UUID, Long> var1, long var2) {
      if (!var1.isEmpty()) {
         Iterator var4 = var1.entrySet().iterator();

         while (var4.hasNext()) {
            Entry var5 = (Entry)var4.next();
            if (var2 >= (Long)var5.getValue()) {
               var4.remove();
               ServerPlayer var6 = var0.getPlayerList().getPlayer((UUID)var5.getKey());
               if (var6 != null && !var6.hasDisconnected()) {
                  sendWorldSkillsTo(var6, var0);

                  try {
                     AddonSkillsData var7 = AddonSkillsData.get(var0);
                     if (var7 != null) {
                        AddonNetworking.syncTo(var6, var7);
                     }
                  } catch (Throwable var8) {
                     warnSync("flushPendingMap.addon", var8);
                  }
               }
            }
         }
      }
   }

   public static void tickWorldSkillsSync(MinecraftServer var0) {
      tickWorldSkillsSync(var0, false);
   }

   public static void tickWorldSkillsSync(MinecraftServer var0, boolean var1) {
      if (var0 != null) {
         ServerLevel var2 = var0.overworld();
         if (var2 != null) {
            long var3 = var2.getGameTime();
            flushPendingMap(var0, PENDING_DELAYED_SKILL_SYNC, var3);
            flushPendingMap(var0, PENDING_SECOND_SKILL_SYNC, var3);
         }

         if (var1 || ++worldSkillsSyncTickCounter % 20 == 0) {
            try {
               ArrayList var18 = new ArrayList();

               for (ServerPlayer var5 : var0.getPlayerList().getPlayers()) {
                  if (shouldReceiveWorldSkillsSync(var5, var0)) {
                     var18.add(var5);
                  }
               }

               if (var18.isEmpty()) {
                  return;
               }

               WorldSkills var19 = WorldSkills.get();
               if (var19 == null) {
                  return;
               }

               CompoundTag var20 = var19.save(new CompoundTag(), var0.registryAccess());
               String var6 = var20.toString();
               int var7 = var18.size();
               boolean var8 = var7 != lastSyncedPlayerCount;
               boolean var9 = var1 || var8 || !var6.equals(lastSyncedWorldSkillsKey);
               lastSyncedWorldSkillsKey = var6;
               lastSyncedPlayerCount = var7;
               BoryaPetNetwork.WorldSkillsSyncPayload var10 = null;

               for (ServerPlayer var12 : var18) {
                  UUID var13 = var12.getUUID();
                  String var14 = LAST_SYNCED_KEY_BY_PLAYER.get(var13);
                  if (var9 || !var6.equals(var14)) {
                     if (var10 == null) {
                        var10 = new BoryaPetNetwork.WorldSkillsSyncPayload(var20);
                     }

                     ServerPlayNetworking.send(var12, var10);
                     LAST_SYNCED_KEY_BY_PLAYER.put(var13, var6);
                     if (var1 || var14 == null) {
                        try {
                           AddonSkillsData var15 = AddonSkillsData.get(var0);
                           if (var15 != null) {
                              AddonNetworking.syncTo(var12, var15);
                           }
                        } catch (Throwable var16) {
                           warnSync("tickWorldSkillsSync.addon", var16);
                        }
                     }
                  }
               }
            } catch (Throwable var17) {
               warnSync("tickWorldSkillsSync", var17);
            }
         }
      }
   }

   public record BetaChoicePayload(boolean enableBeta) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.BetaChoicePayload> TYPE = new Type(BoryaAddonMod.id("borya_beta_choice"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.BetaChoicePayload> CODEC = StreamCodec.of(
         (var0, var1) -> var0.writeBoolean(var1.enableBeta), var0 -> new BoryaPetNetwork.BetaChoicePayload(var0.readBoolean())
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record BetaPromptPayload() implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.BetaPromptPayload> TYPE = new Type(BoryaAddonMod.id("borya_beta_prompt"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.BetaPromptPayload> CODEC = StreamCodec.of(
         (var0, var1) -> {}, var0 -> new BoryaPetNetwork.BetaPromptPayload()
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record CareOfferPayload(int boryaId, int reason, String title, String subtitle, int durationTicks) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.CareOfferPayload> TYPE = new Type(BoryaAddonMod.id("borya_care_offer"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.CareOfferPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeVarInt(var1.reason);
         var0.writeUtf(var1.title != null ? var1.title : "");
         var0.writeUtf(var1.subtitle != null ? var1.subtitle : "");
         var0.writeVarInt(var1.durationTicks);
      }, var0 -> new BoryaPetNetwork.CareOfferPayload(var0.readVarInt(), var0.readVarInt(), var0.readUtf(), var0.readUtf(), var0.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record CareResponsePayload(int boryaId, boolean accepted) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.CareResponsePayload> TYPE = new Type(BoryaAddonMod.id("borya_care_response"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.CareResponsePayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeBoolean(var1.accepted);
      }, var0 -> new BoryaPetNetwork.CareResponsePayload(var0.readVarInt(), var0.readBoolean()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record DiaryRequestPayload() implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.DiaryRequestPayload> TYPE = new Type(BoryaAddonMod.id("borya_diary_req"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.DiaryRequestPayload> CODEC = StreamCodec.of(
         (var0, var1) -> {}, var0 -> new BoryaPetNetwork.DiaryRequestPayload()
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record DiarySyncPayload(
      boolean betaEnabled,
      boolean openScreen,
      long worldDay,
      long firstMeetDay,
      int totalPets,
      int totalGifts,
      int mobsDefeated,
      int diamondsFound,
      List<String> unlockedIds,
      List<Long> unlockedDays,
      List<String> likedItems,
      List<String> dislikedItems
   ) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.DiarySyncPayload> TYPE = new Type(BoryaAddonMod.id("borya_diary_sync"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.DiarySyncPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeBoolean(var1.betaEnabled);
         var0.writeBoolean(var1.openScreen);
         var0.writeVarLong(var1.worldDay);
         var0.writeVarLong(var1.firstMeetDay);
         var0.writeVarInt(var1.totalPets);
         var0.writeVarInt(var1.totalGifts);
         var0.writeVarInt(var1.mobsDefeated);
         var0.writeVarInt(var1.diamondsFound);
         int var2 = Math.min(Math.min(var1.unlockedIds.size(), var1.unlockedDays.size()), 64);
         var0.writeVarInt(var2);

         for (int var3 = 0; var3 < var2; var3++) {
            var0.writeUtf(var1.unlockedIds.get(var3));
            var0.writeVarLong(var1.unlockedDays.get(var3));
         }

         int var6 = Math.min(var1.likedItems.size(), 32);
         var0.writeVarInt(var6);

         for (int var4 = 0; var4 < var6; var4++) {
            var0.writeUtf(var1.likedItems.get(var4));
         }

         int var7 = Math.min(var1.dislikedItems.size(), 32);
         var0.writeVarInt(var7);

         for (int var5 = 0; var5 < var7; var5++) {
            var0.writeUtf(var1.dislikedItems.get(var5));
         }
      }, var0 -> {
         boolean var1 = var0.readBoolean();
         boolean var2 = var0.readBoolean();
         long var3 = var0.readVarLong();
         long var5 = var0.readVarLong();
         int var7 = var0.readVarInt();
         int var8 = var0.readVarInt();
         int var9 = var0.readVarInt();
         int var10 = var0.readVarInt();
         int var11 = Math.max(0, Math.min(var0.readVarInt(), 64));
         ArrayList var12 = new ArrayList(var11);
         ArrayList var13 = new ArrayList(var11);

         for (int var14 = 0; var14 < var11; var14++) {
            var12.add(var0.readUtf());
            var13.add(var0.readVarLong());
         }

         int var19 = Math.max(0, Math.min(var0.readVarInt(), 32));
         ArrayList var15 = new ArrayList(var19);

         for (int var16 = 0; var16 < var19; var16++) {
            var15.add(var0.readUtf());
         }

         int var20 = Math.max(0, Math.min(var0.readVarInt(), 32));
         ArrayList var17 = new ArrayList(var20);

         for (int var18 = 0; var18 < var20; var18++) {
            var17.add(var0.readUtf());
         }

         return new BoryaPetNetwork.DiarySyncPayload(var1, var2, var3, var5, var7, var8, var9, var10, var12, var13, var15, var17);
      });

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record EmotePayload(int boryaId, int emoteId, int durationTicks) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.EmotePayload> TYPE = new Type(BoryaAddonMod.id("borya_emote_anim"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.EmotePayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeVarInt(var1.emoteId);
         var0.writeVarInt(var1.durationTicks);
      }, var0 -> new BoryaPetNetwork.EmotePayload(var0.readVarInt(), var0.readVarInt(), var0.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record FurColorPayload(int boryaId, int furColor) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.FurColorPayload> TYPE = new Type(BoryaAddonMod.id("borya_fur_color"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.FurColorPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeVarInt(var1.furColor);
      }, var0 -> new BoryaPetNetwork.FurColorPayload(var0.readVarInt(), var0.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record LockedChestsSyncPayload(String dimId, List<Long> positions) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.LockedChestsSyncPayload> TYPE = new Type(BoryaAddonMod.id("borya_locked_chests"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.LockedChestsSyncPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeUtf(var1.dimId != null ? var1.dimId : "");
         int var2 = var1.positions != null ? Math.min(var1.positions.size(), 4096) : 0;
         var0.writeVarInt(var2);

         for (int var3 = 0; var3 < var2; var3++) {
            var0.writeLong(var1.positions.get(var3));
         }
      }, var0 -> {
         String var1 = var0.readUtf();
         int var2 = Math.max(0, Math.min(var0.readVarInt(), 4096));
         ArrayList var3 = new ArrayList(var2);

         for (int var4 = 0; var4 < var2; var4++) {
            var3.add(var0.readLong());
         }

         return new BoryaPetNetwork.LockedChestsSyncPayload(var1, var3);
      });

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record OutfitSyncPayload(int outfitMask, boolean openScreen) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.OutfitSyncPayload> TYPE = new Type(BoryaAddonMod.id("borya_outfit_sync"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.OutfitSyncPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.outfitMask & 65535);
         var0.writeBoolean(var1.openScreen);
      }, var0 -> new BoryaPetNetwork.OutfitSyncPayload(var0.readVarInt() & 65535, var0.readBoolean()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record PetCancelPayload(int boryaId) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.PetCancelPayload> TYPE = new Type(BoryaAddonMod.id("borya_pet_cancel"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.PetCancelPayload> CODEC = StreamCodec.of(
         (var0, var1) -> var0.writeVarInt(var1.boryaId), var0 -> new BoryaPetNetwork.PetCancelPayload(var0.readVarInt())
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record PetScenePayload(int boryaId, UUID playerUuid, boolean active, int durationTicks) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.PetScenePayload> TYPE = new Type(BoryaAddonMod.id("borya_pet_scene"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.PetScenePayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeUUID(var1.playerUuid);
         var0.writeBoolean(var1.active);
         var0.writeVarInt(var1.durationTicks);
      }, var0 -> new BoryaPetNetwork.PetScenePayload(var0.readVarInt(), var0.readUUID(), var0.readBoolean(), var0.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record SetOutfitPayload(int outfitMask) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.SetOutfitPayload> TYPE = new Type(BoryaAddonMod.id("borya_set_outfit"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.SetOutfitPayload> CODEC = StreamCodec.of(
         (var0, var1) -> var0.writeVarInt(var1.outfitMask & 65535), var0 -> new BoryaPetNetwork.SetOutfitPayload(var0.readVarInt() & 65535)
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record SocialScenePayload(int boryaId, UUID playerUuid, int sceneType, boolean active, int durationTicks, float playerYaw) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.SocialScenePayload> TYPE = new Type(BoryaAddonMod.id("borya_social_scene"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.SocialScenePayload> CODEC = StreamCodec.of(
         (var0, var1) -> {
            var0.writeVarInt(var1.boryaId);
            var0.writeUUID(var1.playerUuid);
            var0.writeVarInt(var1.sceneType);
            var0.writeBoolean(var1.active);
            var0.writeVarInt(var1.durationTicks);
            var0.writeFloat(var1.playerYaw);
         },
         var0 -> new BoryaPetNetwork.SocialScenePayload(
            var0.readVarInt(), var0.readUUID(), var0.readVarInt(), var0.readBoolean(), var0.readVarInt(), var0.readFloat()
         )
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record ToggleNoTeleportPayload() implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.ToggleNoTeleportPayload> TYPE = new Type(BoryaAddonMod.id("borya_toggle_no_tp"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.ToggleNoTeleportPayload> CODEC = StreamCodec.of(
         (var0, var1) -> {}, var0 -> new BoryaPetNetwork.ToggleNoTeleportPayload()
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record TouchActionPayload(int boryaId, int action, int param) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.TouchActionPayload> TYPE = new Type(BoryaAddonMod.id("borya_touch_action"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.TouchActionPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeVarInt(var1.boryaId);
         var0.writeVarInt(var1.action);
         var0.writeVarInt(var1.param);
      }, var0 -> new BoryaPetNetwork.TouchActionPayload(var0.readVarInt(), var0.readVarInt(), var0.readVarInt()));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record WorldSkillBuyPayload(String branch, String node) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.WorldSkillBuyPayload> TYPE = new Type(BoryaAddonMod.id("world_skill_buy"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.WorldSkillBuyPayload> CODEC = StreamCodec.of((var0, var1) -> {
         var0.writeUtf(var1.branch != null ? var1.branch : "", 32);
         var0.writeUtf(var1.node != null ? var1.node : "", 64);
      }, var0 -> new BoryaPetNetwork.WorldSkillBuyPayload(var0.readUtf(32), var0.readUtf(64)));

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record WorldSkillsSyncPayload(CompoundTag nbt) implements CustomPacketPayload {
      public static final Type<BoryaPetNetwork.WorldSkillsSyncPayload> TYPE = new Type(BoryaAddonMod.id("world_skills_sync"));
      public static final StreamCodec<FriendlyByteBuf, BoryaPetNetwork.WorldSkillsSyncPayload> CODEC = StreamCodec.of(
         (var0, var1) -> var0.writeNbt(var1.nbt != null ? var1.nbt : new CompoundTag()), var0 -> {
            CompoundTag var1 = var0.readNbt();
            return new BoryaPetNetwork.WorldSkillsSyncPayload(var1 != null ? var1 : new CompoundTag());
         }
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
