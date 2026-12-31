package com.boryaaddon.ai;

import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.skills.BoryaProgress;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.server.MinecraftServer;

public final class BoryaMultiplayerHelper {
   public static final String OWNER_TAG_PREFIX = "borya_owner:";
   public static final String FUR_TAG_PREFIX = "borya_fur:";
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> PENDING_JOIN_CHECKS = new ConcurrentHashMap<>();
   private static final Map<String, Long> BAG_DENY_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_BROADCAST_FUR = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> LAST_SAFE_GROUND = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> VOID_RESCUE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> VOID_RESCUE_SPEAK_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<String, Integer> LAST_GIFT_ROTATION = new ConcurrentHashMap<>();

   private BoryaMultiplayerHelper() {
   }

   public static void clearAll() {
      PENDING_JOIN_CHECKS.clear();
      BAG_DENY_COOLDOWN.clear();
      LAST_BROADCAST_FUR.clear();
      LAST_SAFE_GROUND.clear();
      VOID_RESCUE_COOLDOWN.clear();
      VOID_RESCUE_SPEAK_COOLDOWN.clear();
      BoryaMultiplayerData.clearOnServerStop();
   }

   public static boolean isSharedSingleMode(MinecraftServer var0) {
      BoryaMultiplayerData var1 = var0 != null ? BoryaMultiplayerData.get(var0) : BoryaMultiplayerData.getActive();
      return var1 != null && var1.isSharedSingleMode();
   }

   public static boolean isSharedSingleModeActive() {
      BoryaMultiplayerData var0 = BoryaMultiplayerData.getActive();
      return var0 != null && var0.isSharedSingleMode();
   }

