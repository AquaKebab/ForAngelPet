package com.boryaaddon.ai;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class RainWaterHelper {
   private static final String[] RAIN_OBEY_GRUMBLES = new String[]{
      "Уф, лапы промокнут... ладно, ради тебя иду под дождь!",
      "Брр, мокро же! Но раз ты зовёшь — бегу к тебе!",
      "Эх, вся шёрстка намокнет... ладно, иду, с тебя потом рыбка!",
      "Ну зачем под ливень... ладно-ладно, уже бегу!"
   };
   private static final String[] WATER_OBEY_GRUMBLES = new String[]{
      "Брр, вода холодная!! Ладно, плыву к тебе, раз зовёшь!",
      "Я кот, а не выдра... но ради тебя залезу в воду, иду!",
      "Фыр, лапы намочу! Ладно, держись, уже плыву!"
   };
   private static final String[] RAIN_GRUDGE_REMINDERS = new String[]{
      "Кстати, я всё ещё помню, как ты меня под дождь вытащил... хех.",
      "Шёрстка еле сохнет после того дождя — но я не в обиде!",
      "За ту прогулку под ливнем с тебя рыбка, я запомнил!"
   };
   private static final Map<UUID, RainWaterHelper.RainState> STATES = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();

   private RainWaterHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static boolean isFollowingIntoWater(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         RainWaterHelper.RainState var4 = STATES.get(var0.getUUID());
         if (var4 != null && var1.getGameTime() < var4.forcedWaterUntilTick) {
            return true;
         }

         if (var0.switched("ходить за мной")) {
            ServerPlayer var3 = findNearestPlayer(var1, var0, 24.0);
            if (var3 != null && var3.isInWater()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean tryHandleRainOrWaterCall(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String[] var4) {
      if (var0 != null && var1 != null && var2 != null) {
         long var5 = var1.getGameTime();
         RainWaterHelper.RainState var7 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new RainWaterHelper.RainState());
         if (!var2.isInWater() && (var3 == null || !var3.contains("в воду") && !var3.contains("плыви"))) {
            boolean var8 = var1.isBrightOutside() && (var0.погода().снаружиДождь() || var1.isRainingAt(var2.blockPosition()));
            if (var8) {
               var7.forcedRainUntilTick = var5 + 900L;
               var7.callerId = var2.getUUID();
               if (!var7.owesGrudge) {
                  var7.owesGrudge = true;
                  var7.remindGrudgeAtTick = var5 + 1800L + RNG.nextInt(1200);
               }

               if (var5 >= var7.nextRainLineTick) {
                  var7.nextRainLineTick = var5 + 500L;
                  AddonSpeech.speakExact(var0, RAIN_OBEY_GRUMBLES[RNG.nextInt(RAIN_OBEY_GRUMBLES.length)], "ворчит", 12, null, var2.getEyePosition());
                  return true;
               }
            }

            return false;
         } else {
            var7.forcedWaterUntilTick = var5 + 500L;
            var7.forcedRainUntilTick = Math.max(var7.forcedRainUntilTick, var5 + 500L);
            if (var5 >= var7.nextWaterLineTick) {
               var7.nextWaterLineTick = var5 + 500L;
               AddonSpeech.speakExact(var0, WATER_OBEY_GRUMBLES[RNG.nextInt(WATER_OBEY_GRUMBLES.length)], "ворчит", 12, null, var2.getEyePosition());
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean shouldOverrideRainHide(BoryaEntity var0) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var1)) {
         return false;
      }

      if (BoryaOrderController.hasActivePlayerOrder(var0)) {
         return true;
      }

      RainWaterHelper.RainState var3 = STATES.get(var0.getUUID());
      return var3 != null && var1.getGameTime() < var3.forcedRainUntilTick;
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      RainWaterHelper.RainState var4 = STATES.get(var0.getUUID());
      if (var4 != null && var4.owesGrudge) {
         if (var2 >= var4.remindGrudgeAtTick && !var0.неДоРазговоров() && !BoryaCombatHelper.isUnavailable(var0)) {
            if (!var1.isBrightOutside()) {
               ServerPlayer var5 = findNearestPlayer(var1, var0, 12.0);
               if (var5 != null) {
                  var4.owesGrudge = false;
                  AddonSpeech.speakExact(var0, RAIN_GRUDGE_REMINDERS[RNG.nextInt(RAIN_GRUDGE_REMINDERS.length)], "спокойно", 4, null, var5.getEyePosition());
               }
            }
         }
      }
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (var8.isAlive() && !var8.isSpectator()) {
            double var9 = var1.distanceToSqr(var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static final class RainState {
      long forcedRainUntilTick;
      long forcedWaterUntilTick;
      long nextRainLineTick;
      long nextWaterLineTick;
      boolean owesGrudge;
      long remindGrudgeAtTick;
      UUID callerId;
   }
}
