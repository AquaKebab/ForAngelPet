package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.server.MinecraftServer;

public final class BoryaPetHelper {
   private static final int DURATION_TICKS = 6000;
   private static final long BUFF_COOLDOWN = 1800L;
   private static final long XP_COOLDOWN = 400L;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaPetHelper.PetSession> SESSIONS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_BUFF_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_XP_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_TOUCH_VOICE = new ConcurrentHashMap<>();
   private static final String[] PURR_LINES = new String[]{
      "Мррр! Вот тут за ушком самое то, не останавливайся!",
      "Мурр, хорошо так!",
      "Мррр, ты классный друг!",
      "Хехе, ну всё, я растаял, можно ещё чуть-чуть?",
      "Мур-мур! Люблю, когда ты меня гладишь!",
      "Мрр, у тебя тёплые руки. Хорошо!",
      "Ой, глаза сами закрываются. Мурр!",
      "Я вообще-то серьёзный кот. Ладно, ещё чуть-чуть погладь!"
   };
   private static final String[] FINISH_LINES = new String[]{
      "Фух, зарядился теплом на весь день!",
      "Спасибо, это было так приятно! Я снова бодрый!",
      "Мурр, теперь у меня сил хоть отбавляй!",
      "Хорошо! Ты самый добрый на свете!"
   };

   private BoryaPetHelper() {
   }

   public static void clearAll() {
      SESSIONS.clear();
      LAST_BUFF_TICK.clear();
      LAST_XP_TICK.clear();
      LAST_TOUCH_VOICE.clear();
   }

   public static void pruneStaleSessions(ServerLevel var0, long var1) {
      if (!SESSIONS.isEmpty() && var0 != null) {
         SESSIONS.entrySet().removeIf(var3 -> {
            BoryaPetHelper.PetSession var4 = var3.getValue();
            if (var4 == null) {
               return true;
            }

            boolean var5 = var1 > var4.startTick + 6000L + 40L || var1 < var4.startTick - 20L;
            return var5 ? true : !(var0.getEntity(var3.getKey()) instanceof BoryaEntity var7 && var7.isAlive() && !var7.isRemoved());
         });
      }
   }

   public static boolean isPettingActive(BoryaEntity var0) {
      return var0 != null && SESSIONS.containsKey(var0.getUUID());
   }

   public static boolean isAnyPetSessionActive(BoryaEntity var0) {
      return var0 != null && SESSIONS.containsKey(var0.getUUID());
   }

   public static boolean hasSkillUnlocked() {
      return true;
   }

   public static long getRemainingCooldownTicks(BoryaEntity var0, long var1) {
      return 0L;
   }

   public static String formatCooldown(long var0) {
      long var2 = Math.max(1L, (var0 + 19L) / 20L);
      long var4 = var2 / 60L;
      long var6 = var2 % 60L;
      if (var4 > 0L && var6 > 0L) {
         return var4 + " мин " + var6 + " сек";
      } else {
         return var4 > 0L ? var4 + " мин" : var2 + " сек";
      }
   }