   public static void onPlayerJoin(ServerPlayer var0, MinecraftServer var1) {
      if (var0 != null && var1 != null) {
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var1);
         if (var2 != null) {
            var2.getOrCreateProfile(var0.getUUID(), var0.getName().getString());
         }

         BoryaCoopSocialHelper.checkDiscoverCoopBranch(var1);

         try {
            AddonSkillsData var3 = AddonSkillsData.get(var1);
            if (var3 != null) {
               AddonNetworking.syncTo(var0, var3);
            }
         } catch (Throwable var5) {
         }

         syncAllFurColorsTo(var0, var1);
         if (var2 == null || !var2.isPlayerDisabled(var0.getUUID())) {
            long var6 = var1.overworld() != null ? var1.overworld().getGameTime() : 0L;
            PENDING_JOIN_CHECKS.put(var0.getUUID(), var6 + 50L);
         }
      }
   }

   private static int getLockedFurTag(BoryaEntity var0) {
      if (var0 == null) {
         return -1;
      }

      for (String var2 : var0.getTags()) {
         if (var2 != null && var2.startsWith("borya_fur:")) {
            try {
               int var3 = Integer.parseInt(var2.substring("borya_fur:".length()));
               if (var3 >= 0 && var3 < BoryaMultiplayerData.FUR_COLOR_NAMES.length) {
                  return var3;
               }
            } catch (NumberFormatException var4) {
            }
         }
      }

      return -1;
   }

   private static boolean hasOtherLiveBorya(BoryaEntity var0, MinecraftServer var1) {
      if (var1 != null) {
         for (BoryaEntity var7 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var7 != var0 && var7.isAlive() && !var7.isRemoved() && !var7.погиб()) {
               return true;
            }
         }

         return false;
      } else {
         if (var0 != null && var0.level() instanceof ServerLevel var2) {
            for (BoryaEntity var4 : CoreBugFixHooks.getLiveBoryasInLevel(var2)) {
               if (var4 != var0 && var4.isAlive() && !var4.isRemoved() && !var4.погиб()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static int resolveFurColor(BoryaEntity var0, MinecraftServer var1) {
      if (var0 == null) {
         return 0;
      }

      BoryaMultiplayerData.Profile var2 = getProfile(var0, var1);
      if (var2 != null) {
         return var2.furColor;
      }

      int var3 = getLockedFurTag(var0);
      if (var3 >= 0) {
         return var3;
      }

      BoryaMultiplayerData var4 = var1 != null ? BoryaMultiplayerData.get(var1) : BoryaMultiplayerData.getActive();
      boolean var5 = false;
      boolean var6 = false;
      if (var4 != null) {
         for (BoryaMultiplayerData.Profile var8 : var4.allProfiles()) {
            if (var8 != null) {
               if (var8.boryaUuid != null && !var8.boryaUuid.equals(var0.getUUID())) {
                  var5 = true;
               }

               if (var8.furColor == 0 && var8.boryaUuid == null) {
                  var6 = true;
               }
            }
         }
      }

      if (var5 || hasOtherLiveBorya(var0, var1) && !var6) {
         HashSet var12 = new HashSet();
         if (var4 != null) {
            for (BoryaMultiplayerData.Profile var9 : var4.allProfiles()) {
               var12.add(var9.furColor);
            }
         }

         if (var0.level() instanceof ServerLevel var14) {
            for (BoryaEntity var10 : CoreBugFixHooks.getLiveBoryasInLevel(var14)) {
               if (var10 != var0 && var10.isAlive()) {
                  int var11 = getLockedFurTag(var10);
                  if (var11 >= 0) {
                     var12.add(var11);
                  }
               }
            }
         }

         int var15 = BoryaMultiplayerData.pickDistinctColoredFur(var12);
         var0.addTag("borya_fur:" + var15);
         return var15;
      } else {
         return 0;
      }
   }

   private static void syncAllFurColorsTo(ServerPlayer var0, MinecraftServer var1) {
      if (var0 != null && var1 != null) {
         for (BoryaEntity var3 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var3 != null && var3.isAlive()) {
               BoryaPetNetwork.sendFurColorTo(var0, var3.getId(), resolveFurColor(var3, var1));
            }
         }
      }
   }

   public static void onServerTick(MinecraftServer var0) {
      if (var0 != null && var0.overworld() != null) {
         long var1 = var0.overworld().getGameTime();
         if (!PENDING_JOIN_CHECKS.isEmpty()) {
            Iterator var3 = PENDING_JOIN_CHECKS.entrySet().iterator();

            while (var3.hasNext()) {
               Entry var4 = (Entry)var3.next();
               if (var1 >= (Long)var4.getValue()) {
                  var3.remove();
                  ServerPlayer var5 = var0.getPlayerList().getPlayer((UUID)var4.getKey());
                  if (var5 != null && var5.isAlive() && !var5.hasDisconnected()) {
                     ensurePlayerHasPersonalBorya(var0, var5);
                  }
               }
            }
         }

         if (var1 % 100L == 20L) {
            BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var0);
            if (var6 != null && (var6.profileCount() >= 2 || var0.getPlayerList().getPlayerCount() >= 2)) {
               refreshMultiplayerNameplates(var0, var6);
            }
         }

         if (var1 % 40L == 15L) {
            deduplicateSameOwnerBoryas(var0);
         }

         BoryaSocialChatHelper.onServerTick(var0, var1);
         BoryaCoopSocialHelper.onServerTick(var0, var1);
      }
   }

   public static void onBoryaTrueDeath(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var1.getServer() != null) {
         UUID var2 = getOwnerUuid(var0);
         if (var2 != null) {
            BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var1.getServer());
            if (var3 != null) {
               BoryaMultiplayerData.Profile var4 = var3.getByOwner(var2);
               if (var4 != null && var0.getUUID().equals(var4.boryaUuid)) {
                  for (BoryaEntity var6 : CoreBugFixHooks.getAllLiveBoryas()) {
                     if (var6 != var0 && var6.isAlive() && !var6.isRemoved() && var2.equals(getOwnerUuidFromTag(var6))) {
                        var3.bindBorya(var2, var4.ownerName, var6.getUUID());
                        return;
                     }
                  }

                  var4.boryaUuid = null;
                  var3.setDirty();
               }
            }
         }
      }
   }

   private static void deduplicateSameOwnerBoryas(MinecraftServer var0) {
      if (var0 != null && CoreBugFixHooks.getLiveBoryaCount() >= 2) {
         BoryaMultiplayerData var1 = BoryaMultiplayerData.get(var0);
         HashMap var2 = new HashMap();

         for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
            UUID var5 = getOwnerUuidFromTag(var4);
            if (var5 != null) {
               var2.computeIfAbsent(var5, var0x -> new ArrayList<>()).add(var4);
            }
         }

         for (Entry var17 : var2.entrySet()) {
            List var18 = (List)var17.getValue();
            if (var18.size() >= 2) {
               UUID var6 = (UUID)var17.getKey();
               BoryaMultiplayerData.Profile var7 = var1 != null ? var1.getByOwner(var6) : null;
               UUID var8 = var7 != null ? var7.boryaUuid : null;
               BoryaEntity var9 = (BoryaEntity)var18.get(0);
               int var10 = scoreBoryaKeepPriority(var9, var8);

               for (int var11 = 1; var11 < var18.size(); var11++) {
                  BoryaEntity var12 = (BoryaEntity)var18.get(var11);
                  int var13 = scoreBoryaKeepPriority(var12, var8);
                  if (var13 > var10) {
                     var9 = var12;
                     var10 = var13;
                  }
               }

               for (BoryaEntity var21 : var18) {
                  if (var21 != var9 && !var21.isRemoved()) {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var21);
                     ElytraFlightHelper.forceLandIfFlying(var21);
                     AddonBoryaState.Data var23 = AddonBoryaState.of(var21);
                     if (var23 != null) {
                        if (var23.rescuedItems != null && !var23.rescuedItems.isEmpty()) {
                           for (ItemStack var15 : var23.rescuedItems) {
                              if (var15 != null && !var15.isEmpty()) {
                                 AddonBoryaState.stowOrDrop(var9, var15.copy());
                              }
                           }

                           var23.rescuedItems.clear();
                        }

                        if (var23.targetedMineCollected != null && !var23.targetedMineCollected.isEmpty()) {
                           for (ItemStack var25 : var23.targetedMineCollected) {
                              if (var25 != null && !var25.isEmpty()) {
                                 AddonBoryaState.stowOrDrop(var9, var25.copy());
                              }
                           }

                           var23.targetedMineCollected.clear();
                        }
                     }

                     transferAllItemsSafely(var21, var9);
                     var21.discard();
                  }
               }

               var9.getTags().removeIf(var0x -> var0x != null && var0x.startsWith("borya_fur:"));
               if (var1 != null && var7 != null) {
                  var1.bindBorya(var6, var7.ownerName, var9.getUUID());
               }

               if (var9.level() instanceof ServerLevel var20) {
                  BoryaPetNetwork.broadcastFurColor(var20, var9.getId(), resolveFurColor(var9, var0));
               }
            }
         }
      }
   }

   private static int scoreBoryaKeepPriority(BoryaEntity var0, UUID var1) {
      int var2 = 0;

      try {
         Container var3 = var0.bag();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
               ItemStack var5 = var3.getItem(var4);
               if (!var5.isEmpty()) {
                  var2 += 10 + var5.getCount();
               }
            }
         }
      } catch (Throwable var9) {
      }

      for (EquipmentSlot var6 : EquipmentSlot.values()) {
         try {
            if (!var0.getItemBySlot(var6).isEmpty()) {
               var2 += 50;
            }
         } catch (Throwable var8) {
         }
      }

      int var11 = var2 * 100;
      if (var1 != null && var1.equals(var0.getUUID())) {
         var11 += 50;
      }

      if (!var0.погиб()) {
         var11 += 20;
      }

      return var11 + Math.min(19, var0.tickCount / 200);
   }

   private static void transferAllItemsSafely(BoryaEntity var0, BoryaEntity var1) {
      if (var0 != null && var1 != null && var1.level() instanceof ServerLevel var2) {
         try {
            Container var11 = var0.bag();
            if (var11 != null) {
               for (int var4 = 0; var4 < var11.getContainerSize(); var4++) {
                  ItemStack var5 = var11.getItem(var4);
                  if (!var5.isEmpty()) {
                     var11.setItem(var4, ItemStack.EMPTY);
                     ItemStack var6 = var1.stow(var5.copy());
                     if (!var6.isEmpty()) {
                        var2.addFreshEntity(new ItemEntity(var2, var1.getX(), var1.getY() + 0.3, var1.getZ(), var6));
                     }
                  }
               }
            }
         } catch (Throwable var10) {
         }

         for (EquipmentSlot var15 : EquipmentSlot.values()) {
            try {
               ItemStack var7 = var0.getItemBySlot(var15);
               if (!var7.isEmpty()) {
                  var0.setItemSlot(var15, ItemStack.EMPTY);
                  if (var1.getItemBySlot(var15).isEmpty()) {
                     var1.setItemSlot(var15, var7.copy());
                  } else {
                     ItemStack var8 = var1.stow(var7.copy());
                     if (!var8.isEmpty()) {
                        var2.addFreshEntity(new ItemEntity(var2, var1.getX(), var1.getY() + 0.3, var1.getZ(), var8));
                     }
                  }
               }
            } catch (Throwable var9) {
            }
         }
      }
   }

   public static void tickBorya(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб()) {
         long var2 = var1.getGameTime();
         boolean var4 = var0.tickCount <= 3;
         if (var4 || (var2 + var0.getId()) % 40L == 0L) {
            UUID var5 = getOwnerUuidFromTag(var0);
            if (var5 != null) {
               BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var1.getServer());
               if (var6 != null) {
                  BoryaMultiplayerData.Profile var7 = var6.getByOwner(var5);
                  if (var7 == null || !var0.getUUID().equals(var7.boryaUuid)) {
                     ServerPlayer var8 = var1.getServer().getPlayerList().getPlayer(var5);
                     String var9 = var8 != null ? var8.getName().getString() : (var7 != null ? var7.ownerName : "Игрок");
                     var6.bindBorya(var5, var9, var0.getUUID());
                  }
               }
            }

            int var10 = resolveFurColor(var0, var1.getServer());
            Integer var11 = LAST_BROADCAST_FUR.get(var0.getUUID());
            if (var4 || var11 == null || var11 != var10 || (var2 + var0.getId()) % 400L == 0L) {
               LAST_BROADCAST_FUR.put(var0.getUUID(), var10);
               BoryaPetNetwork.broadcastFurColor(var1, var0.getId(), var10);
            }
         }
      }
   }

   public static BoryaEntity ensurePlayerHasPersonalBorya(MinecraftServer var0, ServerPlayer var1) {
      if (var0 != null && var1 != null && var1.isAlive()) {
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
         if (var2 == null) {
            return null;
         }

         String var3 = var1.getName().getString();
         BoryaMultiplayerData.Profile var4 = var2.getOrCreateProfile(var1.getUUID(), var3);
         if (var2.isPlayerDisabled(var1.getUUID())) {
            return null;
         }

         if (var2.isSharedSingleMode()) {
            for (BoryaEntity var6 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var6 != null && var6.isAlive() && !var6.isRemoved() && !var6.погиб()) {
                  return var6;
               }
            }
         }

         BoryaEntity var11 = findOwnedBoryaAcrossServer(var0, var1.getUUID());
         if (var11 != null) {
            bindEntityToOwner(var11, var1.getUUID(), var3, var2, isMultiplayerWorld(var0, var2));
            return var11;
         }

         ServerLevel var12 = var1.level();
         BoryaEntity var7 = findNearestUnownedBorya(var12, var1, 96.0);
         if (var7 == null) {
            for (ServerLevel var9 : var0.getAllLevels()) {
               var7 = findAnyUnownedBoryaInLevel(var9);
               if (var7 != null) {
                  break;
               }
            }
         }

         if (var7 != null) {
            boolean var13 = false;
            if (var4.furColor != 0) {
               for (BoryaMultiplayerData.Profile var10 : var2.allProfiles()) {
                  if (var10 != null && var10.furColor == 0 && var10.boryaUuid == null && !var10.ownerUuid.equals(var1.getUUID())) {
                     var13 = true;
                     break;
                  }
               }
            }

            if (!var13) {
               bindEntityToOwner(var7, var1.getUUID(), var3, var2, isMultiplayerWorld(var0, var2));
               return var7;
            }
         }

         if (var4.boryaUuid != null) {
            return null;
         }

         if (!var0.isDedicatedServer() && var0.getPlayerList().getPlayerCount() <= 1 && var2.profileCount() <= 1) {
            if (var0.overworld().getGameTime() < 600L) {
               PENDING_JOIN_CHECKS.put(var1.getUUID(), var0.overworld().getGameTime() + 60L);
            }

            return null;
         } else {
            boolean var14 = hasAnyLiveBoryaOnServer(var0);
            if (!var14 && var0.overworld().getGameTime() < 240L) {
               PENDING_JOIN_CHECKS.put(var1.getUUID(), var0.overworld().getGameTime() + 80L);
               return null;
            } else {
               return spawnPersonalBorya(var12, var1, var4, var2, isMultiplayerWorld(var0, var2));
            }
         }
      } else {
         return null;
      }
   }

   private static BoryaEntity spawnPersonalBorya(ServerLevel var0, ServerPlayer var1, BoryaMultiplayerData.Profile var2, BoryaMultiplayerData var3, boolean var4) {
      try {
         BoryaEntity var5 = (BoryaEntity)ModEntities.BORYA.create(var0, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
         if (var5 == null) {
            return null;
         }

         Vec3 var6 = findSafeSpotNearPlayer(var0, var1);
         var5.snapTo(var6.x, var6.y, var6.z, var1.getYRot() + 180.0F, 0.0F);
         var5.setPersistenceRequired();
         if (!var0.addFreshEntity(var5)) {
            return null;
         }

         bindEntityToOwner(var5, var1.getUUID(), var1.getName().getString(), var3, var4);
         if (var0.getServer() != null && var0.getServer().overworld() != null) {
            BoryaProgress.боряЕсть(var0.getServer().overworld());
         }

         var0.sendParticles(ParticleTypes.HEART, var5.getX(), var5.getY() + 1.2, var5.getZ(), 10, 0.45, 0.35, 0.45, 0.04);
         var0.playSound(null, var5.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.85F, 1.08F);
         BoryaReactionAnimHelper.playEmote(var5, var0, 6, 60);
         AddonSpeech.speakExact(
            var5,
            "Мяу, привет, "
               + var2.ownerName
               + "! Я твой личный Боря! По характеру я "
               + var2.personalityName()
               + ", обожаю "
               + var2.foodDisplayNom()
               + " и "
               + var2.hobbyName()
               + "!",
            "радость",
            9,
            null,
            var1.getEyePosition()
         );
         return var5;
      } catch (Throwable var7) {
         return null;
      }
   }

   private static boolean isMultiplayerWorld(MinecraftServer var0, BoryaMultiplayerData var1) {
      return var0 != null && var0.getPlayerList().getPlayerCount() >= 2 ? true : var1 != null && var1.profileCount() >= 2;
   }

   public static String getDisplayNick(BoryaEntity var0, MinecraftServer var1) {
      BoryaMultiplayerData.Profile var2 = getProfile(var0, var1);
      return var2 != null ? var2.displayNick() : "Боря";
   }

   public static void applyNameplateFor(BoryaEntity var0, MinecraftServer var1, BoryaMultiplayerData var2) {
      if (var0 != null) {
         BoryaMultiplayerData.Profile var3 = getProfile(var0, var1);
         if (var3 != null) {
            String var4 = var3.displayNick();
            boolean var5 = isMultiplayerWorld(var1, var2) && (var2 == null || !var2.isSharedSingleMode());
            if (var5 || var3.customNick != null && !var3.customNick.isBlank()) {
               String var8 = var5 ? var4 + " (" + var3.ownerName + ")" : var4;
               Component var7 = var0.getCustomName();
               if (var7 == null || !var8.equals(var7.getString())) {
                  var0.setCustomName(Component.literal(var8));
                  var0.setCustomNameVisible(false);
               }
            } else {
               if (var2 != null && var2.isSharedSingleMode()) {
                  Component var6 = var0.getCustomName();
                  if (var6 != null && var6.getString().startsWith(var4 + " (")) {
                     var0.setCustomName(Component.literal(var4));
                     var0.setCustomNameVisible(false);
                  }
               }
            }
         }
      }
   }

   private static void refreshMultiplayerNameplates(MinecraftServer var0, BoryaMultiplayerData var1) {
      for (BoryaEntity var3 : CoreBugFixHooks.getAllLiveBoryas()) {
         applyNameplateFor(var3, var0, var1);
      }
   }

   public static void bindEntityToOwner(BoryaEntity var0, UUID var1, String var2, BoryaMultiplayerData var3, boolean var4) {
      if (var0 != null && var1 != null) {
         String var5 = "borya_owner:" + var1;
         if (!var0.getTags().contains(var5)) {
            var0.getTags().removeIf(var0x -> var0x != null && var0x.startsWith("borya_owner:"));
            var0.addTag(var5);
         }

         var0.getTags().removeIf(var0x -> var0x != null && var0x.startsWith("borya_fur:"));
         CoreBugFixHooks.registerLiveBorya(var0);
         if (var3 != null) {
            var3.bindBorya(var1, var2, var0.getUUID());
         }

         if (var0.level() instanceof ServerLevel var6) {
            MinecraftServer var10 = var6.getServer();
            BoryaPetNetwork.broadcastFurColor(var6, var0.getId(), resolveFurColor(var0, var10));
            applyNameplateFor(var0, var10, var3);
            if (var10 != null) {
               try {
                  if (var10.overworld() != null) {
                     BoryaProgress.боряЕсть(var10.overworld());
                  }

                  BoryaPetNetwork.tickWorldSkillsSync(var10, true);
               } catch (Throwable var9) {
               }
            }
         }
      }
   }

   public static UUID getOwnerUuidFromTag(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      for (String var2 : var0.getTags()) {
         if (var2 != null && var2.startsWith("borya_owner:")) {
            try {
               return UUID.fromString(var2.substring("borya_owner:".length()));
            } catch (IllegalArgumentException var4) {
            }
         }
      }

      return null;
   }

   public static UUID getOwnerUuid(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      UUID var1 = getOwnerUuidFromTag(var0);
      if (var1 != null) {
         return var1;
      }

      BoryaMultiplayerData var2 = BoryaMultiplayerData.getActive();
      return var2 != null ? var2.getOwnerForBorya(var0.getUUID()) : null;
   }

   public static BoryaMultiplayerData.Profile getProfile(BoryaEntity var0, MinecraftServer var1) {
      if (var0 == null) {
         return null;
      }

      BoryaMultiplayerData var2 = var1 != null ? BoryaMultiplayerData.get(var1) : BoryaMultiplayerData.getActive();
      if (var2 == null) {
         return null;
      }

      UUID var3 = getOwnerUuid(var0);
      return var3 != null ? var2.getByOwner(var3) : var2.getByBorya(var0.getUUID());
   }

   public static String getOwnerName(BoryaEntity var0, MinecraftServer var1) {
      BoryaMultiplayerData.Profile var2 = getProfile(var0, var1);
      if (var2 != null && var2.ownerName != null && !var2.ownerName.isBlank()) {
         return var2.ownerName;
      }

      UUID var3 = getOwnerUuid(var0);
      if (var3 != null && var1 != null) {
         ServerPlayer var4 = var1.getPlayerList().getPlayer(var3);
         if (var4 != null) {
            return var4.getName().getString();
         }
      }

      return null;
   }

   public static boolean isOwnedByOrUnowned(BoryaEntity var0, Player var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (isSharedSingleModeActive()) {
         return true;
      }

      UUID var2 = getOwnerUuid(var0);
      return var2 == null || var2.equals(var1.getUUID());
   }

   public static boolean isOwnedByOther(BoryaEntity var0, Player var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (isSharedSingleModeActive()) {
         return false;
      }

      UUID var2 = getOwnerUuid(var0);
      return var2 != null && !var2.equals(var1.getUUID());
   }

   public static ServerPlayer resolveTargetPlayerForBorya(ServerLevel var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         MinecraftServer var4 = var0.getServer();
         double var5 = var2 >= 0.0 ? var2 * var2 : Double.MAX_VALUE;
         if (!isSharedSingleMode(var4)) {
            UUID var7 = getOwnerUuid(var1);
            if (var7 != null && var4 != null) {
               ServerPlayer var15 = var4.getPlayerList().getPlayer(var7);
               if (var15 != null && var15.isAlive() && !var15.isSpectator() && var15.level() == var0 && var15.distanceToSqr(var1) <= var5) {
                  return var15;
               }

               return null;
            }
         }

         ServerPlayer var14 = null;
         double var8 = var5;

         for (ServerPlayer var11 : var0.players()) {
            if (var11 != null && var11.isAlive() && !var11.isSpectator()) {
               double var12 = var11.distanceToSqr(var1);
               if (var12 < var8) {
                  var8 = var12;
                  var14 = var11;
               }
            }
         }

         return var14;
      } else {
         return null;
      }
   }

   public static BoryaEntity resolveBoryaForWheel(ServerPlayer var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         MinecraftServer var15 = var1.getServer();
         if (isSharedSingleMode(var15)) {
            BoryaEntity var16 = null;
            double var17 = Double.MAX_VALUE;

            for (BoryaEntity var19 : var1.getEntitiesOfClass(
               BoryaEntity.class, var0.getBoundingBox().inflate(32.0), var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved()
            )) {
               double var20 = var19.distanceToSqr(var0);
               if (var20 < var17) {
                  var17 = var20;
                  var16 = var19;
               }
            }

            if (var16 != null) {
               return var16;
            }

            Iterator var18 = var1.getEntities(ModEntities.BORYA, var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved()).iterator();
            return var18.hasNext() ? (BoryaEntity)var18.next() : null;
         } else {
            UUID var3 = var0.getUUID();
            BoryaEntity var4 = null;
            double var5 = Double.MAX_VALUE;
            BoryaEntity var7 = null;
            double var8 = Double.MAX_VALUE;

            for (BoryaEntity var11 : var1.getEntities(ModEntities.BORYA, var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved())) {
               double var12 = var11.distanceToSqr(var0);
               UUID var14 = getOwnerUuid(var11);
               if (var3.equals(var14)) {
                  if (var12 < var5) {
                     var5 = var12;
                     var4 = var11;
                  }
               } else if (var14 == null && var12 < var8) {
                  var8 = var12;
                  var7 = var11;
               }
            }

            if (var4 != null) {
               return var4;
            } else {
               return var7 != null && !isPlayerDisabled(var15, var3) && canAdoptUnownedBorya(var7, var0, var15) ? var7 : null;
            }
         }
      } else {
         return null;
      }
   }

   public static boolean isPlayerDisabled(MinecraftServer var0, UUID var1) {
      if (var1 == null) {
         return false;
      }

      BoryaMultiplayerData var2 = var0 != null ? BoryaMultiplayerData.get(var0) : BoryaMultiplayerData.getActive();
      return var2 != null && var2.isPlayerDisabled(var1);
   }

   public static boolean canOpenBagForPlayer(Player var0, BoryaEntity var1) {
      return canOpenBag(var1, var0);
   }

   private static boolean canAdoptUnownedBorya(BoryaEntity var0, ServerPlayer var1, MinecraftServer var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (getOwnerUuid(var0) != null) {
         return false;
      }

      BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var2);
      if (var3 != null && !var3.isPlayerDisabled(var1.getUUID())) {
         BoryaMultiplayerData.Profile var4 = var3.getOrCreateProfile(var1.getUUID(), var1.getName().getString());
         if (var4 != null && var4.boryaUuid != null) {
            return false;
         }

         if (findOwnedBoryaAcrossServer(var2, var1.getUUID()) != null) {
            return false;
         }

         if (var4 != null && var4.furColor != 0 && getLockedFurTag(var0) < 0) {
            for (BoryaMultiplayerData.Profile var6 : var3.allProfiles()) {
               if (var6 != null && var6.furColor == 0 && var6.boryaUuid == null && !var6.ownerUuid.equals(var1.getUUID())) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean canOpenBag(BoryaEntity var0, Player var1) {
      if (var0 != null && var1 != null) {
         if (var0.level() instanceof ServerLevel var2) {
            UUID var11 = getOwnerUuid(var0);
            if (var11 == null && !isSharedSingleMode(var2.getServer()) && var1 instanceof ServerPlayer var12) {
               BoryaMultiplayerData var13 = BoryaMultiplayerData.get(var2.getServer());
               if (var13 != null && canAdoptUnownedBorya(var0, var12, var2.getServer())) {
                  bindEntityToOwner(var0, var12.getUUID(), var12.getName().getString(), var13, isMultiplayerWorld(var2.getServer(), var13));
               }

               return true;
            } else if (!isSharedSingleMode(var2.getServer()) && isOwnedByOther(var0, var1)) {
               String var4 = var0.getUUID() + ":" + var1.getUUID();
               long var5 = var2.getGameTime();
               long var7 = BAG_DENY_COOLDOWN.getOrDefault(var4, -9999L);
               if (var5 - var7 >= 60L) {
                  BAG_DENY_COOLDOWN.put(var4, var5);
                  String var9 = getOwnerName(var0, var2.getServer());
                  String var10 = var9 != null ? var9 : "мой хозяин";
                  BoryaReactionAnimHelper.playEmote(var0, var2, 7, 40);
                  AddonSpeech.speakExact(
                     var0, "Эй, не трогай мой мешок! В него может заглядывать только " + var10 + "!", "ворчит", 14, null, var1.getEyePosition()
                  );
               }

               return false;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static BoryaEntity findOwnedBorya(ServerLevel var0, ServerPlayer var1, double var2) {
      if (var0 != null && var1 != null) {
         if (isSharedSingleMode(var0.getServer())) {
            return findNearestAnyBorya(var0, var1, var2);
         }

         BoryaEntity var4 = null;
         double var5 = var2 * var2;
         BoryaEntity var7 = null;
         double var8 = var2 * var2;

         for (BoryaEntity var11 : var0.getEntitiesOfClass(
            BoryaEntity.class, var1.getBoundingBox().inflate(var2), var0x -> var0x != null && var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке()
         )) {
            double var12 = var11.distanceToSqr(var1);
            UUID var14 = getOwnerUuid(var11);
            if (var1.getUUID().equals(var14)) {
               if (var12 < var5) {
                  var5 = var12;
                  var4 = var11;
               }
            } else if (var14 == null && var12 < var8) {
               var8 = var12;
               var7 = var11;
            }
         }

         if (var4 != null) {
            return var4;
         }

         if (var7 != null && canAdoptUnownedBorya(var7, var1, var0.getServer())) {
            BoryaMultiplayerData var15 = BoryaMultiplayerData.get(var0.getServer());
            if (var15 != null) {
               bindEntityToOwner(var7, var1.getUUID(), var1.getName().getString(), var15, isMultiplayerWorld(var0.getServer(), var15));
            }

            return var7;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static BoryaEntity findNearestAnyBorya(ServerLevel var0, ServerPlayer var1, double var2) {
      if (var0 != null && var1 != null) {
         BoryaEntity var4 = null;
         double var5 = var2 * var2;

         for (BoryaEntity var8 : var0.getEntitiesOfClass(
            BoryaEntity.class, var1.getBoundingBox().inflate(var2), var0x -> var0x != null && var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке()
         )) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static BoryaEntity findOwnedBoryaAcrossServer(MinecraftServer var0, UUID var1) {
      if (var0 != null && var1 != null) {
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
         BoryaMultiplayerData.Profile var3 = var2 != null ? var2.getByOwner(var1) : null;
         UUID var4 = var3 != null ? var3.boryaUuid : null;

         for (BoryaEntity var6 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var6 != null && var6.isAlive() && !var6.isRemoved() && !var6.погиб()) {
               UUID var7 = getOwnerUuidFromTag(var6);
               if (var1.equals(var7)) {
                  return var6;
               }

               if (var4 != null && var4.equals(var6.getUUID())) {
                  return var6;
               }
            }
         }

         for (ServerLevel var11 : var0.getAllLevels()) {
            if (var11 != null) {
               for (BoryaEntity var8 : var11.getEntities(
                  ModEntities.BORYA, var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved() && !var0x.погиб()
               )) {
                  UUID var9 = getOwnerUuidFromTag(var8);
                  if (var1.equals(var9) || var4 != null && var4.equals(var8.getUUID())) {
                     CoreBugFixHooks.registerLiveBorya(var8);
                     return var8;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static BoryaEntity findNearestUnownedBorya(ServerLevel var0, ServerPlayer var1, double var2) {
      BoryaEntity var4 = null;
      double var5 = var2 * var2;

      for (BoryaEntity var8 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var8 != null && var8.isAlive() && !var8.погиб() && getOwnerUuid(var8) == null) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static BoryaEntity findAnyUnownedBoryaInLevel(ServerLevel var0) {
      for (BoryaEntity var2 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var2 != null && var2.isAlive() && !var2.isRemoved() && !var2.погиб() && getOwnerUuid(var2) == null) {
            return var2;
         }
      }

      return null;
   }

   private static boolean hasAnyLiveBoryaOnServer(MinecraftServer var0) {
      for (BoryaEntity var2 : CoreBugFixHooks.getAllLiveBoryas()) {
         if (var2 != null && var2.isAlive() && !var2.isRemoved() && !var2.погиб()) {
            return true;
         }
      }

      return false;
   }

   public static boolean handleSpecialGiftReaction(BoryaEntity var0, Player var1, ItemStack var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         if (var0.level() instanceof ServerLevel var3) {
            BoryaMultiplayerData.Profile var18 = getProfile(var0, var3.getServer());
            if (var18 == null && var1 instanceof ServerPlayer var5) {
               BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var3.getServer());
               if (var6 != null && canAdoptUnownedBorya(var0, var5, var3.getServer())) {
                  bindEntityToOwner(var0, var5.getUUID(), var5.getName().getString(), var6, isMultiplayerWorld(var3.getServer(), var6));
                  var18 = var6.getByOwner(var5.getUUID());
               }
            }

            if (var18 == null) {
               return false;
            }

            Identifier var19 = BuiltInRegistries.ITEM.getKey(var2.getItem());
            String var20 = var19 != null ? var19.getPath().toLowerCase(Locale.ROOT) : "";
            boolean var7 = var20.equals(var18.favoriteFoodId);
            boolean var8 = isOwnedByOther(var0, var1);
            ServerPlayer var9 = var1 instanceof ServerPlayer var10 ? var10 : null;
            if (isDislikedGiftPath(var20)) {
               ItemStack var22 = takeBackFromBorya(var0, var2.getItem(), Math.max(1, var2.getCount()));
               if (!var22.isEmpty()) {
                  Vec3 var11 = var0.getEyePosition().add(0.0, -0.25, 0.0);
                  Vec3 var12 = var1.getEyePosition().subtract(var11);
                  Vec3 var13 = var11.add(var12.scale(0.68));
                  ItemEntity var14 = new ItemEntity(var3, var13.x, var13.y, var13.z, var22);
                  Vec3 var15 = var12.lengthSqr() > 1.0E-4 ? var12.normalize() : Vec3.ZERO;
                  var14.setDeltaMovement(var15.x * 0.24, 0.16, var15.z * 0.24);
                  var14.setPickUpDelay(0);
                  var14.setThrower(var0);
                  var3.addFreshEntity(var14);
               }

               var3.sendParticles(ParticleTypes.SMOKE, var0.getX(), var0.getY() + 1.55, var0.getZ(), 5, 0.24, 0.16, 0.24, 0.02);
               var3.playSound(null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.62F, 1.05F);
               BoryaReactionAnimHelper.playEmote(var0, var3, 5, 45);
               if (!CoreBugFixHooks.wasGiftSpokenRecently(var0, var3.getGameTime(), 75L)) {
                  AddonSpeech.speakExact(var0, dislikedGiftLine(var20), "обида", 14, null, var1.getEyePosition());
                  CoreBugFixHooks.markGiftSpoken(var0, var3.getGameTime());
               }

               BoryaDiaryData.onGiftGiven(var3, var9, var2, false, true);
               return true;
            } else if (var7) {
               var3.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.35, var0.getZ(), 10, 0.42, 0.32, 0.42, 0.04);
               var3.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.9F, 1.15F);
               BoryaReactionAnimHelper.playEmote(var0, var3, 4, 65);

               try {
                  var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.65));
                  var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.5));
               } catch (Throwable var16) {
               }

               if (var9 != null) {
                  BoryaHumanBehaviorHelper.onPositiveBond(var0, var3, var9);
               }

               BoryaDiaryData.onGiftGiven(var3, var9, var2, true, false);
               if (!CoreBugFixHooks.wasGiftSpokenRecently(var0, var3.getGameTime(), 75L)) {
                  if (var8) {
                     AddonSpeech.speakExact(
                        var0,
                        "ВАУ, "
                           + var1.getName().getString()
                           + "! Ты откуда узнал, что "
                           + var18.foodDisplayNom()
                           + " это моя самая любимая еда?! Передам "
                           + var18.ownerName
                           + ", что ты супер друг!",
                        "радость",
                        9,
                        null,
                        var1.getEyePosition()
                     );
                  } else {
                     String[] var21 = new String[]{
                        "УРААА!! Это же " + var18.foodDisplayNom() + ", моя самая любимая вкуснятина! Спасибо, " + var18.ownerName + "!",
                        "Мррр! " + var18.foodDisplayNom() + "! Ты запомнил что я люблю, лучший хозяин на свете!",
                        "ОБОЖАЮ! За порцию " + var18.foodDisplayGen() + " я готов хоть в край света за тобой бежать!",
                        "Мяу, " + var18.foodDisplayNom() + "! Прямо праздник живота, спасибо огромное!"
                     };
                     AddonSpeech.speakExact(var0, pickRotatedGiftLine("fav_food", var21), "радость", 9, null, var1.getEyePosition());
                  }

                  CoreBugFixHooks.markGiftSpoken(var0, var3.getGameTime());
               }

               return true;
            } else if (!var8 && isLovedGiftPath(var20)) {
               var3.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.45, var0.getZ(), 7, 0.36, 0.26, 0.36, 0.03);
               var3.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.78F, 1.12F);
               BoryaReactionAnimHelper.playEmote(var0, var3, 4, 50);

               try {
                  var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.35));
                  var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.3));
               } catch (Throwable var17) {
               }

               if (var9 != null) {
                  BoryaHumanBehaviorHelper.onPositiveBond(var0, var3, var9);
               }

               BoryaDiaryData.onGiftGiven(var3, var9, var2, true, false);
               if (!CoreBugFixHooks.wasGiftSpokenRecently(var0, var3.getGameTime(), 75L)) {
                  AddonSpeech.speakExact(var0, lovedGiftLine(var20), "радость", 9, null, var1.getEyePosition());
                  CoreBugFixHooks.markGiftSpoken(var0, var3.getGameTime());
               }

               return true;
            } else {
               BoryaDiaryData.onGiftGiven(var3, var9, var2, false, false);
               if (var8) {
                  BoryaReactionAnimHelper.playEmote(var0, var3, 6, 45);
                  AddonSpeech.speakExact(
                     var0,
                     "О, спасибо за подарок, " + var1.getName().getString() + "! Обязательно похвастаюсь перед " + var18.ownerName + "!",
                     "радость",
                     9,
                     null,
                     var1.getEyePosition()
                  );
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isDislikedGiftPath(String var0) {
      return "rotten_flesh".equals(var0)
         || "spider_eye".equals(var0)
         || "fermented_spider_eye".equals(var0)
         || "pufferfish".equals(var0)
         || "poisonous_potato".equals(var0);
   }

   private static boolean isLovedGiftPath(String var0) {
      return "cooked_salmon".equals(var0)
         || "cooked_cod".equals(var0)
         || "cake".equals(var0)
         || "golden_apple".equals(var0)
         || "enchanted_golden_apple".equals(var0)
         || "cookie".equals(var0)
         || "sweet_berries".equals(var0)
         || "diamond".equals(var0)
         || "string".equals(var0)
         || "feather".equals(var0);
   }

   private static String pickRotatedGiftLine(String var0, String... var1) {
      if (var1 != null && var1.length != 0) {
         if (var1.length == 1) {
            return var1[0];
         }

         int var2 = LAST_GIFT_ROTATION.getOrDefault(var0, -1);
         int var3 = RNG.nextInt(var1.length);
         if (var3 == var2) {
            var3 = (var3 + 1) % var1.length;
         }

         LAST_GIFT_ROTATION.put(var0, var3);
         return var1[var3];
      } else {
         return "";
      }
   }

   private static String dislikedGiftLine(String var0) {
      return switch (var0) {
         case "rotten_flesh" -> pickRotatedGiftLine(
            "dis_flesh",
            "Фу, гнилая плоть! Я кот, а не зомби, забирай обратно!",
            "Бее, оно же тухлое! Не буду я такое носить, держи назад!",
            "Уф, запах ужасный! Не надо мне гнилую плоть, забери!"
         );
         case "spider_eye", "fermented_spider_eye" -> pickRotatedGiftLine(
            "dis_eye",
            "Брр, паучий глаз! Даже нюхать не хочу, забирай!",
            "Фуу, он на меня смотрит! Убери это обратно в карман!",
            "Нет-нет, паучьи глаза мне точно не по вкусу!"
         );
         case "pufferfish" -> pickRotatedGiftLine(
            "dis_puffer",
            "Эй, она же колючая и ядовитая! Такую рыбу я есть не буду, держи обратно!",
            "Ой, иглобрюх! Колется и ядовитая — забери скорее!",
            "Такую рыбку пусть кто-нибудь другой ест, у меня лапки нежные!"
         );
         default -> pickRotatedGiftLine(
            "dis_other",
            "Фу, зелёная картошка! Забирай, у меня от неё аж усы сводит!",
            "Бее, испорченная еда! Я такое в мешок не положу!",
            "Ой нет, это точно несъедобно — держи назад!"
         );
      };
   }

   private static String lovedGiftLine(String var0) {
      return switch (var0) {
         case "cooked_salmon", "cooked_cod" -> pickRotatedGiftLine(
            "love_fish",
            "Мрр, жареная рыбка! Лучший подарок для кота, спасибо!",
            "Ух, пахнет обалденно! Обожаю свежую жареную рыбу!",
            "Вот это угощение! За такую рыбку — хоть на край света!",
            "Ням! Хрустящая корочка и аромат на всю округу, спасибо!"
         );
         case "cake" -> pickRotatedGiftLine(
            "love_cake",
            "Тортик! Вот это настоящий праздник, спасибо большое!",
            "Ого, целый торт! Будем отмечать наш поход!",
            "Мрр, сладенький тортик! Припрячу до привала!"
         );
         case "golden_apple", "enchanted_golden_apple" -> pickRotatedGiftLine(
            "love_gapple",
            "Ого, золотое яблоко! Спасибо, буду беречь на самый важный момент!",
            "Ничего себе запас! Придержу это золотое яблочко на чёрный день!",
            "Блестит как солнышко! Спасибо, съем только если прижмёт!"
         );
         case "diamond" -> pickRotatedGiftLine(
            "love_diamond",
            "Вау, алмаз! Блестит прямо как звёздочка, спрячу поглубже!",
            "Ничего себе, настоящий алмаз! Спасибо, я в восторге!",
            "Обалдеть, чистейший алмаз! Запишу этот момент в дневник!",
            "Мяу, сокровище! Доверяешь мне алмазы — не подведу!"
         );
         case "string" -> pickRotatedGiftLine(
            "love_string",
            "О, ниточка! Будет чем лапами поиграть на привале, спасибо!",
            "Хе-хе, верёвочка! И для крафта пригодится, и поиграться можно!",
            "Спасибо за ниточку, у котов с ними особая дружба!"
         );
         case "feather" -> pickRotatedGiftLine(
            "love_feather",
            "Пёрышко! Мягкое и щекотное, коты такое обожают!",
            "Ой, какое пушистое перо! Спасибо, спрячу в мешок!",
            "Пёрышко для стрел... ну и чуть-чуть поиграть, спасибо!"
         );
         case "cookie" -> pickRotatedGiftLine(
            "love_cookie",
            "Хрустящее печенье! Мрр, спасибо за перекус!",
            "О, печеньки! Обожаю хрустеть ими в дороге!",
            "Сладкое печенье — то что надо для настроения, спасибо!"
         );
         default -> pickRotatedGiftLine(
            "love_berry",
            "Сладкие ягодки! Обожаю такие вкусняшки, спасибо!",
            "Ммм, сочные ягоды! Спасибо, напарник!",
            "Ягодный перекус — супер, приберу в мешок!"
         );
      };
   }

   private static ItemStack takeBackFromBorya(BoryaEntity var0, Item var1, int var2) {
      if (var0 != null && var1 != null && var2 > 0) {
         int var3 = var2;
         int var4 = 0;
         Container var5 = var0.bag();
         if (var5 != null) {
            for (int var6 = var5.getContainerSize() - 1; var6 >= 0 && var3 > 0; var6--) {
               ItemStack var7 = var5.getItem(var6);
               if (!var7.isEmpty() && var7.is(var1)) {
                  int var8 = Math.min(var3, var7.getCount());
                  var7.shrink(var8);
                  if (var7.isEmpty()) {
                     var5.setItem(var6, ItemStack.EMPTY);
                  }

                  var4 += var8;
                  var3 -= var8;
                  var5.setChanged();
               }
            }
         }

         if (var3 > 0) {
            ItemStack var9 = var0.getMainHandItem();
            if (!var9.isEmpty() && var9.is(var1)) {
               int var11 = Math.min(var3, var9.getCount());
               var9.shrink(var11);
               if (var9.isEmpty()) {
                  var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
               }

               var4 += var11;
               var3 -= var11;
            }
         }

         if (var3 > 0) {
            ItemStack var10 = var0.getOffhandItem();
            if (!var10.isEmpty() && var10.is(var1)) {
               int var12 = Math.min(var3, var10.getCount());
               var10.shrink(var12);
               if (var10.isEmpty()) {
                  var0.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
               }

               var4 += var12;
            }
         }

         return var4 > 0 ? new ItemStack(var1, var4) : ItemStack.EMPTY;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public static boolean isMultiplayerChatCommand(String var0) {
      return var0 != null && !var0.isBlank() ? isWhoOwnerCommand(var0) || isProfileCommand(var0) : false;
   }

   private static boolean isWhoOwnerCommand(String var0) {
      return var0.contains("кто твой хозяин")
         || var0.contains("кто хозяин")
         || var0.equals("чей ты")
         || var0.contains("чей ты бор")
         || var0.contains("чей ты кот")
         || var0.contains("чей это бор")
         || var0.contains("чей боря");
   }

   private static boolean isProfileCommand(String var0) {
      return var0.contains("что ты любишь")
         || var0.contains("какую еду ты любишь")
         || var0.contains("твоя любимая еда")
         || var0.contains("любимая еда")
         || var0.contains("какой у тебя характер")
         || var0.contains("твой характер")
         || var0.contains("расскажи о себе")
         || var0.contains("профиль бори")
         || var0.equals("какой ты");
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         MinecraftServer var3 = var0.getServer();
         if (var3 == null) {
            return false;
         }

         if (isWhoOwnerCommand(var2)) {
            BoryaEntity var9 = findNearestAnyBorya(var0, var1, 18.0);
            if (var9 == null) {
               return false;
            }

            BoryaMultiplayerData.Profile var10 = getProfile(var9, var3);
            BoryaReactionAnimHelper.playEmote(var9, var0, 15, 50);
            if (var10 == null) {
               AddonSpeech.speakExact(var9, "Я пока сам по себе, но уже готов стать твоим лучшим другом!", "радость", 9, null, var1.getEyePosition());
            } else if (var10.ownerUuid.equals(var1.getUUID())) {
               AddonSpeech.speakExact(
                  var9, "Конечно же ты, " + var10.ownerName + "! Я твой личный верный " + var10.displayNick() + "!", "радость", 9, null, var1.getEyePosition()
               );
            } else {
               AddonSpeech.speakExact(
                  var9, "Мой хозяин " + var10.ownerName + "! Мы с ним не разлей вода, но с тобой я тоже дружу!", "радость", 9, null, var1.getEyePosition()
               );
            }

            return true;
         } else {
            if (!isProfileCommand(var2)) {
               return false;
            }

            BoryaEntity var4 = findOwnedBorya(var0, var1, 24.0);
            if (var4 == null) {
               var4 = findNearestAnyBorya(var0, var1, 14.0);
            }

            if (var4 == null) {
               return false;
            }

            BoryaMultiplayerData.Profile var5 = getProfile(var4, var3);
            if (var5 == null) {
               BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var3);
               if (var6 != null) {
                  BoryaMultiplayerData.Profile var7 = var6.getByOwner(var1.getUUID());
                  boolean var8 = var7 != null && var7.boryaUuid != null || findOwnedBoryaAcrossServer(var3, var1.getUUID()) != null;
                  if (!var8) {
                     bindEntityToOwner(var4, var1.getUUID(), var1.getName().getString(), var6, isMultiplayerWorld(var3, var6));
                     var5 = var6.getByOwner(var1.getUUID());
                  }
               }
            }

            if (var5 != null) {
               BoryaReactionAnimHelper.playEmote(var4, var0, 15, 55);
               String var11 = var5.ownerUuid.equals(var1.getUUID())
                  ? "Я твой " + var5.displayNick() + ", " + var5.ownerName + "! "
                  : "Меня зовут " + var5.displayNick() + ", мой хозяин " + var5.ownerName + "! ";
               AddonSpeech.speakExact(
                  var4,
                  var11
                     + "По характеру я "
                     + var5.personalityName()
                     + ", "
                     + var5.personalityTrait()
                     + "! Больше всего обожаю "
                     + var5.foodDisplayNom()
                     + " и "
                     + var5.hobbyName()
                     + "!",
                  "радость",
                  9,
                  null,
                  var1.getEyePosition()
               );
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void recordSafeGround(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.isRemoved() && var0.onGround()) {
         if (!var0.isInLava() && !var0.isInWater()) {
            if (!(var0.getY() <= var1.getMinY() + 2.0)) {
               BlockPos var2 = var0.blockPosition();
               if (isSafeStandPos(var1, var2)) {
                  LAST_SAFE_GROUND.put(var0.getUUID(), var2.immutable());
               }
            }
         }
      }
   }

   public static boolean rescueFromVoid(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.isRemoved()) {
         UUID var2 = var0.getUUID();
         long var3 = var1.getGameTime();
         long var5 = VOID_RESCUE_COOLDOWN.getOrDefault(var2, Long.MIN_VALUE);
         if (var3 < var5) {
            if (var0.getY() < var1.getMinY()) {
               var0.setDeltaMovement(Vec3.ZERO);
               var0.fallDistance = 0.0F;
            }

            return true;
         } else {
            VOID_RESCUE_COOLDOWN.put(var2, var3 + 40L);

            try {
               CoreBugFixHooks.cancelAllPhase8Tasks(var0);
               BoryaCoopSocialHelper.cancelForBorya(var0);
               BoryaSocialChatHelper.cancelForBorya(var0);
               ElytraFlightHelper.forceLandIfFlying(var0);
               if (var0.isPassenger()) {
                  var0.stopRiding();
               }

               var0.setTarget(null);
               var0.stop();
               var0.getNavigation().stop();
               var0.clearFire();
               var0.setNoGravity(false);
               var0.fallDistance = 0.0F;
               var0.setDeltaMovement(Vec3.ZERO);
               if (var0.вОбмороке() || var0.погиб()) {
                  try {
                     var0.очнуться();
                  } catch (Throwable var12) {
                  }
               }
            } catch (Throwable var13) {
            }

            Vec3 var7 = findSafeRescueDestination(var0, var1);
            var0.teleportTo(var7.x, var7.y, var7.z);
            var0.fallDistance = 0.0F;
            var0.setDeltaMovement(Vec3.ZERO);
            var0.hurtMarked = true;
            var1.sendParticles(ParticleTypes.PORTAL, var7.x, var7.y + 1.0, var7.z, 20, 0.45, 0.65, 0.45, 0.12);
            var1.playSound(null, BlockPos.containing(var7), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.65F, 1.15F);
            long var8 = VOID_RESCUE_SPEAK_COOLDOWN.getOrDefault(var2, Long.MIN_VALUE);
            if (var3 >= var8) {
               VOID_RESCUE_SPEAK_COOLDOWN.put(var2, var3 + 400L);
               ServerPlayer var10 = resolveTargetPlayerForBorya(var1, var0, 64.0);
               Vec3 var11 = var10 != null ? var10.getEyePosition() : var7.add(0.0, 1.5, 0.0);
               AddonSpeech.speakExact(var0, "Фух! Едва не улетел в бездну, но успел зацепиться лапами и выбраться обратно!", "испуг", 16, null, var11);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static Vec3 findSafeRescueDestination(BoryaEntity var0, ServerLevel var1) {
      ServerPlayer var2 = resolveTargetPlayerForBorya(var1, var0, -1.0);
      if (var2 != null && var2.isAlive() && var2.level() == var1) {
         BlockPos var3 = var2.blockPosition();
         if (var3.getY() > var1.getMinY() + 2 && isSafeStandPos(var1, var3)) {
            return findSafeSpotNearPlayer(var1, var2);
         }

         for (int var4 = 1; var4 <= 4; var4++) {
            for (int var5 = -var4; var5 <= var4; var5++) {
               for (int var6 = -var4; var6 <= var4; var6++) {
                  for (int var7 = -2; var7 <= 3; var7++) {
                     BlockPos var8 = var3.offset(var5, var7, var6);
                     if (var8.getY() > var1.getMinY() + 1 && isSafeStandPos(var1, var8)) {
                        return new Vec3(var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5);
                     }
                  }
               }
            }
         }
      }

      BlockPos var9 = LAST_SAFE_GROUND.get(var0.getUUID());
      if (var9 != null && var9.getY() > var1.getMinY() + 1 && isSafeStandPos(var1, var9)) {
         return new Vec3(var9.getX() + 0.5, var9.getY(), var9.getZ() + 0.5);
      }

      if (Level.END.equals(var1.dimension())) {
         BlockPos var11 = var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(0, 64, 0));
         if (var11.getY() > var1.getMinY() + 4 && isSafeStandPos(var1, var11)) {
            return new Vec3(var11.getX() + 0.5, var11.getY(), var11.getZ() + 0.5);
         }

         BlockPos var13 = new BlockPos(100, 49, 0);
         return isSafeStandPos(var1, var13) ? new Vec3(100.5, 49.0, 0.5) : new Vec3(100.5, 50.0, 0.5);
      } else {
         BlockPos var10 = var1.getSharedSpawnPos();
         BlockPos var12 = var1.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, var10);
         return var12.getY() > var1.getMinY() + 1
            ? new Vec3(var12.getX() + 0.5, var12.getY(), var12.getZ() + 0.5)
            : new Vec3(var10.getX() + 0.5, Math.max(var1.getMinY() + 65, var10.getY()), var10.getZ() + 0.5);
      }
   }

   public static void onBoryaRemovedOrLost(BoryaEntity var0, ServerLevel var1, RemovalReason var2) {
      if (var0 != null) {
         UUID var3 = var0.getUUID();
         if (var2 != RemovalReason.CHANGED_DIMENSION) {
            LAST_SAFE_GROUND.remove(var3);
            VOID_RESCUE_COOLDOWN.remove(var3);
            VOID_RESCUE_SPEAK_COOLDOWN.remove(var3);
            LAST_BROADCAST_FUR.remove(var3);
         }

         try {
            BoryaCoopSocialHelper.cancelForBorya(var0);
            BoryaSocialChatHelper.cancelForBorya(var0);
            if (var2 != RemovalReason.CHANGED_DIMENSION) {
               BoryaFollowHelper.onBoryaRemoved(var3);
            }
         } catch (Throwable var8) {
         }

         for (BoryaEntity var5 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var5 != null && var5 != var0 && var5.isAlive()) {
               try {
                  if (var5.getTarget() == var0) {
                     var5.setTarget(null);
                  }
               } catch (Throwable var7) {
               }
            }
         }

         if (var1 != null && (var2 == RemovalReason.KILLED || var2 == RemovalReason.DISCARDED)) {
            onBoryaTrueDeath(var0, var1);
         }
      }
   }

   private static void flushAndReturnAllItems(BoryaEntity var0, ServerPlayer var1) {
      if (var0 != null) {
         ServerLevel var2 = var0.level() instanceof ServerLevel var3 ? var3 : null;
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         BoryaCoopSocialHelper.cancelForBorya(var0);
         BoryaSocialChatHelper.cancelForBorya(var0);
         ElytraFlightHelper.forceLandIfFlying(var0);
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         var0.stop();
         var0.getNavigation().stop();
         AddonBoryaState.Data var11 = AddonBoryaState.of(var0);
         if (var11 != null) {
            if (var11.rescuedItems != null && !var11.rescuedItems.isEmpty()) {
               for (ItemStack var5 : var11.rescuedItems) {
                  if (var5 != null && !var5.isEmpty()) {
                     giveOrDropItem(var2, var0, var1, var5.copy());
                  }
               }

               var11.rescuedItems.clear();
            }

            if (var11.targetedMineCollected != null && !var11.targetedMineCollected.isEmpty()) {
               for (ItemStack var16 : var11.targetedMineCollected) {
                  if (var16 != null && !var16.isEmpty()) {
                     giveOrDropItem(var2, var0, var1, var16.copy());
                  }
               }

               var11.targetedMineCollected.clear();
            }
         }

         try {
            Container var14 = var0.bag();
            if (var14 != null) {
               for (int var17 = 0; var17 < var14.getContainerSize(); var17++) {
                  ItemStack var6 = var14.getItem(var17);
                  if (!var6.isEmpty()) {
                     var14.setItem(var17, ItemStack.EMPTY);
                     giveOrDropItem(var2, var0, var1, var6.copy());
                  }
               }

               var14.setChanged();
            }
         } catch (Throwable var10) {
         }

         for (EquipmentSlot var7 : EquipmentSlot.values()) {
            try {
               ItemStack var8 = var0.getItemBySlot(var7);
               if (!var8.isEmpty()) {
                  var0.setItemSlot(var7, ItemStack.EMPTY);
                  giveOrDropItem(var2, var0, var1, var8.copy());
               }
            } catch (Throwable var9) {
            }
         }
      }
   }

   private static void giveOrDropItem(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, ItemStack var3) {
      if (var3 != null && !var3.isEmpty()) {
         if (var2 != null && var2.isAlive() && !var2.hasDisconnected()) {
            if (!var2.getInventory().add(var3) && !var3.isEmpty()) {
               var2.drop(var3, false);
            }
         } else {
            if (var0 != null && var1 != null) {
               var0.addFreshEntity(new ItemEntity(var0, var1.getX(), var1.getY() + 0.3, var1.getZ(), var3));
            }
         }
      }
   }

   public static int dismissPlayerBorya(MinecraftServer var0, UUID var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null) {
         BoryaMultiplayerData var4 = BoryaMultiplayerData.get(var0);
         if (var4 == null) {
            return 0;
         }

         if (var3) {
            var4.setPlayerDisabled(var1, true);
         }

         PENDING_JOIN_CHECKS.remove(var1);
         ServerPlayer var5 = var0.getPlayerList().getPlayer(var1);
         ServerPlayer var6 = var5 != null && var5.isAlive() ? var5 : var2;
         BoryaMultiplayerData.Profile var7 = var4.getByOwner(var1);
         UUID var8 = var7 != null ? var7.boryaUuid : null;
         ArrayList var9 = new ArrayList();

         for (ServerLevel var11 : var0.getAllLevels()) {
            if (var11 != null) {
               for (Entity var13 : var11.getAllEntities()) {
                  if (var13 instanceof BoryaEntity var14 && !var14.isRemoved()) {
                     UUID var15 = getOwnerUuidFromTag(var14);
                     if (var1.equals(var15) || var8 != null && var8.equals(var14.getUUID())) {
                        var9.add(var14);
                     }
                  }
               }
            }
         }

         int var16 = 0;

         for (BoryaEntity var18 : var9) {
            ServerLevel var19 = var18.level() instanceof ServerLevel var20 ? var20 : null;
            flushAndReturnAllItems(var18, var6);
            CoreBugFixHooks.unregisterLiveBorya(var18);
            var18.discard();
            onBoryaRemovedOrLost(var18, var19, RemovalReason.DISCARDED);
            var16++;
         }

         var4.unbindBorya(var1);
         return var16;
      } else {
         return 0;
      }
   }

   public static BoryaEntity enablePlayerBorya(MinecraftServer var0, ServerPlayer var1) {
      if (var0 != null && var1 != null && var1.isAlive()) {
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
         if (var2 == null) {
            return null;
         }

         var2.setPlayerDisabled(var1.getUUID(), false);
         BoryaMultiplayerData.Profile var3 = var2.getOrCreateProfile(var1.getUUID(), var1.getName().getString());
         if (var2.isSharedSingleMode()) {
            for (BoryaEntity var7 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var7 != null && var7.isAlive() && !var7.isRemoved() && !var7.погиб()) {
                  return var7;
               }
            }

            return spawnPersonalBorya(var1.level(), var1, var3, var2, false);
         } else {
            BoryaEntity var4 = findOwnedBoryaAcrossServer(var0, var1.getUUID());
            if (var4 != null) {
               return var4;
            }

            var2.unbindBorya(var1.getUUID());
            BoryaEntity var5 = ensurePlayerHasPersonalBorya(var0, var1);
            return var5 != null ? var5 : spawnPersonalBorya(var1.level(), var1, var3, var2, isMultiplayerWorld(var0, var2));
         }
      } else {
         return null;
      }
   }

   public static int switchMultiplayerMode(MinecraftServer var0, ServerPlayer var1, boolean var2) {
      if (var0 == null) {
         return 0;
      }

      BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var0);
      if (var3 == null) {
         return 0;
      }

      var3.setSharedSingleMode(var2);
      if (!var2) {
         refreshMultiplayerNameplates(var0, var3);
         long var15 = var0.overworld() != null ? var0.overworld().getGameTime() : 0L;

         for (ServerPlayer var20 : var0.getPlayerList().getPlayers()) {
            if (var20 != null
               && var20.isAlive()
               && !var3.isPlayerDisabled(var20.getUUID())
               && findOwnedBoryaAcrossServer(var0, var20.getUUID()) == null) {
               PENDING_JOIN_CHECKS.put(var20.getUUID(), var15 + 10L);
            }
         }

         return 0;
      } else {
         ArrayList var4 = new ArrayList();

         for (ServerLevel var6 : var0.getAllLevels()) {
            if (var6 != null) {
               for (Entity var8 : var6.getAllEntities()) {
                  if (var8 instanceof BoryaEntity var9 && !var9.isRemoved()) {
                     var4.add(var9);
                  }
               }
            }
         }

         if (var4.size() <= 1) {
            refreshMultiplayerNameplates(var0, var3);
            return 0;
         }

         UUID var16 = var1 != null ? var1.getUUID() : null;
         BoryaEntity var17 = (BoryaEntity)var4.get(0);
         int var19 = Integer.MIN_VALUE;

         for (BoryaEntity var23 : var4) {
            int var10 = scoreBoryaKeepPriority(var23, null);
            UUID var11 = getOwnerUuid(var23);
            if (var16 != null && var16.equals(var11)) {
               var10 += 50000;
            }

            BoryaMultiplayerData.Profile var12 = var11 != null ? var3.getByOwner(var11) : null;
            if (var12 != null && var12.furColor == 0) {
               var10 += 10000;
            }

            if (var23.isAlive() && !var23.погиб()) {
               var10 += 5000;
            }

            if (var10 > var19) {
               var19 = var10;
               var17 = var23;
            }
         }

         int var22 = 0;

         for (BoryaEntity var25 : var4) {
            if (var25 != var17 && !var25.isRemoved()) {
               UUID var26 = getOwnerUuid(var25);
               ServerPlayer var27 = var26 != null ? var0.getPlayerList().getPlayer(var26) : null;
               if (var27 != null && var27.isAlive()) {
                  flushAndReturnAllItems(var25, var27);
               } else {
                  CoreBugFixHooks.cancelAllPhase8Tasks(var25);
                  ElytraFlightHelper.forceLandIfFlying(var25);
                  transferAllItemsSafely(var25, var17);
               }

               if (var26 != null) {
                  var3.unbindBorya(var26);
               }

               CoreBugFixHooks.unregisterLiveBorya(var25);
               var25.discard();
               onBoryaRemovedOrLost(var25, var25.level() instanceof ServerLevel var13 ? var13 : null, RemovalReason.DISCARDED);
               var22++;
            }
         }

         refreshMultiplayerNameplates(var0, var3);
         return var22;
      }
   }

   public static int cleanExtraUnownedBoryas(MinecraftServer var0, ServerPlayer var1) {
      if (var0 == null) {
         return 0;
      }

      BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
      if (var2 != null && var2.isSharedSingleMode()) {
         return switchMultiplayerMode(var0, var1, true);
      }

      deduplicateSameOwnerBoryas(var0);
      ArrayList var3 = new ArrayList();

      for (ServerLevel var5 : var0.getAllLevels()) {
         if (var5 != null) {
            for (Entity var7 : var5.getAllEntities()) {
               if (var7 instanceof BoryaEntity var8 && !var8.isRemoved()) {
                  var3.add(var8);
               }
            }
         }
      }

      int var12 = 0;
      BoryaEntity var13 = var3.isEmpty() ? null : (BoryaEntity)var3.get(0);

      for (BoryaEntity var15 : var3) {
         UUID var16 = getOwnerUuid(var15);
         if (var16 != null && var2 != null && var2.isPlayerDisabled(var16)) {
            ServerPlayer var17 = var0.getPlayerList().getPlayer(var16);
            flushAndReturnAllItems(var15, var17 != null ? var17 : var1);
            var2.unbindBorya(var16);
            CoreBugFixHooks.unregisterLiveBorya(var15);
            var15.discard();
            onBoryaRemovedOrLost(var15, var15.level() instanceof ServerLevel var18 ? var18 : null, RemovalReason.DISCARDED);
            var12++;
         } else if (var16 == null && var3.size() > 1 && var15 != var13) {
            flushAndReturnAllItems(var15, var1);
            CoreBugFixHooks.unregisterLiveBorya(var15);
            var15.discard();
            onBoryaRemovedOrLost(var15, var15.level() instanceof ServerLevel var9 ? var9 : null, RemovalReason.DISCARDED);
            var12++;
         }
      }

      return var12;
   }

   public static List<String> buildStatusLines(MinecraftServer var0, ServerPlayer var1) {
      ArrayList var2 = new ArrayList();
      if (var0 == null) {
         return var2;
      }

      BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var0);
      boolean var4 = var3 != null && var3.isSharedSingleMode();
      var2.add("§6✦ §eМультиплеер Бори §8» §fРежим: " + (var4 ? "§a1 общий Боря на всех" : "§bЛичный Боря у каждого"));
      if (var1 != null && var3 != null && var3.isPlayerDisabled(var1.getUUID())) {
         var2.add("§7Твой личный Боря: §cубран/отключён §7(вернуть: §e/boryamp on§7)");
      }

      List var5 = CoreBugFixHooks.getAllLiveBoryas();
      var2.add("§7Живых Борь на сервере: §f" + var5.size());

      for (BoryaEntity var7 : var5) {
         UUID var8 = getOwnerUuid(var7);
         String var9 = getOwnerName(var7, var0);
         String var10 = var7.blockPosition().toShortString();
         String var11 = var7.погиб() ? "без сознания" : (var7.вОбмороке() ? "в обмороке" : "активен");
         var2.add(
            " §8- §e"
               + getDisplayNick(var7, var0)
               + " §7(хозяин: §f"
               + (var9 != null ? var9 : (var8 != null ? var8.toString().substring(0, 8) : "общий/ничей"))
               + "§7, "
               + var11
               + ", §8"
               + var10
               + "§7)"
         );
      }

      var2.add(
         "§7Команды: §e/boryamp off§7 (убрать своего), §e/boryamp on§7 (вернуть), §e/boryamp single§7 (1 общий), §e/boryamp personal§7 (у каждого свой), §e/boryamp clean§7 (убрать лишних)"
      );
      return var2;
   }

   private static Vec3 findSafeSpotNearPlayer(ServerLevel var0, ServerPlayer var1) {
      BlockPos var2 = var1.blockPosition();

      for (int var3 = 2; var3 <= 4; var3++) {
         for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
               if (Math.abs(var4) == var3 || Math.abs(var5) == var3) {
                  for (int var6 = -2; var6 <= 2; var6++) {
                     BlockPos var7 = var2.offset(var4, var6, var5);
                     if (isSafeStandPos(var0, var7)) {
                        return new Vec3(var7.getX() + 0.5, var7.getY(), var7.getZ() + 0.5);
                     }
                  }
               }
            }
         }
      }

      return var1.position().add(1.2, 0.1, 0.0);
   }

   private static boolean isSafeStandPos(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      } else {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (!var2.getCollisionShape(var0, var1).isEmpty()) {
            return false;
         } else if (!var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else {
            return var4.getCollisionShape(var0, var1.below()).isEmpty()
               ? false
               : !var4.is(Blocks.LAVA)
                  && !var4.is(Blocks.MAGMA_BLOCK)
                  && !var4.is(Blocks.FIRE)
                  && !var2.is(Blocks.LAVA)
                  && !var2.is(Blocks.FIRE);
         }
      }
   }
}
