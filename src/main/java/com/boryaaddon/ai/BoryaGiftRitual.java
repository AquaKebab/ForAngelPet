package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7923;

public final class BoryaGiftRitual {
   private static final String KEY = "boryaaddon:gift_album_v1";
   private static final Map<BoryaMultiplayerData.Profile, GiftAlbum.Memory> MEMORIES = new WeakHashMap<>();

   private BoryaGiftRitual() {
   }

   static synchronized GiftAlbum.Memory memory(BoryaMultiplayerData.Profile p) {
      return MEMORIES.computeIfAbsent(p, unused -> new GiftAlbum.Memory());
   }

   static void save(class_2487 tag, BoryaMultiplayerData data) {
      transfer(data, tag, true);
   }

   static void load(BoryaMultiplayerData data, class_2487 tag) {
      transfer(data, tag, false);
   }

   private static void transfer(BoryaMultiplayerData data, class_2487 tag, boolean writing) {
      if (data != null && tag != null && tag.method_10573("profiles", 9)) {
         class_2499 profiles = tag.method_10554("profiles", 10);

         for (int i = 0; i < profiles.size(); i++) {
            class_2487 entry = profiles.method_10602(i);
            if (entry.method_25928("owner")) {
               BoryaMultiplayerData.Profile p = data.getByOwner(entry.method_25926("owner"));
               if (p != null) {
                  if (writing) {
                     GiftAlbum.Memory m;
                     synchronized (BoryaGiftRitual.class) {
                        m = MEMORIES.get(p);
                     }

                     if (m != null) {
                        synchronized (m) {
                           if (!m.recent.isEmpty() || m.lastDay != 0L) {
                              class_2487 gift = new class_2487();
                              gift.method_10569("fulfilled", m.fulfilled);
                              gift.method_10544("lastDay", m.lastDay);

                              for (int j = 0; j < m.recent.size() && j < 3; j++) {
                                 gift.method_10582("g" + j, m.recent.get(j));
                              }

                              entry.method_10566("boryaaddon:gift_album_v1", gift);
                           }
                        }
                     }
                  } else if (entry.method_10573("boryaaddon:gift_album_v1", 10)) {
                     class_2487 gift = entry.method_10562("boryaaddon:gift_album_v1");
                     List<String> history = new ArrayList<>(3);

                     for (int j = 0; j < 3; j++) {
                        history.add(gift.method_10558("g" + j));
                     }

                     GiftAlbum.Memory m = memory(p);
                     synchronized (m) {
                        m.restore(history, gift.method_10550("fulfilled"), gift.method_10537("lastDay"));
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

   private static long day(class_3218 level) {
      class_3218 overworld = level.method_8503().method_30002();
      return GiftAlbum.day((overworld == null ? level : overworld).method_8532());
   }

   private static String wish(BoryaMultiplayerData.Profile profile, long day) {
      return GiftAlbum.wish(profile.ownerUuid, profile.hobbyId, profile.personalityId, profile.favoriteFoodId, day);
   }

   static boolean sameOwner(UUID sender, UUID actualOwner, UUID profileOwner, UUID registeredBorya, UUID actualBorya) {
      return sender != null && sender.equals(actualOwner) && sender.equals(profileOwner) && actualBorya != null && actualBorya.equals(registeredBorya);
   }

   private static boolean eligible(BoryaEntity b, class_3218 w, class_3222 player, BoryaMultiplayerData.Profile p, double distanceSquared) {
      return b != null
         && p != null
         && !CoreBugFixHooks.isSilentIncapacitated(b)
         && !b.method_31481()
         && player.method_5805()
         && !player.method_14239()
         && !player.method_7325()
         && player.method_51469() == w
         && b.method_37908() == w
         && b.method_5858(player) <= distanceSquared
         && sameOwner(player.method_5667(), BoryaMultiplayerHelper.getOwnerUuid(b), p.ownerUuid, p.boryaUuid, b.method_5667());
   }

   static boolean answer(class_3218 world, class_3222 player, String msg) {
      GiftAlbum.Ask ask = GiftAlbum.ask(msg);
      if (ask != GiftAlbum.Ask.NONE && player != null && world != null && world.method_8503() != null) {
         BoryaMultiplayerData data = BoryaMultiplayerData.get(world.method_8503());
         BoryaMultiplayerData.Profile p = data == null ? null : data.getByOwner(player.method_5667());
         class_1297 var7;
         if (p != null && p.boryaUuid != null && (var7 = world.method_14190(p.boryaUuid)) instanceof BoryaEntity) {
            BoryaEntity b = (BoryaEntity)var7;
            if (eligible(b, world, player, p, 576.0) && !b.method_6113()) {
               long day = day(world);
               long tick = world.method_8510();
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
                     player.method_7353(class_2561.method_43470("Желание: " + GiftAlbum.card(wanted).name() + "  •  Спроси: «Боря, где найти подарок?»"), true);
                  }
               }

               AddonSpeech.speakExact(
                  b, line, ask == GiftAlbum.Ask.HINT ? "спокойно" : "радость", ask == GiftAlbum.Ask.HINT ? 3 : 9, null, player.method_33571()
               );
               return true;
            }
         }

         player.method_7353(class_2561.method_43470("Спроси своего Борю рядом с ним, когда он не спит."), true);
         return true;
      } else {
         return false;
      }
   }

   static void direct(class_3218 level, class_3222 player, class_1799 stack, boolean liked, boolean disliked, BoryaEntity b) {
      BoryaDiaryData.onGiftGiven(level, player, stack, liked, disliked);
      if (!disliked && level != null && b != null && player != null && b.method_37908() == level) {
         accept(b, player, stack, false);
      }
   }

   public static void pickedUp(BoryaEntity b, Drops.Taken taken) {
      class_1657 var3;
      if (b != null && taken != null && (var3 = taken.from()) instanceof class_3222) {
         class_3222 player = (class_3222)var3;
         if (taken.возраст() >= 0 && taken.возраст() <= 600) {
            accept(b, player, taken.what(), true);
         }
      }
   }

   private static void accept(BoryaEntity b, class_3222 player, class_1799 stack, boolean dropped) {
      class_1937 var5;
      if (stack != null && !stack.method_7960() && (var5 = b.method_37908()) instanceof class_3218) {
         class_3218 level = (class_3218)var5;
         if (level.method_8503() != null) {
            class_2960 key = class_7923.field_41178.method_10221(stack.method_7909());
            if (key != null && "minecraft".equals(key.method_12836())) {
               String id = key.method_12832();
               boolean disliked = GiftAlbum.DISLIKED.contains(id);
               if (!GiftAlbum.known(id) && !disliked) {
                  return;
               }

               BoryaMultiplayerData data = BoryaMultiplayerData.get(level.method_8503());
               BoryaMultiplayerData.Profile p = data == null ? null : data.getByOwner(player.method_5667());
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
               long tick = level.method_8510();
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

               data.method_80();
               if (won) {
                  b.meters().set("отношения", Math.min(10.0, b.meters().value("отношения") + 0.45));
                  b.meters().set("энергия", Math.min(10.0, b.meters().value("энергия") + 0.5));
                  if (dropped || !liked) {
                     BoryaHumanBehaviorHelper.onPositiveBond(b, level, player);
                  }

                  if (dropped) {
                     BoryaReactionAnimHelper.playEmote(b, level, 4, 50);
                  }

                  player.method_7353(class_2561.method_43470("♥ Желание исполнено: " + GiftAlbum.card(id).name() + "  •  Всего: " + total), true);
               }

               if (dropped && (won || respond) && !b.method_6113() && (won || !b.bubble().говорит())) {
                  AddonSpeech.speakExact(b, GiftAlbum.card(id).thanks(), "радость", 9, null, player.method_33571());
               }

               return;
            }

            return;
         }
      }
   }
}
