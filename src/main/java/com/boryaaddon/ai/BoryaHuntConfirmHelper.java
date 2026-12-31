package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Leashable;
import net.minecraft.core.BlockPos.MutableBlockPos;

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

   private static String pickVaried(ServerLevel var0, String var1, String[] var2) {
      if (var2 != null && var2.length != 0) {
         int var3 = LAST_LINE_IDX.getOrDefault(var1, -1);
         int var4 = var0.getRandom().nextInt(var2.length);
         if (var2.length > 1 && var4 == var3) {
            var4 = (var4 + 1) % var2.length;
         }

         LAST_LINE_IDX.put(var1, var4);
         return var2[var4];
      } else {
         return "";
      }
   }

   private static boolean isFarmContext(ServerLevel var0, BoryaEntity var1, LivingEntity var2) {
      if (var0 != null && var2 != null) {
         if (var2.hasCustomName()) {
            return true;
         } else if (var2 instanceof Leashable var3 && var3.isLeashed()) {
            return true;
         } else {
            BlockPos var10 = var2.blockPosition();
            if (var1 != null && TargetedMineLogic.isNearHome(var1, var10)) {
               return true;
            }

            int var4 = 0;
            MutableBlockPos var5 = new MutableBlockPos();

            for (int var6 = -4; var6 <= 4; var6++) {
               for (int var7 = -1; var7 <= 2; var7++) {
                  for (int var8 = -4; var8 <= 4; var8++) {
                     var5.set(var10.getX() + var6, var10.getY() + var7, var10.getZ() + var8);
                     if (var0.isLoaded(var5)) {
                        BlockState var9 = var0.getBlockState(var5);
                        if (var9.is(BlockTags.FENCE_GATES)) {
                           return true;
                        }

                        if (var9.is(BlockTags.FENCES) || var9.is(BlockTags.WALLS)) {
                           if (++var4 >= 4) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }

            List var11 = var0.getEntitiesOfClass(Animal.class, var2.getBoundingBox().inflate(6.0), var0x -> var0x != null && var0x.isAlive());
            return var11.size() >= 4;
         }
      } else {
         return false;
      }
   }

   public static boolean isHuntQuestionId(String var0) {
      return "addon_hunt_yes".equals(var0) || "addon_hunt_no".equals(var0);
   }

   public static boolean shouldAllowPeacefulHuntNow(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      if (var0 == null || var1 == null || var2 == null || var1.isSpectator() || !CoreBugFixHooks.canBoryaFight()) {
         return false;
      }

      if (!CoopHuntHelper.isPeacefulAssistTarget(var2)) {
         return false;
      }

      long var3 = var0.getGameTime();
      UUID var5 = var1.getUUID();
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

      BoryaHuntConfirmHelper.PendingHuntAsk var7 = PENDING_BY_BORYA.get(var6.getUUID());
      if (var7 != null && var3 < var7.expiresAtTick) {
         return false;
      }

      if (var7 != null) {
         PENDING_BY_BORYA.remove(var6.getUUID());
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
            var6.getUUID(), var5, var2.getUUID(), var9, var10, var11, var3 + 500L
         );
         PENDING_BY_BORYA.put(var6.getUUID(), var12);
         ASK_COOLDOWN_UNTIL.put(var5, var3 + 500L + 600L);

         try {
            if (var6.eyes() != null) {
               var6.eyes().смотреть(var1.getEyePosition(), false);
            }
         } catch (Throwable var14) {
         }

         var0.playSound(null, var6.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.45F, 1.12F);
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
         AddonSpeech.speakExact(var6, pickVaried(var0, var11 ? "hunt_ask_farm" : "hunt_ask_wild", var13), "вопрос", 8, null, var1.getEyePosition());
         return false;
      } else {
         return false;
      }
   }

   public static boolean hasPendingAsk(BoryaEntity var0, ServerPlayer var1) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var2) {
         BoryaHuntConfirmHelper.PendingHuntAsk var4 = PENDING_BY_BORYA.get(var0.getUUID());
         if (var4 == null) {
            return false;
         } else if (var2.getGameTime() >= var4.expiresAtTick) {
            PENDING_BY_BORYA.remove(var0.getUUID());
            return false;
         } else {
            return var1.getUUID().equals(var4.playerUuid);
         }
      } else {
         return false;
      }
   }

   public static String getPendingMobPlural(BoryaEntity var0) {
      if (var0 == null) {
         return "животных";
      }

      BoryaHuntConfirmHelper.PendingHuntAsk var1 = PENDING_BY_BORYA.get(var0.getUUID());
      return var1 != null ? var1.ruPluralName : "животных";
   }

   public static boolean isPendingNearFarm(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaHuntConfirmHelper.PendingHuntAsk var1 = PENDING_BY_BORYA.get(var0.getUUID());
      return var1 != null && var1.nearFarm;
   }

   public static boolean handleWheelAnswer(ServerPlayer var0, boolean var1) {
      if (var0 != null && var0.level() instanceof ServerLevel var2) {
         BoryaEntity var4 = findPendingBoryaForPlayer(var2, var0);
         if (var4 == null) {
            var4 = BoryaMultiplayerHelper.findOwnedBorya(var2, var0, 32.0);
         }

         return var4 == null ? false : resolveAnswer(var2, var0, var4, var1);
      } else {
         return false;
      }
   }

   public static boolean isPendingChatReply(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 == null || var1 == null || var2 == null || var2.isBlank()) {
         return false;
      } else {
         return findPendingBoryaForPlayer(var0, var1) == null ? false : isYesReply(var2) || isNoReply(var2);
      }
   }

   public static boolean tryHandleChatReply(ServerLevel var0, ServerPlayer var1, String var2) {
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

   private static boolean resolveAnswer(ServerLevel var0, ServerPlayer var1, BoryaEntity var2, boolean var3) {
      BoryaHuntConfirmHelper.PendingHuntAsk var4 = PENDING_BY_BORYA.remove(var2.getUUID());
      long var5 = var0.getGameTime();
      UUID var7 = var1.getUUID();
      boolean var8 = var4 != null && var4.nearFarm;
      if (!var3) {
         APPROVED_UNTIL.remove(var7);
         DECLINED_UNTIL.put(var7, var5 + 3600L);
         CoopHuntHelper.cancelHunt(var2);

         try {
            if (var2.eyes() != null) {
               var2.eyes().смотреть(var1.getEyePosition(), false);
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
         AddonSpeech.speakExact(var2, pickVaried(var0, var8 ? "hunt_no_farm" : "hunt_no_wild", var16), "спокойно", 3, null, var1.getEyePosition());
         return true;
      } else {
         DECLINED_UNTIL.remove(var7);
         APPROVED_UNTIL.put(var7, var5 + 1800L);

         try {
            if (var2.eyes() != null) {
               var2.eyes().смотреть(var1.getEyePosition(), false);
            }
         } catch (Throwable var15) {
         }

         var0.playSound(null, var2.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.55F, 1.15F);
         String var9 = var4 != null ? var4.ruPluralName : "животных";
         String[] var10 = new String[]{
            "Погнали! Помогу добыть " + var9 + "!",
            "Понял, подключаюсь к охоте на " + var9 + "!",
            "Уже бегу! Вдвоём быстрее справимся!",
            "Ага, сейчас загоню " + var9 + " рядом!",
            "Принято, охотимся вместе!"
         };
         AddonSpeech.speakExact(var2, pickVaried(var0, "hunt_yes", var10), "радость", 9, null, var1.getEyePosition());
         LivingEntity var11 = null;
         if (var4 != null && var4.targetUuid != null) {
            Entity var12 = var0.getEntity(var4.targetUuid);
            if (var12 instanceof LivingEntity var13 && var13.isAlive() && !var12.isRemoved()) {
               var11 = var13;
            }
         }

         if (var11 == null && var4 != null && var4.targetEntityPath != null && !var4.targetEntityPath.isEmpty()) {
            List var17 = var0.getEntitiesOfClass(
               Animal.class,
               var1.getBoundingBox().inflate(18.0),
               var1x -> var1x != null && var1x.isAlive() && !var1x.isBaby() && var4.targetEntityPath.equals(entityPath(var1x))
            );
            if (!var17.isEmpty()) {
               var11 = (LivingEntity)var17.get(0);
            }
         }

         if (var11 != null) {
            CoopHuntHelper.onPlayerDamagedPeacefulMob(var0, var1, var11);
         }

         return true;
      }
   }

   private static BoryaEntity findPendingBoryaForPlayer(ServerLevel var0, ServerPlayer var1) {
      long var2 = var0.getGameTime();
      UUID var4 = var1.getUUID();

      for (Entry var6 : PENDING_BY_BORYA.entrySet()) {
         BoryaHuntConfirmHelper.PendingHuntAsk var7 = (BoryaHuntConfirmHelper.PendingHuntAsk)var6.getValue();
         if (var2 >= var7.expiresAtTick) {
            PENDING_BY_BORYA.remove(var6.getKey());
         } else if (var4.equals(var7.playerUuid)
            && var0.getEntity(var7.boryaUuid) instanceof BoryaEntity var9
            && var9.isAlive()
            && !var9.погиб()
            && !var9.вОбмороке()) {
            return var9;
         }
      }

      return null;
   }

   private static BoryaEntity findAvailableBoryaForPlayer(ServerLevel var0, ServerPlayer var1, double var2) {
      List var4 = var0.getEntitiesOfClass(
         BoryaEntity.class,
         var1.getBoundingBox().inflate(var2),
         var1x -> var1x != null
            && var1x.isAlive()
            && !BoryaCombatHelper.isUnavailable(var1x)
            && !var1x.isPassenger()
            && !var1x.isSleeping()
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
         double var10 = var9.distanceToSqr(var1);
         if (var10 < var6) {
            var6 = var10;
            var5 = var9;
         }
      }

      return var5;
   }

   private static String entityPath(Entity var0) {
      if (var0 == null) {
         return "";
      }

      Identifier var1 = BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType());
      return var1 != null ? var1.getPath() : "";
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
