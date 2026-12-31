package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_7923;
import net.minecraft.class_9817;
import net.minecraft.class_2338.class_2339;

public final class BoryaHuntConfirmHelper {
   public static final String WHEEL_YES_ID = "addon_hunt_yes";
   public static final String WHEEL_NO_ID = "addon_hunt_no";
   private static final long ASK_TIMEOUT_TICKS = 500L;
   private static final long APPROVED_DURATION_TICKS = 1800L;
   private static final long DECLINED_COOLDOWN_TICKS = 3600L;
   private static final long IGNORE_COOLDOWN_TICKS = 600L;
   private static final Map<UUID, BoryaHuntConfirmHelper.PendingHuntAsk> PENDING_BY_BORYA = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> APPROVED_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> DECLINED_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ASK_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
   private static final Map<String, Integer> LAST_LINE_IDX = new ConcurrentHashMap<>();

   private BoryaHuntConfirmHelper() {
   }

   public static void clearAll() {
      PENDING_BY_BORYA.clear();
      APPROVED_UNTIL.clear();
      DECLINED_UNTIL.clear();
      ASK_COOLDOWN_UNTIL.clear();
      LAST_LINE_IDX.clear();
   }

   private static String pickVaried(class_3218 var0, String var1, String[] var2) {
      if (var2 != null && var2.length != 0) {
         int var3 = LAST_LINE_IDX.getOrDefault(var1, -1);
         int var4 = var0.method_8409().method_43048(var2.length);
         if (var2.length > 1 && var4 == var3) {
            var4 = (var4 + 1) % var2.length;
         }

         LAST_LINE_IDX.put(var1, var4);
         return var2[var4];
      } else {
         return "";
      }
   }