   public static boolean tryStartPet(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (!var0.isAlive() || var0.погиб() || var0.вОбмороке() || var0.isSleeping()) {
         return false;
      }

      if (!var0.isFallFlying() && !var2.isFallFlying()) {
         long var4 = var1.getGameTime();
         pruneStaleSessions(var1, var4);
         BoryaPetHelper.PetSession var6 = SESSIONS.get(var0.getUUID());
         if (var6 != null && var2.getUUID().equals(var6.playerUuid)) {
            endSession(var0, var1, var6, var4, var6.strokeCount >= 3);
            return true;
         }

         if (var6 != null) {
            return true;
         }

         if (hasImmediateDanger(var1, var0, var2)) {
            if (var3) {
               AddonSpeech.speakExact(var0, "Сейчас тут опасно, давай сначала разберёмся с мобами!", "испуг", 5, null, var2.getEyePosition());
            }

            return var3;
         } else {
            double var7 = var0.distanceToSqr(var2);
            if (var7 > 576.0) {
               if (var3) {
                  AddonSpeech.speakExact(var0, "Я далековато! Подойди поближе, чтобы погладить меня!", "вопрос", 6, null, var2.getEyePosition());
               }

               return var3;
            } else {
               CoreBugFixHooks.cancelAllPhase8Tasks(var0);
               PortalAndDimensionHelper.interruptCompetingTasks(var0);
               PortalAndDimensionHelper.markPlayerCommandPriority(var0, var4, 6040L);
               CreeperRepairHelper.cancelRepair(var0);
               BoryaFriendAnimHelper.cancel(var0);
               BoryaAfkAnimHelper.cancel(var0);
               BoryaPetHelper.PetSession var9 = new BoryaPetHelper.PetSession();
               var9.playerUuid = var2.getUUID();
               var9.startTick = var4;
               var9.strokeCount = 0;
               var9.gaveRewards = false;
               SESSIONS.put(var0.getUUID(), var9);
               var0.stop();
               var0.getNavigation().stop();
               var0.setTarget(null);
               facePlayerSmooth(var0, var2, 0.55F);
               var0.eyes().смотреть(var2.getEyePosition(), true);
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.58F, 1.08F);
               BoryaPetNetwork.broadcastScene(var1, var0.getId(), var2.getUUID(), true, 6000);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaPetHelper.PetSession var2 = SESSIONS.get(var0.getUUID());
         if (var2 != null) {
            long var3 = var1.getGameTime();
            ServerPlayer var5 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var2.playerUuid) : null;
            if (var5 != null
               && var5.isAlive()
               && !var5.hasDisconnected()
               && var5.level() == var1
               && var0.isAlive()
               && !var0.погиб()
               && !var0.вОбмороке()) {
               long var6 = var3 - var2.startTick;
               if (var5.distanceToSqr(var0) > 144.0 || var6 >= 6000L || var3 % 12L == 0L && hasImmediateDanger(var1, var0, var5)) {
                  endSession(var0, var1, var2, var3, var2.strokeCount >= 3);
               } else {
                  var0.stop();
                  var0.setTarget(null);
                  Vec3 var8 = var0.getDeltaMovement();
                  var0.setDeltaMovement(var8.x * 0.4, Math.min(0.0, var8.y), var8.z * 0.4);
                  facePlayerSmooth(var0, var5, 0.24F);
                  if (var6 % 16L == 0L) {
                     var0.eyes().смотреть(var5.getEyePosition(), true);
                  }
               }
            } else {
               endSession(var0, var1, var2, var3, false);
            }
         }
      }
   }

   private static void grantPetRewards(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      long var5 = LAST_XP_TICK.getOrDefault(var0.getUUID(), -99999L);
      boolean var7 = var3 - var5 >= 400L;
      long var8 = LAST_BUFF_TICK.getOrDefault(var0.getUUID(), -99999L);
      boolean var10 = var3 - var8 >= 1800L;
      if (var7 || var10) {
         BoryaDiaryData.onPetInteraction(var1, var2);
         if (var10) {
            LAST_BUFF_TICK.put(var0.getUUID(), var3);

            try {
               double var11 = var0.meters().value("отношения");
               var0.meters().set("отношения", Math.min(10.0, var11 + 0.4));
               double var13 = var0.meters().value("энергия");
               var0.meters().set("энергия", Math.min(10.0, var13 + 0.6));
               double var15 = var0.meters().value("желание внимания");
               var0.meters().set("желание внимания", Math.max(0.0, var15 - 2.0));
            } catch (Throwable var17) {
            }

            var0.heal(2.0F);
            var2.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, true));
         }

         if (var7) {
            LAST_XP_TICK.put(var0.getUUID(), var3);
            MinecraftServer var18 = var1.getServer();
            if (var18 != null) {
               AddonSkillsData var12 = AddonSkillsData.get(var18);
               AddonSkillsData.BranchState var19 = var12.state(AddonBranch.FRIEND);
               if (var19 != null && var19.discovered) {
                  var12.addXp(var18, AddonBranch.FRIEND, 20);
                  var2.displayClientMessage(Component.literal("§d❤ §fДружба §a+20 XP"), true);
               } else {
                  int var14 = var12.recordObservation(AddonBranch.FRIEND, 4, true);
                  if (var14 >= 8) {
                     var12.discoverBranch(var18, AddonBranch.FRIEND);
                     var2.displayClientMessage(Component.literal("§d❤ §aОткрыта ветка «Дружба»! Нажми K"), true);
                  } else {
                     var2.displayClientMessage(Component.literal("§d❤ §fБоря привязывается к тебе... §e(" + Math.min(8, var14) + "/8 до ветки Дружба)"), true);
                  }
               }
            }
         }

