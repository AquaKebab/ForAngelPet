package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.CampfireBlock;

public final class BoryaFriendAnimHelper {
   private static final long HIGH_FIVE_COOLDOWN = 400L;
   private static final long HUG_COOLDOWN = 1200L;
   public static final int DUR_HIGH_FIVE = 54;
   public static final int DUR_HUG = 86;
   private static final double HIGH_FIVE_DIST = 1.02;
   private static final double HUG_DIST = 0.68;
   private static final String[] HIGH_FIVE_LINES = new String[]{
      "Дай пять! Лучшая команда на свете!",
      "Хлоп! Отличный настрой!",
      "Есть контакт! Мягкая лапа на удачу!",
      "Пять в ответ! С тобой хоть куда!",
      "Хлоп по лапе! Вот это дружба!",
      "Мягкий хлоп! Мы молодцы!"
   };
   private static final String[] HUG_LINES = new String[]{
      "Мррр! Спасибо за обнимашки, сразу так тепло на душе!",
      "Обнимаю крепко-крепко! Ты самый лучший друг на свете!",
      "Мяу, как уютно! С такими обнимашками ничего не страшно!",
      "Мурр! Моя любимая подзарядка настроения!",
      "Уии, обнимашки! Всегда буду рядом с тобой!",
      "Так тепло! Можно ещё секундочку так постоять?"
   };
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaFriendAnimHelper.Session> SESSIONS = new ConcurrentHashMap<>();
   private static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();

   private BoryaFriendAnimHelper() {
   }

   public static void clearAll() {
      SESSIONS.clear();
      COOLDOWNS.clear();
   }

   public static void pruneStaleSessions(ServerLevel var0, long var1) {
      if (!SESSIONS.isEmpty() && var0 != null) {
         SESSIONS.entrySet()
            .removeIf(
               var3 -> {
                  BoryaFriendAnimHelper.Session var4 = var3.getValue();
                  if (var4 == null) {
                     return true;
                  }

                  long var5 = var4.phase == BoryaFriendAnimHelper.Phase.APPROACH ? 160L : var4.durationTicks + 40L;
                  return var1 <= var4.phaseStartTick + var5 && var1 >= var4.phaseStartTick - 20L
                     ? !(var0.getEntity(var3.getKey()) instanceof BoryaEntity var8 && var8.isAlive() && !var8.isRemoved())
                     : true;
               }
            );
      }
   }

   public static boolean hasHugHighFiveUnlocked() {
      return AddonSkillsData.has(AddonSkill.FRIEND_HUG_HIGHFIVE);
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && SESSIONS.containsKey(var0.getUUID());
   }

   public static boolean isPlayingScene(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaFriendAnimHelper.Session var1 = SESSIONS.get(var0.getUUID());
      return var1 != null && var1.phase == BoryaFriendAnimHelper.Phase.PLAY;
   }

   public static long getRemainingCooldownTicks(BoryaEntity var0, BoryaFriendAnimHelper.Kind var1, long var2) {
      if (var0 != null && var1 != null) {
         long var4 = COOLDOWNS.getOrDefault(cdKey(var0, var1), 0L);
         return Math.max(0L, var4 - var2);
      } else {
         return 0L;
      }
   }

   public static String formatCooldown(long var0) {
      long var2 = Math.max(1L, (var0 + 19L) / 20L);
      if (var2 >= 60L) {
         long var4 = var2 / 60L;
         long var6 = var2 % 60L;
         return var6 > 0L ? var4 + "м " + var6 + "с" : var4 + "м";
      } else {
         return var2 + "с";
      }
   }

   private static String cdKey(BoryaEntity var0, BoryaFriendAnimHelper.Kind var1) {
      return var0.getUUID() + ":" + var1.name();
   }

