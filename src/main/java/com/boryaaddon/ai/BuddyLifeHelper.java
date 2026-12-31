package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BuddyLifeHelper {
   private static final Map<UUID, BuddyLifeHelper.BuddyState> STATES = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final String[] CROUCH_GREET_LINES = new String[]{
      "Привет! Я тоже так умею!", "О, наш секретный знак!", "Хех, понял тебя!", "Мяу! Я с тобой!", "Привет-привет!"
   };
   private static final String[] KILL_PRAISE_LINES = new String[]{
      "Красиво ты его уложил!",
      "Вот это удар был, уважаю!",
      "Отлично сработано!",
      "Ничего себе, чётко ты с ним разобрался!",
      "Хорошая работа! Вместе нам никто не страшен!"
   };
   private static final String[] PLAYER_HURT_EMPATHY = new String[]{
      "Эй, ты цел?! Аккуратнее там!",
      "Ой, больно прилетело! Поешь, я присмотрю по сторонам.",
      "Ого, тебя зацепило! Есть еда восстановиться?",
      "Осторожнее! Не подставляйся так."
   };
   private static final String[] BUILD_WATCH_LINES = new String[]{
      "Красиво строишь! А мне уютный уголок оставишь?", "Интересно, что ты тут строишь. Наблюдаю!", "Мне нравится, как получается! Хороший вкус!"
   };
   private static final String[] SUBTLE_WARM_LINES = new String[]{
      "С тобой правда хорошо. Просто к слову.",
      "Хорошо, что мы вдвоём.",
      "Если устанешь, скажи. Я не спешу.",
      "Мне нравится, как мы справляемся. Даже когда всё идёт криво.",
      "Без тебя тут было бы совсем тихо. Хорошо, что ты есть.",
      "Ты молодец, правда. Рад, что я с тобой."
   };
   private static final String[] CALM_GAZE_LINES = new String[]{"Мрр? Чего так смотришь?", "Всё хорошо?", "Хех, я тут, никуда не делся."};

   private BuddyLifeHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         BuddyLifeHelper.BuddyState var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BuddyLifeHelper.BuddyState());
         if (var4.boryaCrouchUntilTick > 0L) {
            if (var2 >= var4.boryaCrouchUntilTick) {
               var4.boryaCrouchUntilTick = 0L;
               var0.setShiftKeyDown(false);
            } else {
               var0.setShiftKeyDown(true);
            }
         }

         ServerPlayer var5 = findNearestPlayer(var1, var0, 16.0);
         if (var5 == null) {
            var4.lastPlayerHp = -1.0F;
         } else {
            double var6 = var0.distanceToSqr(var5);
            boolean var8 = var5.isShiftKeyDown();
            if (var6 <= 49.0 && var0.hasLineOfSight(var5) && var8 && !var4.playerWasSneaking) {
               if (var2 - var4.crouchWindowStartTick > 55L) {
                  var4.crouchCount = 0;
                  var4.crouchWindowStartTick = var2;
               }

               var4.crouchCount++;
               if (var4.crouchCount >= 2 && var2 >= var4.nextCrouchGreetTick && !var0.неДоРазговоров()) {
                  var4.crouchCount = 0;
                  var4.nextCrouchGreetTick = var2 + 180L;
                  var4.boryaCrouchUntilTick = var2 + 16L;
                  var0.setShiftKeyDown(true);
                  PortalAndDimensionHelper.facePointSmoothly(var0, var5.getEyePosition());
                  var0.eyes().лицоРеплики(9, 4.0F);
                  var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.2, var0.getZ(), 5, 0.3, 0.25, 0.3, 0.02);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.65F, 1.2F);
                  AddonSpeech.speakExact(var0, CROUCH_GREET_LINES[RNG.nextInt(CROUCH_GREET_LINES.length)], "радость", 9, null, var5.getEyePosition());
               }
            }

            var4.playerWasSneaking = var8;
            float var9 = var5.getHealth();
            if (var4.lastPlayerHp > 0.0F && true && !var5.isSpectator()) {
               float var10 = var4.lastPlayerHp - var9;
               if (var10 >= 4.0F && var9 > 0.0F && var6 <= 196.0 && var2 >= var4.nextEmpathyTick && !var0.неДоРазговоров()) {
                  var4.nextEmpathyTick = var2 + 1000L;
                  var0.eyes().смотреть(var5.getEyePosition(), false);
                  var0.eyes().лицоРеплики(5, 3.0F);
                  AddonSpeech.speakExact(var0, PLAYER_HURT_EMPATHY[RNG.nextInt(PLAYER_HURT_EMPATHY.length)], "испуг", 5, null, var5.getEyePosition());
               }
            }

            var4.lastPlayerHp = var9;
            if (var0.getTarget() == null
               && !var0.неДоРазговоров()
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var2)) {
               if (PortalAndDimensionHelper.isOverworld(var1) && var2 >= var4.nextAtmosphereTick) {
                  long var15 = var1.getDayTime() % 24000L;
                  int var12 = var15 >= 12600L && var15 < 23200L ? 1 : 0;
                  if (var4.lastDayPhase != -1 && var12 != var4.lastDayPhase && var0.getY() >= 55.0) {
                     var4.lastDayPhase = var12;
                     var4.nextAtmosphereTick = var2 + 2400L;
                     if (var12 != 1) {
                        AddonSpeech.speakExact(var0, "Ура, рассвет! Пережили ещё одну ночь вместе!", "радость", 9, null, var5.getEyePosition());
                        return;
                     }

                     boolean var17 = var0.дом() != null && var0.дом().дом() != null;
                     String var14 = var17 ? "Уже темнеет. Может, домой пойдём?" : "Уже темнеет. Может, факелы поставим?";
                     AddonSpeech.speakExact(var0, var14, "вопрос", 6, null, var5.getEyePosition());
                     return;
                  }

                  var4.lastDayPhase = var12;
                  boolean var13 = var1.isThundering();
                  if (var13 && !var4.wasThundering && var0.getY() >= 55.0) {
                     var4.wasThundering = true;
                     var4.nextAtmosphereTick = var2 + 3000L;
                     AddonSpeech.speakExact(var0, "Ого, гроза! Под крышей бы переждать.", "испуг", 5, null, var5.getEyePosition());
                     return;
                  }

                  var4.wasThundering = var13;
                  if (var0.getY() < 10.0) {
                     if (!var4.reactedDeepCave) {
                        var4.reactedDeepCave = true;
                        var4.nextAtmosphereTick = var2 + 3600L;
                        AddonSpeech.speakExact(var0, "Глубоко забрались. Тихо тут, аж усы шевелятся.", "вопрос", 6, null, var5.getEyePosition());
                        return;
                     }
                  } else if (var0.getY() > 45.0) {
                     var4.reactedDeepCave = false;
                  }

                  if (var12 == 1 && var6 <= 36.0 && isNearLitCampfire(var1, var0.blockPosition())) {
                     var4.nextAtmosphereTick = var2 + 4800L;
                     var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.1, var0.getZ(), 3, 0.25, 0.2, 0.25, 0.01);
                     var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.45F, 1.05F);
                     AddonSpeech.speakExact(var0, "У костра так тепло. Хорошо тут с тобой.", "радость", 9, null, var5.getEyePosition());
                     return;
                  }
               }

               BoryaCuriosityHelper.tick(var0, var1, var5, var2);
               if (var4.nextCalmGazeTick == 0L) {
                  var4.nextCalmGazeTick = var2 + 1800L;
               }

               if (var4.nextSubtleWarmTick == 0L) {
                  var4.nextSubtleWarmTick = var2 + 6000L + RNG.nextInt(3600);
               }

               if (var6 <= 20.25 && var0.hasLineOfSight(var5) && isPlayerLookingAtBorya(var5, var0)) {
                  var4.calmGazeTicks += 4;
                  if (var4.calmGazeTicks >= 72 && var2 >= var4.nextCalmGazeTick) {
                     var4.calmGazeTicks = 0;
                     var4.nextCalmGazeTick = var2 + 7200L;
                     var0.eyes().смотреть(var5.getEyePosition(), false);
                     var0.eyes().лицоРеплики(4, 3.5F);
                     var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.2, var0.getZ(), 2, 0.2, 0.15, 0.2, 0.01);
                     var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.4F, 1.12F);
                     AddonSpeech.speakExact(var0, CALM_GAZE_LINES[RNG.nextInt(CALM_GAZE_LINES.length)], "радость", 4, null, var5.getEyePosition());
                     return;
                  }
               } else {
                  var4.calmGazeTicks = Math.max(0, var4.calmGazeTicks - 4);
               }

               if (var6 <= 64.0 && var2 >= var4.nextSubtleWarmTick && var0.hasLineOfSight(var5)) {
                  var4.nextSubtleWarmTick = var2 + 9600L + RNG.nextInt(4800);
                  if (RNG.nextFloat() < 0.35F) {
                     var0.eyes().смотреть(var5.getEyePosition(), false);
                     var0.eyes().лицоРеплики(4, 3.5F);
                     AddonSpeech.speakExact(var0, SUBTLE_WARM_LINES[RNG.nextInt(SUBTLE_WARM_LINES.length)], "спокойно", 4, null, var5.getEyePosition());
                     return;
                  }
               }

               ItemStack var16 = var5.getMainHandItem();
               if (var6 <= 64.0 && !var16.isEmpty() && var16.getItem() instanceof BlockItem) {
                  var4.playerHoldingBlocksTicks += 4;
                  if (var4.playerHoldingBlocksTicks >= 260 && var2 >= var4.nextBuildWatchTick) {
                     var4.playerHoldingBlocksTicks = 0;
                     var4.nextBuildWatchTick = var2 + 4800L;
                     var0.eyes().смотреть(var5.getEyePosition(), false);
                     CoreBugFixHooks.handleBuddyBuildWatchSpeak(
                        var0, BUILD_WATCH_LINES[RNG.nextInt(BUILD_WATCH_LINES.length)], "радость", 9, null, var5.getEyePosition()
                     );
                  }
               } else {
                  var4.playerHoldingBlocksTicks = Math.max(0, var4.playerHoldingBlocksTicks - 4);
               }
            }
         }
      }
   }

   private static boolean isPlayerLookingAtBorya(ServerPlayer var0, BoryaEntity var1) {
      Vec3 var2 = var0.getViewVector(1.0F);
      Vec3 var3 = var1.getEyePosition().subtract(var0.getEyePosition());
      double var4 = var3.length();
      if (var4 < 0.2) {
         return false;
      }

      double var6 = (var2.x * var3.x + var2.y * var3.y + var2.z * var3.z) / var4;
      return var6 >= 0.94;
   }

   public static void onAfterMobDeath(LivingEntity var0, DamageSource var1) {
      onAfterMobDamage(var0, var1, 999.0F);
   }

   public static void onAfterMobDamage(LivingEntity var0, DamageSource var1, float var2) {
      if (!CoreBugFixHooks.shouldSkipDuplicateMobDamageHook(var0)) {
         BoryaCoopSocialHelper.onLivingDamaged(var0, var1, var2);
         if (var0 != null && var0.level() instanceof ServerLevel var3) {
            if (var1 != null) {
               if (var1.getEntity() instanceof BoryaEntity var14) {
                  if (!var0.isAlive() || var0.getHealth() <= 0.01F) {
                     BoryaXpShareHelper.onBoryaKilledMob(var14, var3, var0);
                  }
               } else if (var1.getEntity() instanceof ServerPlayer var13) {
                  if (CoopHuntHelper.isPeacefulAssistTarget(var0)) {
                     CoopHuntHelper.onPlayerDamagedPeacefulMob(var3, var13, var0);
                  } else {
                     if ((var0 instanceof Monster || var0 instanceof Enemy) && var0.isAlive() && var0.getHealth() > 0.01F) {
                        CoopHuntHelper.onPlayerDamagedHostileMob(var3, var13, var0);
                     }

                     if (!var0.isAlive() || !(var0.getHealth() > 0.01F)) {
                        if (var0 instanceof Monster var16) {
                           String var6 = BuiltInRegistries.ENTITY_TYPE.getKey(var16.getType()).getPath();
                           boolean var7 = "creeper".equals(var6)
                              || "skeleton".equals(var6)
                              || "enderman".equals(var6)
                              || "blaze".equals(var6)
                              || "wither_skeleton".equals(var6)
                              || "ghast".equals(var6)
                              || "piglin_brute".equals(var6)
                              || "hoglin".equals(var6)
                              || "witch".equals(var6)
                              || "ravager".equals(var6)
                              || "phantom".equals(var6);
                           if (var7) {
                              List var8 = var3.getEntitiesOfClass(
                                 BoryaEntity.class,
                                 var13.getBoundingBox().inflate(14.0),
                                 var0x -> !BoryaCombatHelper.isUnavailable(var0x) && !var0x.неДоРазговоров()
                              );
                              if (!var8.isEmpty()) {
                                 BoryaEntity var9 = (BoryaEntity)var8.get(0);
                                 long var10 = var3.getGameTime();
                                 BuddyLifeHelper.BuddyState var12 = STATES.computeIfAbsent(var9.getUUID(), var0x -> new BuddyLifeHelper.BuddyState());
                                 if (var10 >= var12.nextKillPraiseTick) {
                                    var12.nextKillPraiseTick = var10 + 900L;
                                    if (RNG.nextFloat() < 0.65F) {
                                       var9.eyes().смотреть(var13.getEyePosition(), false);
                                       var9.eyes().лицоРеплики(9, 3.0F);
                                       AddonSpeech.speakExact(
                                          var9, KILL_PRAISE_LINES[RNG.nextInt(KILL_PRAISE_LINES.length)], "радость", 9, null, var13.getEyePosition()
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isNearLitCampfire(ServerLevel var0, BlockPos var1) {
      for (int var2 = -4; var2 <= 4; var2++) {
         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -4; var4 <= 4; var4++) {
               Block var5 = var0.getBlockState(var1.offset(var2, var3, var4)).getBlock();
               if (var5 == Blocks.CAMPFIRE || var5 == Blocks.SOUL_CAMPFIRE) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, var2);
   }

   private static final class BuddyState {
      boolean playerWasSneaking;
      int crouchCount;
      long crouchWindowStartTick;
      long boryaCrouchUntilTick;
      long nextCrouchGreetTick;
      float lastPlayerHp = -1.0F;
      long nextEmpathyTick;
      long nextKillPraiseTick;
      int lastDayPhase = -1;
      boolean wasThundering;
      boolean reactedDeepCave;
      long nextAtmosphereTick;
      long nextBuildWatchTick;
      int playerHoldingBlocksTicks;
      long nextSubtleWarmTick;
      long nextCalmGazeTick;
      int calmGazeTicks;
   }
}