   private static boolean isFarmContext(class_3218 var0, BoryaEntity var1, class_1309 var2) {
      if (var0 != null && var2 != null) {
         if (var2.method_16914()) {
            return true;
         } else if (var2 instanceof class_9817 var3 && var3.method_60953()) {
            return true;
         } else {
            class_2338 var10 = var2.method_24515();
            if (var1 != null && TargetedMineLogic.isNearHome(var1, var10)) {
               return true;
            }

            int var4 = 0;
            class_2339 var5 = new class_2339();

            for (int var6 = -4; var6 <= 4; var6++) {
               for (int var7 = -1; var7 <= 2; var7++) {
                  for (int var8 = -4; var8 <= 4; var8++) {
                     var5.method_10103(var10.method_10263() + var6, var10.method_10264() + var7, var10.method_10260() + var8);
                     if (var0.method_8477(var5)) {
                        class_2680 var9 = var0.method_8320(var5);
                        if (var9.method_26164(class_3481.field_25147)) {
                           return true;
                        }

                        if (var9.method_26164(class_3481.field_16584) || var9.method_26164(class_3481.field_15504)) {
                           if (++var4 >= 4) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }

            List var11 = var0.method_8390(class_1429.class, var2.method_5829().method_1014(6.0), var0x -> var0x != null && var0x.method_5805());
            return var11.size() >= 4;
         }
      } else {
         return false;
      }
   }

   public static boolean isHuntQuestionId(String var0) {
      return "addon_hunt_yes".equals(var0) || "addon_hunt_no".equals(var0);
   }

   public static boolean shouldAllowPeacefulHuntNow(class_3218 var0, class_3222 var1, class_1309 var2) {
      if (var0 == null || var1 == null || var2 == null || var1.method_7325() || !CoreBugFixHooks.canBoryaFight()) {
         return false;
      }

      if (!CoopHuntHelper.isPeacefulAssistTarget(var2)) {
         return false;
      }

      long var3 = var0.method_8510();
      UUID var5 = var1.method_5667();
      if (var3 < APPROVED_UNTIL.getOrDefault(var5, 0L)) {
         return true;
      }

      if (var3 < DECLINED_UNTIL.getOrDefault(var5, 0L)) {
         return false;
      }

      BoryaEntity var6 = findAvailableBoryaForPlayer(var0, var1, 22.0);
      if (var6 == null) {
         return false;
      }

      BoryaHuntConfirmHelper.PendingHuntAsk var7 = PENDING_BY_BORYA.get(var6.method_5667());
      if (var7 != null && var3 < var7.expiresAtTick) {
         return false;
      }

      if (var7 != null) {
         PENDING_BY_BORYA.remove(var6.method_5667());
      }

      if (var3 < ASK_COOLDOWN_UNTIL.getOrDefault(var5, 0L)) {
         return false;
      }

      AddonBoryaState.Data var8 = AddonBoryaState.of(var6);
      if (!Wheel.ждётОтвета(var6)
         && (var6.голод() == null || !var6.голод().ждётОтвета())
         && (var8 == null || var8.craftAskUntilTick <= var3 || var8.craftAskReply != null)) {
         String var9 = entityPath(var2);
         String var10 = russianPluralForMob(var9);
         boolean var11 = isFarmContext(var0, var6, var2);
         BoryaHuntConfirmHelper.PendingHuntAsk var12 = new BoryaHuntConfirmHelper.PendingHuntAsk(
            var6.method_5667(), var5, var2.method_5667(), var9, var10, var11, var3 + 500L
         );
         PENDING_BY_BORYA.put(var6.method_5667(), var12);
         ASK_COOLDOWN_UNTIL.put(var5, var3 + 500L + 600L);

         try {
            if (var6.eyes() != null) {
               var6.eyes().смотреть(var1.method_33571(), false);
            }
         } catch (Throwable var14) {
         }

         var0.method_8396(null, var6.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.45F, 1.12F);
         String[] var13 = var11
            ? new String[]{
               "О, это же животные рядом с базой — помочь с ними или не трогать? (R: Да/Нет)",
               "Хочешь, помогу собрать добычу с " + var10 + " или это твоя ферма?",
               "Мне подключаться к " + var10 + " или лучше их не трогать?"
            }
            : new String[]{
               "О, охота на " + var10 + "! Мне помочь или сам справишься?",
               "Помочь добыть " + var10 + " рядом? (скажи «да» или выбери на R)",
               "Хочешь, присоединюсь и загоню " + var10 + "?",
               "Добываем " + var10 + " вместе или мне постоять в сторонке?",
               "Нужна помощь с охотой на " + var10 + "?"
            };
         AddonSpeech.speakExact(var6, pickVaried(var0, var11 ? "hunt_ask_farm" : "hunt_ask_wild", var13), "вопрос", 8, null, var1.method_33571());
         return false;
      } else {
         return false;
      }
   }

   public static boolean hasPendingAsk(BoryaEntity var0, class_3222 var1) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2) {
         BoryaHuntConfirmHelper.PendingHuntAsk var4 = PENDING_BY_BORYA.get(var0.method_5667());
         if (var4 == null) {
            return false;
         } else if (var2.method_8510() >= var4.expiresAtTick) {
            PENDING_BY_BORYA.remove(var0.method_5667());
            return false;
         } else {
            return var1.method_5667().equals(var4.playerUuid);
         }
      } else {
         return false;
      }
   }

   public static String getPendingMobPlural(BoryaEntity var0) {
      if (var0 == null) {
         return "животных";
      }

      BoryaHuntConfirmHelper.PendingHuntAsk var1 = PENDING_BY_BORYA.get(var0.method_5667());
      return var1 != null ? var1.ruPluralName : "животных";
   }

   public static boolean isPendingNearFarm(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaHuntConfirmHelper.PendingHuntAsk var1 = PENDING_BY_BORYA.get(var0.method_5667());
      return var1 != null && var1.nearFarm;
   }

   public static boolean handleWheelAnswer(class_3222 var0, boolean var1) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var2) {
         BoryaEntity var4 = findPendingBoryaForPlayer(var2, var0);
         if (var4 == null) {
            var4 = BoryaMultiplayerHelper.findOwnedBorya(var2, var0, 32.0);
         }

         return var4 == null ? false : resolveAnswer(var2, var0, var4, var1);
      } else {
         return false;
      }
   }