   private static int sceneTypeFor(BoryaFriendAnimHelper.Kind var0) {
      return var0 == BoryaFriendAnimHelper.Kind.HUG ? 2 : 1;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaFriendAnimHelper.Session var1 = SESSIONS.remove(var0.getUUID());
         if (var1 != null && var0.level() instanceof ServerLevel var2 && var1.phase == BoryaFriendAnimHelper.Phase.PLAY) {
            BoryaPetNetwork.broadcastSocialScene(var2, var0.getId(), var1.playerUuid, sceneTypeFor(var1.kind), false, 0, var1.playerYaw);
         }
      }
   }

   public static void cancelByPlayer(ServerPlayer var0, int var1) {
      if (var0 != null) {
         UUID var2 = var0.getUUID();
         if (var0.level() instanceof ServerLevel var3) {
            if (var3.getEntity(var1) instanceof BoryaEntity var7) {
               BoryaFriendAnimHelper.Session var9 = SESSIONS.get(var7.getUUID());
               if (var9 != null && var2.equals(var9.playerUuid)) {
                  cancel(var7);
                  return;
               }
            }

            for (BoryaEntity var10 : var3.getEntitiesOfClass(BoryaEntity.class, var0.getBoundingBox().inflate(24.0))) {
               BoryaFriendAnimHelper.Session var6 = SESSIONS.get(var10.getUUID());
               if (var6 != null && var2.equals(var6.playerUuid)) {
                  cancel(var10);
               }
            }
         }
      }
   }

   public static boolean isFriendAnimChatCommand(String var0) {
      return var0 != null && !var0.isBlank() ? isHighFivePhrase(var0) || isHugPhrase(var0) : false;
   }

   private static boolean isHighFivePhrase(String var0) {
      return var0.contains("дай пять")
         || var0.contains("дай 5")
         || var0.equals("пять")
         || var0.contains("боря пять")
         || var0.contains("дай лапу")
         || var0.contains("пятюню");
   }

   private static boolean isHugPhrase(String var0) {
      return var0.contains("обним") || var0.contains("обнять") || var0.contains("обниму") || var0.equals("обними");
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 22.0);
         if (var3 == null) {
            var3 = BoryaMultiplayerHelper.findNearestAnyBorya(var0, var1, 14.0);
         }

         if (var3 == null) {
            return false;
         } else if (isHighFivePhrase(var2)) {
            return tryStart(var3, var0, var1, BoryaFriendAnimHelper.Kind.HIGH_FIVE, true);
         } else {
            return isHugPhrase(var2) ? tryStart(var3, var0, var1, BoryaFriendAnimHelper.Kind.HUG, true) : false;
         }
      } else {
         return false;
      }
   }

   public static boolean tryStart(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaFriendAnimHelper.Kind var3, boolean var4) {
      if (var0 == null || var1 == null || var2 == null || var3 == null) {
         return false;
      }

      if (var0.погиб() || var0.вОбмороке() || var0.isSleeping()) {
         return false;
      }

      if (!hasHugHighFiveUnlocked()) {
         if (var4) {
            String var12 = var3 == BoryaFriendAnimHelper.Kind.HUG ? "обниматься" : "давать пять";
            AddonSpeech.speakExact(
               var0, "Открой «Дай пять и обнимашки» в ветке Дружбы (ступень 3), и будем " + var12 + "!", "вопрос", 8, null, var2.getEyePosition()
            );
         }

         return true;
      } else if (!var0.isPassenger() && !var2.isPassenger() && !var0.isInWater() && !var0.isFallFlying() && !var2.isFallFlying()) {
         long var5 = var1.getGameTime();
         pruneStaleSessions(var1, var5);
         if (SESSIONS.containsKey(var0.getUUID())) {
            return true;
         }

         for (BoryaFriendAnimHelper.Session var8 : SESSIONS.values()) {
            if (var8 != null && var2.getUUID().equals(var8.playerUuid)) {
               return true;
            }
         }

         long var13 = getRemainingCooldownTicks(var0, var3, var5);
         if (var13 > 0L) {
            if (var4) {
               AddonSpeech.speakExact(var0, "Подожди чуть-чуть, ещё " + formatCooldown(var13) + "!", "спокойно", 9, null, var2.getEyePosition());
            }

            return true;
         } else {
            BoryaDiaryData.onFriendHugOrHighFive(var1, var2);
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            PortalAndDimensionHelper.interruptCompetingTasks(var0);
            PortalAndDimensionHelper.markPlayerCommandPriority(var0, var5, 130L);
            BoryaAfkAnimHelper.cancel(var0);
            BoryaPetHelper.cancelForBorya(var0);
            BoryaSocialChatHelper.cancelForBorya(var0);
            var0.stop();
            var0.getNavigation().stop();
            int var9 = var3 == BoryaFriendAnimHelper.Kind.HUG ? 86 : 54;
            BoryaFriendAnimHelper.Session var10 = new BoryaFriendAnimHelper.Session(var3, var2.getUUID(), BoryaFriendAnimHelper.Phase.APPROACH, var5, var9);
            SESSIONS.put(var0.getUUID(), var10);
            boolean var11 = Math.abs(var0.getY() - var2.getY()) <= 0.55;
            if (var0.distanceToSqr(var2) <= 3.24 && var11) {
               beginPlay(var0, var1, var2, var10, var5);
            } else {
               var0.getNavigation().moveTo(var2, 1.24);
            }

            return true;
         }
      } else {
         if (var4) {
            AddonSpeech.speakExact(var0, "Давай сначала встанем на ровную землю!", "вопрос", 8, null, var2.getEyePosition());
         }

         return true;
      }
   }

   private static boolean isHazardBlock(Block var0) {
      return var0 instanceof FireBlock
         || var0 instanceof CampfireBlock
         || var0 instanceof MagmaBlock
         || var0 instanceof CactusBlock
         || var0 instanceof SweetBerryBushBlock
         || var0 instanceof WitherRoseBlock;
   }

   private static Vec3 findSameLevelSpot(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, double var3) {
      Vec3 var5 = var0.position().subtract(var2.position());
      Vec3 var6 = new Vec3(var5.x, 0.0, var5.z);
      if (var6.lengthSqr() < 0.04) {
         Vec3 var7 = var2.getLookAngle();
         var6 = new Vec3(var7.x, 0.0, var7.z);
      }

      if (var6.lengthSqr() < 0.001) {
         var6 = new Vec3(0.0, 0.0, 1.0);
      } else {
         var6 = var6.normalize();
      }

      double[] var45 = new double[]{0.0, 25.0, -25.0, 55.0, -55.0, 90.0, -90.0, 135.0, -135.0, 180.0};
      double[] var8 = new double[]{var3, var3 + 0.06};
      double[] var9 = new double[]{0.0, 0.25, -0.25, 0.5, -0.5};

      for (double var13 : var9) {
         double var15 = var2.getY() + var13;

         for (double var20 : var45) {
            double var22 = Math.toRadians(var20);
            double var24 = Math.cos(var22);
            double var26 = Math.sin(var22);
            double var28 = var6.x * var24 - var6.z * var26;
            double var30 = var6.x * var26 + var6.z * var24;

            for (double var35 : var8) {
               double var37 = var2.getX() + var28 * var35;
               double var39 = var2.getZ() + var30 * var35;
               if (var1.noCollision(var0, var0.getBoundingBox().move(var37 - var0.getX(), var15 - var0.getY(), var39 - var0.getZ()))
                  )
                {
                  BlockPos var41 = BlockPos.containing(var37, var15 + 0.1, var39);
                  BlockPos var42 = var41.above();
                  BlockPos var43 = BlockPos.containing(var37, var15 - 0.15, var39);
                  if (var1.getFluidState(var41).isEmpty()
                     && var1.getFluidState(var42).isEmpty()
                     && var1.getFluidState(var43).isEmpty()
                     && !var1.getBlockState(var43).getCollisionShape(var1, var43).isEmpty()
                     && !isHazardBlock(var1.getBlockState(var41).getBlock())
                     && !isHazardBlock(var1.getBlockState(var42).getBlock())
                     && !isHazardBlock(var1.getBlockState(var43).getBlock())) {
                     return new Vec3(var37, var15, var39);
                  }
               }
            }
         }
      }

      return null;
   }

   private static void beginPlay(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaFriendAnimHelper.Session var3, long var4) {
      double var6 = var3.kind == BoryaFriendAnimHelper.Kind.HUG ? 0.68 : 1.02;
      Vec3 var8 = findSameLevelSpot(var0, var1, var2, var6);
      if (var8 == null) {
         SESSIONS.remove(var0.getUUID());
         AddonSpeech.speakExact(var0, "Давай на ровное местечко рядом, а то тут тесновато!", "вопрос", 8, null, var2.getEyePosition());
      } else {
         double var9 = var8.x - var2.getX();
         double var11 = var8.z - var2.getZ();
         double var13 = Math.sqrt(var9 * var9 + var11 * var11);
         if (var13 < 0.05) {
            var9 = 0.0;
            var11 = 1.0;
            var13 = 1.0;
         }

         var3.dirX = var9 / var13;
         var3.dirZ = var11 / var13;
         var3.playerStartPos = var2.position();
         var3.boryaAnchorPos = new Vec3(var2.getX() + var3.dirX * var6, var8.y, var2.getZ() + var3.dirZ * var6);
         var3.playerYaw = (float)(Mth.atan2(var3.dirZ, var3.dirX) * 180.0F / (float)Math.PI) - 90.0F;
         var3.boryaYaw = Mth.wrapDegrees(var3.playerYaw + 180.0F);
         var3.phase = BoryaFriendAnimHelper.Phase.PLAY;
         var3.phaseStartTick = var4;
         var3.effectApplied = false;
         SESSIONS.put(var0.getUUID(), var3);
         var0.stop();
         var0.getNavigation().stop();
         var0.setDeltaMovement(Vec3.ZERO);
         var0.snapTo(var3.boryaAnchorPos.x, var3.boryaAnchorPos.y, var3.boryaAnchorPos.z, var3.boryaYaw, 0.0F);
         applyLockedFacing(var0, var3.boryaYaw, var2);
         long var15 = var3.kind == BoryaFriendAnimHelper.Kind.HUG ? 1200L : 400L;
         COOLDOWNS.put(cdKey(var0, var3.kind), var4 + var15);
         if (var3.kind == BoryaFriendAnimHelper.Kind.HIGH_FIVE) {
            BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.8F);
         } else {
            BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 4.4F);
         }

         BoryaPetNetwork.broadcastSocialScene(var1, var0.getId(), var2.getUUID(), sceneTypeFor(var3.kind), true, var3.durationTicks, var3.playerYaw);
      }
   }

   private static void applyLockedFacing(BoryaEntity var0, float var1, ServerPlayer var2) {
      if (var0 != null) {
         var0.setYRot(var1);
         var0.setYHeadRot(var1);
         var0.yBodyRot = var1;
         var0.yBodyRotO = var1;
         var0.yHeadRotO = var1;
         if (var2 != null) {
            var0.getLookControl().setLookAt(var2.getX(), var2.getEyeY(), var2.getZ(), 80.0F, 45.0F);
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaFriendAnimHelper.Session var2 = SESSIONS.get(var0.getUUID());
         if (var2 != null) {
            if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !var0.isPassenger() && var0.getTarget() == null) {
               ServerPlayer var3 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var2.playerUuid) : null;
               if (var3 != null && var3.isAlive() && var3.level() == var1 && !var3.isPassenger() && !(var0.distanceToSqr(var3) > 324.0)) {
                  long var4 = var1.getGameTime();
                  int var6 = (int)(var4 - var2.phaseStartTick);
                  if (var2.phase == BoryaFriendAnimHelper.Phase.APPROACH) {
                     boolean var21 = Math.abs(var0.getY() - var3.getY()) <= 0.55;
                     if (var0.distanceToSqr(var3) <= 3.24 && var21) {
                        beginPlay(var0, var1, var3, var2, var4);
                     } else if (var6 > 80) {
                        cancel(var0);
                     } else {
                        if (var6 % 6 == 0) {
                           var0.getNavigation().moveTo(var3, 1.25);
                        }
                     }
                  } else if (var2.playerStartPos != null && var3.position().distanceToSqr(var2.playerStartPos) > 1.44) {
                     cancel(var0);
                  } else if (var6 >= var2.durationTicks) {
                     SESSIONS.remove(var0.getUUID());
                     BoryaPetNetwork.broadcastSocialScene(var1, var0.getId(), var2.playerUuid, sceneTypeFor(var2.kind), false, 0, var2.playerYaw);
                  } else {
                     var0.getNavigation().stop();
                     var0.setDeltaMovement(Vec3.ZERO);
                     if (var2.boryaAnchorPos != null && var0.position().distanceToSqr(var2.boryaAnchorPos) > 0.04) {
                        var0.setPos(var2.boryaAnchorPos.x, var2.boryaAnchorPos.y, var2.boryaAnchorPos.z);
                     }

                     applyLockedFacing(var0, var2.boryaYaw, var3);
                     if (var2.kind == BoryaFriendAnimHelper.Kind.HIGH_FIVE) {
                        if (var6 == 4) {
                           var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.36F, 1.38F);
                        }

                        if (var6 == 19 && !var2.effectApplied) {
                           var2.effectApplied = true;
                           double var7 = -var2.dirZ;
                           double var9 = var2.dirX;
                           double var11 = (var0.getX() + var3.getX()) * 0.5 + var7 * 0.3;
                           double var13 = var3.getY() + 1.72;
                           double var15 = (var0.getZ() + var3.getZ()) * 0.5 + var9 * 0.3;
                           var1.sendParticles(ParticleTypes.CRIT, var11, var13, var15, 8, 0.08, 0.08, 0.08, 0.1);
                           var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var11, var13, var15, 10, 0.2, 0.16, 0.2, 0.04);
                           var1.sendParticles(ParticleTypes.END_ROD, var11, var13, var15, 4, 0.06, 0.06, 0.06, 0.04);
                           var1.playSound(null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_WEAK, SoundSource.PLAYERS, 0.8F, 1.5F);
                           var1.playSound(null, var0.blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 0.45F, 1.7F);
                           var1.playSound(null, var0.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.42F, 1.42F);
                           var3.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 0, false, true));
                           var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 0, false, false));

                           try {
                              var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.35));
                              var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.4));
                              var0.meters().set("желание внимания", Math.max(0.0, var0.meters().value("желание внимания") - 1.5));
                           } catch (Throwable var19) {
                           }

                           AddonObserver.onFriendshipMoment(var0, var1, 2, false);
                           BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var3);
                           AddonSpeech.speakExact(var0, HIGH_FIVE_LINES[RNG.nextInt(HIGH_FIVE_LINES.length)], "радость", 9, null, var3.getEyePosition());
                        }
                     } else if (var2.kind == BoryaFriendAnimHelper.Kind.HUG) {
                        if (var6 == 18 || var6 == 36 || var6 == 54) {
                           var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.68F, 1.04F);
                        }

                        if (var6 == 22 || var6 == 34 || var6 == 46 || var6 == 58) {
                           double var20 = (var0.getX() + var3.getX()) * 0.5;
                           double var22 = var3.getY() + 1.55;
                           double var23 = (var0.getZ() + var3.getZ()) * 0.5;
                           var1.sendParticles(ParticleTypes.HEART, var20, var22, var23, 4, 0.25, 0.18, 0.25, 0.03);
                        }

                        if (var6 == 28 && !var2.effectApplied) {
                           var2.effectApplied = true;
                           var3.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0, false, true));
                           var0.heal(3.0F);

                           try {
                              var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.65));
                              var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.6));
                              var0.meters().set("желание внимания", Math.max(0.0, var0.meters().value("желание внимания") - 2.5));
                           } catch (Throwable var18) {
                           }

                           AddonObserver.onFriendshipMoment(var0, var1, 3, true);
                           BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var3);
                           AddonSpeech.speakExact(var0, HUG_LINES[RNG.nextInt(HUG_LINES.length)], "радость", 7, null, var3.getEyePosition());
                        }
                     }
                  }
               } else {
                  cancel(var0);
               }
            } else {
               cancel(var0);
            }
         }
      }
   }

   public enum Kind {
      HIGH_FIVE,
      HUG;
   }

   private enum Phase {
      APPROACH,
      PLAY;
   }

   private static final class Session {
      final BoryaFriendAnimHelper.Kind kind;
      final UUID playerUuid;
      BoryaFriendAnimHelper.Phase phase;
      long phaseStartTick;
      int durationTicks;
      boolean effectApplied;
      Vec3 playerStartPos;
      Vec3 boryaAnchorPos;
      double dirX;
      double dirZ;
      float playerYaw;
      float boryaYaw;

      Session(BoryaFriendAnimHelper.Kind var1, UUID var2, BoryaFriendAnimHelper.Phase var3, long var4, int var6) {
         this.kind = var1;
         this.playerUuid = var2;
         this.phase = var3;
         this.phaseStartTick = var4;
         this.durationTicks = var6;
      }
   }
}