         var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.92, var0.getZ(), 7, 0.34, 0.22, 0.34, 0.03);
      }
   }

   private static void endSession(BoryaEntity var0, ServerLevel var1, BoryaPetHelper.PetSession var2, long var3, boolean var5) {
      SESSIONS.remove(var0.getUUID());
      BoryaPetNetwork.broadcastScene(var1, var0.getId(), var2.playerUuid, false, 0);
      if (var5 && var0.isAlive()) {
         ServerPlayer var6 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var2.playerUuid) : null;
         Vec3 var7 = var6 != null ? var6.getEyePosition() : var0.getEyePosition();
         AddonSpeech.speakExact(var0, FINISH_LINES[RNG.nextInt(FINISH_LINES.length)], "радость", 9, null, var7);
         BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var6);
      }
   }

   public static void cancelForBorya(BoryaEntity var0) {
      if (var0 != null) {
         BoryaPetHelper.PetSession var1 = SESSIONS.remove(var0.getUUID());
         if (var1 != null && var0.level() instanceof ServerLevel var2) {
            BoryaPetNetwork.broadcastScene(var2, var0.getId(), var1.playerUuid, false, 0);
         }
      }
   }

   public static void cancelForTransition(BoryaEntity var0) {
      cancelForBorya(var0);
   }

   public static void onTouchInteraction(ServerPlayer var0, int var1, int var2) {
      if (var0 != null && var0.level() instanceof ServerLevel var3) {
         if (var3.getEntity(var1) instanceof BoryaEntity var14 && var14.isAlive()) {
            BoryaPetHelper.PetSession var15 = SESSIONS.get(var14.getUUID());
            if (var15 != null && var0.getUUID().equals(var15.playerUuid)) {
               long var6 = var3.getGameTime();
               var15.strokeCount++;
               BoryaReactionAnimHelper.playEyeTrickSilent(var14, 9, 3.0F);

               double var8 = switch (var2) {
                  case 7, 8 -> var14.getY() + (var14.isPassenger() ? 0.8 : 1.12);
                  case 9, 10 -> var14.getY() + (var14.isPassenger() ? 0.4 : 0.48);
                  default -> var14.getY() + (var14.isPassenger() ? 1.45 : 1.92);
                  case 12, 13 -> var14.getY() + (var14.isPassenger() ? 0.92 : 1.24);
                  case 14 -> var14.getY() + (var14.isPassenger() ? 0.82 : 1.12);
                  case 15 -> var14.getY() + (var14.isPassenger() ? 0.56 : 0.86);
               };
               var3.sendParticles(
                  var2 == 13 ? ParticleTypes.NOTE : ParticleTypes.HEART, var14.getX(), var8, var14.getZ(), 2, 0.24, 0.14, 0.24, 0.02
               );
               if (var2 == 13) {
                  var3.playSound(
                     null, var14.blockPosition(), (SoundEvent)SoundEvents.NOTE_BLOCK_CHIME.comp_349(), SoundSource.PLAYERS, 0.78F, 1.48F + RNG.nextFloat() * 0.18F
                  );
                  var3.playSound(null, var14.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, 1.65F);
               } else if (var2 == 11 || var2 == 12) {
                  var3.playSound(null, var14.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.75F, 1.12F + RNG.nextFloat() * 0.14F);
                  var3.playSound(null, var14.blockPosition(), SoundEvents.CAT_PURR, SoundSource.PLAYERS, 0.55F, 1.05F);
               } else if (var2 == 14) {
                  var3.playSound(
                     null, var14.blockPosition(), (SoundEvent)SoundEvents.ARMOR_EQUIP_LEATHER.comp_349(), SoundSource.PLAYERS, 0.65F, 1.18F + RNG.nextFloat() * 0.1F
                  );
               } else {
                  float var10 = switch (var2) {
                     case 4 -> 1.24F;
                     default -> 0.98F + RNG.nextFloat() * 0.14F;
                     case 7, 8 -> 1.12F;
                     case 9, 10 -> 1.32F;
                  };
                  var3.playSound(
                     null,
                     var14.blockPosition(),
                     var2 != 4 && var2 != 9 && var2 != 10 && var2 != 15 ? SoundEvents.CAT_PURR : SoundEvents.CAT_PURREOW,
                     SoundSource.PLAYERS,
                     0.7F,
                     var10
                  );
               }

               if (!var15.gaveRewards && var15.strokeCount >= 4) {
                  var15.gaveRewards = true;
                  grantPetRewards(var14, var3, var0, var6);
               }

               long var16 = LAST_TOUCH_VOICE.getOrDefault(var14.getUUID(), -9999L);
               if (var6 - var16 >= 100L) {
                  LAST_TOUCH_VOICE.put(var14.getUUID(), var6);

                  String var12;
                  String var18 = var12 = switch (var2) {
                     case 2, 3 -> "Мррр, за ушком самое приятное место!";
                     case 4 -> "Буп! Хихи, по носику щёлкнул!";
                     case 5 -> "Мурр, щёчка такая тёплая от твоей руки!";
                     case 6 -> "Мрр-мурр, под подбородком вообще кайф!";
                     case 7, 8 -> RNG.nextBoolean() ? "Хихи, лапка мягкая, правда? Держи аккуратно!" : "Мрр, за лапку поймал! Погладь подушечку!";
                     case 9, 10 -> RNG.nextBoolean() ? "Ахаха, щекотно же по ножке! Не щекоти!" : "Мяу-хихи! Там щекотно, я сейчас подпрыгну!";
                     case 11 -> RNG.nextBoolean()
                        ? "Эй, шапку на глаза не сдвигай! Но помпон классный, да?"
                        : "Хихи, за помпон дёрнул! Ушки еле-еле помещаются!";
                     case 12 -> RNG.nextBoolean() ? "Ммм, поправил шарфик — сразу теплее и уютнее!" : "Мурр, не утащи шарфик, он мой любимый!";
                     case 13 -> RNG.nextBoolean() ? "Дзинь-дзинь! Люблю, когда бубенчик звенит!" : "Хихи, звенит как колокольчик! Теперь я точно не потеряюсь!";
                     case 14 -> RNG.nextBoolean()
                        ? "Фьють! Ну как, я похож на настоящего героя в плаще?"
                        : "Плащ мягкий, правда? На бегу вообще круто развевается!";
                     case 15 -> {
                        switch (RNG.nextInt(3)) {
                           case 0:
                              yield "Ой, за хвостик не дёргай! Щекотно же!";
                           case 1:
                              yield "Мрр, хвостик пушистый, правда? Только аккуратно!";
                           default:
                              yield "Хихи, поймал мой хвост! Я его сам еле догоняю!";
                        }
                     }
                     default -> PURR_LINES[RNG.nextInt(PURR_LINES.length)];
                  };
                  String var13 = var12;
                  CoreBugFixHooks.runWithAiSpeechAllowed(() -> AddonSpeech.speakExact(var14, var13, "радость", 9, null, var0.getEyePosition()));
               }
            }
         }
      }
   }

   public static void cancelByPlayer(ServerPlayer var0, int var1) {
      if (var0 != null && var0.level() instanceof ServerLevel var2) {
         if (var2.getEntity(var1) instanceof BoryaEntity var5) {
            BoryaPetHelper.PetSession var6 = SESSIONS.get(var5.getUUID());
            if (var6 != null && var0.getUUID().equals(var6.playerUuid)) {
               endSession(var5, var2, var6, var2.getGameTime(), var6.strokeCount >= 3);
            }
         }
      }
   }

   public static boolean isPetChatCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.contains("погладить")
            || var0.contains("погладь")
            || var0.contains("поглажу")
            || var0.contains("гладить бор")
            || var0.contains("коснуться")
            || var0.contains("потрогать")
            || var0.contains("почесать")
         : false;
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      return handleChatTrigger(var1, var2);
   }

   public static boolean handleChatTrigger(ServerPlayer var0, String var1) {
      if (var0 != null && var1 != null && var0.level() instanceof ServerLevel var2) {
         String var5 = var1.toLowerCase().trim();
         if (!isPetChatCommand(var5)) {
            return false;
         }

         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var2, var0, 24.0);
         if (var4 == null) {
            var4 = BoryaMultiplayerHelper.findNearestAnyBorya(var2, var0, 24.0);
         }

         return var4 != null ? tryStartPet(var4, var2, var0, true) : false;
      } else {
         return false;
      }
   }

   private static void facePlayerSmooth(BoryaEntity var0, ServerPlayer var1, float var2) {
      double var3 = var1.getX() - var0.getX();
      double var5 = var1.getZ() - var0.getZ();
      if (!(var3 * var3 + var5 * var5 < 0.01)) {
         float var7 = (float)(Mth.atan2(var5, var3) * (180.0 / Math.PI)) - 90.0F;
         float var8 = Mth.rotLerp(var2, var0.yBodyRot, var7);
         var0.setYRot(var8);
         var0.yBodyRot = var8;
         var0.yHeadRot = Mth.rotLerp(Math.min(1.0F, var2 * 1.4F), var0.yHeadRot, var7);
      }
   }

   private static boolean hasImmediateDanger(ServerLevel var0, BoryaEntity var1, ServerPlayer var2) {
      for (Creeper var4 : var0.getEntitiesOfClass(Creeper.class, var1.getBoundingBox().inflate(7.0), LivingEntity::isAlive)) {
         if (var4.getSwellDir() > 0 || var4.distanceToSqr(var1) < 25.0 || var4.distanceToSqr(var2) < 25.0) {
            return true;
         }
      }

      return var1.getTarget() != null && var1.getTarget().isAlive() && var1.distanceToSqr(var1.getTarget()) < 36.0;
   }

   private static final class PetSession {
      UUID playerUuid;
      long startTick;
      int strokeCount;
      boolean gaveRewards;
   }
}