   public static boolean isPendingChatReply(class_3218 var0, class_3222 var1, String var2) {
      if (var0 == null || var1 == null || var2 == null || var2.isBlank()) {
         return false;
      } else {
         return findPendingBoryaForPlayer(var0, var1) == null ? false : isYesReply(var2) || isNoReply(var2);
      }
   }

   public static boolean tryHandleChatReply(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = findPendingBoryaForPlayer(var0, var1);
         if (var3 == null) {
            return false;
         } else if (isYesReply(var2)) {
            return resolveAnswer(var0, var1, var3, true);
         } else {
            return isNoReply(var2) ? resolveAnswer(var0, var1, var3, false) : false;
         }
      } else {
         return false;
      }
   }

   private static boolean isYesReply(String var0) {
      return var0.equals("да")
         || var0.equals("ага")
         || var0.equals("давай")
         || var0.equals("помоги")
         || var0.equals("да помоги")
         || var0.contains("помоги поохотиться")
         || var0.contains("охоться со мной");
   }

   private static boolean isNoReply(String var0) {
      return var0.equals("нет")
         || var0.equals("неа")
         || var0.equals("не надо")
         || var0.equals("не трогай")
         || var0.contains("не трогай ферму")
         || var0.contains("не трогай животных")
         || var0.contains("сам разберусь");
   }

   private static boolean resolveAnswer(class_3218 var0, class_3222 var1, BoryaEntity var2, boolean var3) {
      BoryaHuntConfirmHelper.PendingHuntAsk var4 = PENDING_BY_BORYA.remove(var2.method_5667());
      long var5 = var0.method_8510();
      UUID var7 = var1.method_5667();
      boolean var8 = var4 != null && var4.nearFarm;
      if (!var3) {
         APPROVED_UNTIL.remove(var7);
         DECLINED_UNTIL.put(var7, var5 + 3600L);
         CoopHuntHelper.cancelHunt(var2);

         try {
            if (var2.eyes() != null) {
               var2.eyes().смотреть(var1.method_33571(), false);
            }
         } catch (Throwable var14) {
         }

         String[] var16 = var8
            ? new String[]{
               "Понял, животных в загоне не трогаю!",
               "Ладно, ферму не трогаю — пусть спокойно пасутся.",
               "Хорошо, твоих животных пальцем не трону!",
               "Принял, с базовыми животными аккуратнее!"
            }
            : new String[]{
               "Ладно, не лезу — охоться сам, я прикрою!",
               "Понял, их не трогаю, постою в сторонке.",
               "Хорошо, лапы прочь! Если передумаешь — позови.",
               "Окей, сам разберёшься, а я пока погляжу вокруг!",
               "Договорились, не мешаю тебе!"
            };
         AddonSpeech.speakExact(var2, pickVaried(var0, var8 ? "hunt_no_farm" : "hunt_no_wild", var16), "спокойно", 3, null, var1.method_33571());
         return true;
      } else {
         DECLINED_UNTIL.remove(var7);
         APPROVED_UNTIL.put(var7, var5 + 1800L);

         try {
            if (var2.eyes() != null) {
               var2.eyes().смотреть(var1.method_33571(), false);
            }
         } catch (Throwable var15) {
         }

         var0.method_8396(null, var2.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.55F, 1.15F);
         String var9 = var4 != null ? var4.ruPluralName : "животных";
         String[] var10 = new String[]{
            "Погнали! Помогу добыть " + var9 + "!",
            "Понял, подключаюсь к охоте на " + var9 + "!",
            "Уже бегу! Вдвоём быстрее справимся!",
            "Ага, сейчас загоню " + var9 + " рядом!",
            "Принято, охотимся вместе!"
         };
         AddonSpeech.speakExact(var2, pickVaried(var0, "hunt_yes", var10), "радость", 9, null, var1.method_33571());
         class_1309 var11 = null;
         if (var4 != null && var4.targetUuid != null) {
            class_1297 var12 = var0.method_14190(var4.targetUuid);
            if (var12 instanceof class_1309 var13 && var13.method_5805() && !var12.method_31481()) {
               var11 = var13;
            }
         }

         if (var11 == null && var4 != null && var4.targetEntityPath != null && !var4.targetEntityPath.isEmpty()) {
            List var17 = var0.method_8390(
               class_1429.class,
               var1.method_5829().method_1014(18.0),
               var1x -> var1x != null && var1x.method_5805() && !var1x.method_6109() && var4.targetEntityPath.equals(entityPath(var1x))
            );
            if (!var17.isEmpty()) {
               var11 = (class_1309)var17.get(0);
            }
         }

         if (var11 != null) {
            CoopHuntHelper.onPlayerDamagedPeacefulMob(var0, var1, var11);
         }

         return true;
      }
   }

   private static BoryaEntity findPendingBoryaForPlayer(class_3218 var0, class_3222 var1) {
      long var2 = var0.method_8510();
      UUID var4 = var1.method_5667();

      for (Entry var6 : PENDING_BY_BORYA.entrySet()) {
         BoryaHuntConfirmHelper.PendingHuntAsk var7 = (BoryaHuntConfirmHelper.PendingHuntAsk)var6.getValue();
         if (var2 >= var7.expiresAtTick) {
            PENDING_BY_BORYA.remove(var6.getKey());
         } else if (var4.equals(var7.playerUuid)
            && var0.method_14190(var7.boryaUuid) instanceof BoryaEntity var9
            && var9.method_5805()
            && !var9.погиб()
            && !var9.вОбмороке()) {
            return var9;
         }
      }

      return null;
   }

   private static BoryaEntity findAvailableBoryaForPlayer(class_3218 var0, class_3222 var1, double var2) {
      List var4 = var0.method_8390(
         BoryaEntity.class,
         var1.method_5829().method_1014(var2),
         var1x -> var1x != null
            && var1x.method_5805()
            && !BoryaCombatHelper.isUnavailable(var1x)
            && !var1x.method_5765()
            && !var1x.method_6113()
            && !BoryaFollowHelper.isStayMode(var1x)
            && !BoryaSmartBrain.isExplicitStayMode(var1x)
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var1x)
            && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1x, var1)
      );
      if (var4.isEmpty()) {
         return null;
      }

      BoryaEntity var5 = null;
      double var6 = Double.MAX_VALUE;

      for (BoryaEntity var9 : var4) {
         double var10 = var9.method_5858(var1);
         if (var10 < var6) {
            var6 = var10;
            var5 = var9;
         }
      }

      return var5;
   }

   private static String entityPath(class_1297 var0) {
      if (var0 == null) {
         return "";
      }

      class_2960 var1 = class_7923.field_41177.method_10221(var0.method_5864());
      return var1 != null ? var1.method_12832() : "";
   }

   private static String russianPluralForMob(String var0) {
      if (var0 == null) {
         return "животных";
      }

      return switch (var0) {
         case "cow", "mooshroom" -> "коров";
         case "pig" -> "свиней";
         case "sheep" -> "овец";
         case "chicken" -> "куриц";
         case "rabbit" -> "кроликов";
         case "goat" -> "коз";
         case "hoglin" -> "хоглинов";
         case "cod", "salmon", "tropical_fish" -> "рыб";
         case "squid", "glow_squid" -> "спрутов";
         default -> "животных";
      };
   }

   private static final class PendingHuntAsk {
      final UUID boryaUuid;
      final UUID playerUuid;
      final UUID targetUuid;
      final String targetEntityPath;
      final String ruPluralName;
      final boolean nearFarm;
      final long expiresAtTick;

      PendingHuntAsk(UUID var1, UUID var2, UUID var3, String var4, String var5, boolean var6, long var7) {
         this.boryaUuid = var1;
         this.playerUuid = var2;
         this.targetUuid = var3;
         this.targetEntityPath = var4;
         this.ruPluralName = var5;
         this.nearFarm = var6;
         this.expiresAtTick = var7;
      }
   }
}
