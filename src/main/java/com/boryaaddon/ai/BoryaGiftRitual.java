package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaGiftRitual {
   private static final String KEY = "boryaaddon:gift_album_v1";
   private static final Map<BoryaMultiplayerData.Profile, GiftAlbum.Memory> MEMORIES = new WeakHashMap<>();

   private BoryaGiftRitual() {
   }

   static synchronized GiftAlbum.Memory memory(BoryaMultiplayerData.Profile p) {
      return MEMORIES.computeIfAbsent(p, unused -> new GiftAlbum.Memory());
   }

   static void save(CompoundTag tag, BoryaMultiplayerData data) {
      transfer(data, tag, true);
   }

   static void load(BoryaMultiplayerData data, CompoundTag tag) {
      transfer(data, tag, false);
   }

   private static void transfer(BoryaMultiplayerData data, CompoundTag tag, boolean writing) {
      if (data != null && tag != null && tag.contains("profiles")) {
         ListTag profiles = tag.getListOrEmpty("profiles");

         for (int i = 0; i < profiles.size(); i++) {
            CompoundTag entry = profiles.getCompoundOrEmpty(i);
            if (entry.contains("owner")) {
               BoryaMultiplayerData.Profile p = data.getByOwner(entry.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null));
               if (p != null) {
                  if (writing) {
                     GiftAlbum.Memory m;
                     synchronized (BoryaGiftRitual.class) {
                        m = MEMORIES.get(p);
                     }

                     if (m != null) {
                        synchronized (m) {
                           if (!m.recent.isEmpty() || m.lastDay != 0L) {
                              CompoundTag gift = new CompoundTag();
                              gift.putInt("fulfilled", m.fulfilled);
                              gift.putLong("lastDay", m.lastDay);

                              for (int j = 0; j < m.recent.size() && j < 3; j++) {
                                 gift.putString("g" + j, m.recent.get(j));
                              }

                              entry.put("boryaaddon:gift_album_v1", gift);
                           }
                        }
                     }
                  } else if (entry.contains("boryaaddon:gift_album_v1")) {
                     CompoundTag gift = entry.getCompoundOrEmpty("boryaaddon:gift_album_v1");
                     List<String> history = new ArrayList<>(3);

                     for (int j = 0; j < 3; j++) {
                        history.add(gift.getStringOr("g" + j, ""));
                     }

                     GiftAlbum.Memory m = memory(p);
                     synchronized (m) {
                        m.restore(history, gift.getIntOr("fulfilled", 0), gift.getLongOr("lastDay", 0L));
                     }
                  }
               }
            }
         }
      }
   }

   static boolean matches(String msg) {
      return GiftAlbum.ask(msg) != GiftAlbum.Ask.NONE;
   }

   private static long day(ServerLevel level) {
      ServerLevel overworld = level.getServer().overworld();
      return GiftAlbum.day((overworld == null ? level : overworld).getDayTime());
   }

   private static String wish(BoryaMultiplayerData.Profile profile, long day) {
      return GiftAlbum.wish(profile.ownerUuid, profile.hobbyId, profile.personalityId, profile.favoriteFoodId, day);
   }

   static boolean sameOwner(UUID sender, UUID actualOwner, UUID profileOwner, UUID registeredBorya, UUID actualBorya) {
      return sender != null && sender.equals(actualOwner) && sender.equals(profileOwner) && actualBorya != null && actualBorya.equals(registeredBorya);
   }

   private static boolean eligible(BoryaEntity b, ServerLevel w, ServerPlayer player, BoryaMultiplayerData.Profile p, double distanceSquared) {
      return b != null
         && p != null
         && !CoreBugFixHooks.isSilentIncapacitated(b)
         && !b.isRemoved()
         && player.isAlive()
         && !player.hasDisconnected()
         && !player.isSpectator()
         && player.level() == w
         && b.level() == w
         && b.distanceToSqr(player) <= distanceSquared
         && sameOwner(player.getUUID(), BoryaMultiplayerHelper.getOwnerUuid(b), p.ownerUuid, p.boryaUuid, b.getUUID());
   }

   static boolean answer(ServerLevel world, ServerPlayer player, String msg) {
      GiftAlbum.Ask ask = GiftAlbum.ask(msg);
      if (ask != GiftAlbum.Ask.NONE && player != null && world != null && world.getServer() != null) {
         BoryaMultiplayerData data = BoryaMultiplayerData.get(world.getServer());
         BoryaMultiplayerData.Profile p = data == null ? null : data.getByOwner(player.getUUID());
         Entity var7;
         if (p != null && p.boryaUuid != null && (var7 = world.getEntity(p.boryaUuid)) instanceof BoryaEntity) {
            BoryaEntity b = (BoryaEntity)var7;
            if (eligible(b, world, player, p, 576.0) && !b.isSleeping()) {
               long day = day(world);
               long tick = world.getGameTime();
               String wanted = wish(p, day);
               GiftAlbum.Memory m = memory(p);
               String line;
               synchronized (m) {
                  if (m.lastAskTick != Long.MIN_VALUE && tick >= m.lastAskTick && tick - m.lastAskTick < 16L) {
                     return true;
                  }

                  m.lastAskTick = tick;
                  line = m.answer(ask, day, wanted, p.personalityId, b.meters().value("отношения"));
                  if (ask == GiftAlbum.Ask.WISH && day > m.lastDay) {
                     player.displayClientMessage(Component.literal("Желание: " + GiftAlbum.card(wanted).name() + "  •  Спроси: «Боря, где найти подарок?»"), true);
                  }
               }

               AddonSpeech.speakExact(
                  b, line, ask == GiftAlbum.Ask.HINT ? "спокойно" : "радость", ask == GiftAlbum.Ask.HINT ? 3 : 9, null, player.getEyePosition()
               );
               return true;
            }
         }

         player.displayClientMessage(Component.literal("Спроси своего Борю рядом с ним, когда он не спит."), true);
         return true;
      } else {
         return false;
      }
   }

   static void direct(ServerLevel level, ServerPlayer player, ItemStack stack, boolean liked, boolean disliked, BoryaEntity b) {
      BoryaDiaryData.onGiftGiven(level, player, stack, liked, disliked);
      if (!disliked && level != null && b != null && player != null && b.level() == level) {
         accept(b, player, stack, false);
      }
   }

   public static void pickedUp(BoryaEntity b, Drops.Taken taken) {
      Player var3;
      if (b != null && taken != null && (var3 = taken.from()) instanceof ServerPlayer) {
         ServerPlayer player = (ServerPlayer)var3;
         if (taken.возраст() >= 0 && taken.возраст() <= 600) {
            accept(b, player, taken.what(), true);
         }
      }
   }

   private static void accept(BoryaEntity b, ServerPlayer player, ItemStack stack, boolean dropped) {
      Level var5;
      if (stack != null && !stack.isEmpty() && (var5 = b.level()) instanceof ServerLevel) {
         ServerLevel level = (ServerLevel)var5;
         if (level.getServer() != null) {
            Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (key != null && "minecraft".equals(key.getNamespace())) {
               String id = key.getPath();
               boolean disliked = GiftAlbum.DISLIKED.contains(id);
               if (!GiftAlbum.known(id) && !disliked) {
                  return;
               }

               BoryaMultiplayerData data = BoryaMultiplayerData.get(level.getServer());
               BoryaMultiplayerData.Profile p = data == null ? null : data.getByOwner(player.getUUID());
               if (!eligible(b, level, player, p, 144.0)) {
                  return;
               }

               boolean liked = GiftAlbum.LIKED.contains(id) || id.equals(p.favoriteFoodId);
               if (dropped) {
                  BoryaDiaryData.onGiftGiven(level, player, stack, liked, disliked);
               }

               if (disliked) {
                  return;
               }

               long day = day(level);
               long tick = level.getGameTime();
               GiftAlbum.Memory m = memory(p);
               boolean won;
               boolean respond;
               int total;
               synchronized (m) {
                  boolean repeat = !m.recent.isEmpty() && id.equals(m.recent.getFirst());
                  won = m.remember(id, day, wish(p, day));
                  total = m.fulfilled;
                  respond = dropped && liked && !repeat && (m.lastSpeakTick == Long.MIN_VALUE || tick < m.lastSpeakTick || tick - m.lastSpeakTick >= 100L);
                  if (won || respond) {
                     m.lastSpeakTick = tick;
                  }
               }

               data.setDirty();
               if (won) {
                  b.meters().set("отношения", Math.min(10.0, b.meters().value("отношения") + 0.45));
                  b.meters().set("энергия", Math.min(10.0, b.meters().value("энергия") + 0.5));
                  if (dropped || !liked) {
                     BoryaHumanBehaviorHelper.onPositiveBond(b, level, player);
                  }

                  if (dropped) {
                     BoryaReactionAnimHelper.playEmote(b, level, 4, 50);
                  }

                  player.displayClientMessage(Component.literal("♥ Желание исполнено: " + GiftAlbum.card(id).name() + "  •  Всего: " + total), true);
               }

               if (dropped && (won || respond) && !b.isSleeping() && (won || !b.bubble().говорит())) {
                  AddonSpeech.speakExact(b, GiftAlbum.card(id).thanks(), "радость", 9, null, player.getEyePosition());
               }

               return;
            }

            return;
         }
      }
   }
}
