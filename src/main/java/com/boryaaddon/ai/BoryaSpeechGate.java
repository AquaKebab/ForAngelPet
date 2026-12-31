package com.boryaaddon.ai;

import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1308;

public final class BoryaSpeechGate {
   private static final ThreadLocal<Bubble> PENDING = new ThreadLocal<>();
   private static final String[][] STARE = new String[][]{
      {
            "Эй, играем в гляделки? Ну держись, я не моргаю!",
            "Давай в гляделки! Раз, два… А хвостом моргать можно?",
            "Смотри мне в глаза. Первый моргнул — проиграл!",
            "Ты против кота в гляделки? Вот это смелость!",
            "Чур в гляделках не смешить! Я уже чуть не моргнул."
      },
      {
            "Ха, ты первый отвёл глаза! Моя победа!",
            "Всё, взгляд в сторону! Очко коту.",
            "Ага, попался! В следующий раз смотри не на уши.",
            "Моя взяла! Усы, вы всё видели?",
            "Отвёл глаза! Звание чемпиона остаётся у меня."
      },
      {
            "Ай, ладно, я моргнул! Ты выиграл в гляделки!",
            "Я не моргнул, я… Ладно. Твоя победа!",
            "Ой, моргнул. Даже усы не помогли.",
            "Вот это выдержка! Сдаюсь, надо поморгать.",
            "Ну всё, глаза слипаются. Ты победил!"
      }
   };
   private static final WeakHashMap<BoryaEntity, int[]> TURNS = new WeakHashMap<>();

   private BoryaSpeechGate() {
   }

   static Bubble.Прозвучала latest(Bubble b) {
      List<Bubble.Прозвучала> list = b.прозвучали();
      return list.isEmpty() ? null : list.getFirst();
   }

   public static boolean speak(Bubble b, String text, String mood) {
      if (b != null && text != null && !text.isBlank() && !CoreBugFixHooks.shouldMuteScriptedSpeech()) {
         Bubble.Прозвучала before = latest(b);
         Bubble previous = PENDING.get();
         PENDING.set(b);

         try {
            b.сказать(text, mood);
            return latest(b) != before;
         } finally {
            if (previous == null) {
               PENDING.remove();
            } else {
               PENDING.set(previous);
            }
         }
      } else {
         return false;
      }
   }

   public static boolean block(class_1308 who, Bubble b, Lines.Фраза line, String place) {
      if (CoreBugFixHooks.shouldBlockBubbleLine(who, b, line, place)) {
         return true;
      }

      if (b != null && b == PENDING.get()) {
         if (line == null || line.куски().isEmpty()) {
            return true;
         }

         if (who instanceof BoryaEntity pet && (BoryaCombatHelper.isUnavailable(pet) || pet.злитсяМолчит(null) || pet.молчитБезТебя())) {
            return true;
         }

         if (b.говорит()) {
            b.замолчать();
         }
      }

      return false;
   }

   static String rotate(int[] next, int group) {
      String[] pool = STARE[group];
      int i = next[group];
      next[group] = (i + 1) % pool.length;
      return pool[i];
   }

   public static synchronized String stare(BoryaEntity pet, int group) {
      int[] next = TURNS.computeIfAbsent(pet, k -> new int[]{random(0), random(1), random(2)});
      return rotate(next, group);
   }

   private static int random(int group) {
      return ThreadLocalRandom.current().nextInt(STARE[group].length);
   }
}
