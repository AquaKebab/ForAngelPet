package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class BoryaSocialPlayHelper {
   private static final Random RNG = new Random();
   private static final long FETCH_COOLDOWN_TICKS = 240L;
   private static final long STARE_COOLDOWN_TICKS = 3600L;
   private static final Map<UUID, BoryaSocialPlayHelper.FetchJob> FETCH_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSocialPlayHelper.StareState> STARE_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_FETCH_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_FETCH_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_MONSTER_SCAN_TICK = new ConcurrentHashMap<>();

   private BoryaSocialPlayHelper() {
   }

   public static void clearAll() {
      FETCH_JOBS.clear();
      STARE_STATES.clear();
      NEXT_FETCH_TICK.clear();
      NEXT_STARE_TICK.clear();
      NEXT_FETCH_SCAN_TICK.clear();
      NEXT_STARE_SCAN_TICK.clear();
      NEXT_STARE_MONSTER_SCAN_TICK.clear();
   }

   public static boolean isFetchActive(BoryaEntity var0) {
      return var0 != null && FETCH_JOBS.containsKey(var0.getUUID());
   }

   public static boolean isStareActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaSocialPlayHelper.StareState var1 = STARE_STATES.get(var0.getUUID());
      return var1 != null && var1.active;
   }

   public static boolean isActive(BoryaEntity var0) {
      return isFetchActive(var0) || isStareActive(var0);
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         STARE_STATES.remove(var1);
         BoryaSocialPlayHelper.FetchJob var2 = FETCH_JOBS.remove(var1);
         if (var2 != null) {
            restoreHandsAndStowFetch(var0, var2, true);
         }
      }
   }

   private static void restoreHandsAndStowFetch(BoryaEntity var0, BoryaSocialPlayHelper.FetchJob var1, boolean var2) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
      var3.holdingVisualProp = false;
      ItemStack var4 = var1.carriedItem;
      ItemStack var5 = var0.getMainHandItem();
      if (!var1.savedMainHand.isEmpty()) {
         if (!var5.isEmpty() && !ItemStack.isSameItemSameComponents(var5, var4)) {
            AddonBoryaState.stowOrDrop(var0, var5);
         }

         var0.setItemInHand(InteractionHand.MAIN_HAND, var1.savedMainHand);
         var1.savedMainHand = ItemStack.EMPTY;
      } else if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var4)) {
         var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      }

      if (var2 && !var4.isEmpty()) {
         AddonBoryaState.stowOrDrop(var0, var4);
      }

      var1.carriedItem = ItemStack.EMPTY;
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 == null || var1 == null || BoryaCombatHelper.isUnavailable(var0) || var0.isPassenger() || var0.isSleeping()) {
         cancel(var0);
      } else if (!tickFetch(var0, var1)) {
         tickStareContest(var0, var1);
      }
   }

   private static boolean tickFetch(BoryaEntity var0, ServerLevel var1) {
      UUID var2 = var0.getUUID();
      long var3 = var1.getGameTime();
      BoryaSocialPlayHelper.FetchJob var5 = FETCH_JOBS.get(var2);
      if (var5 != null) {
         if (var3 < var5.untilTick
            && var0.getTarget() == null
            && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))
            && (
               var3 % 10L != 0L
                  || var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(9.0), var0x -> var0x != null && var0x.isAlive()).isEmpty()
            )) {
            if (var5.phase == BoryaSocialPlayHelper.FetchPhase.CHASE) {
               if (var1.getEntity(var5.itemEntityId) instanceof ItemEntity var22 && var22.isAlive() && !var22.getItem().isEmpty()) {
                  double var25 = var0.distanceToSqr(var22);
                  if (!(var25 > 3.6)) {
                     ItemStack var27 = var22.getItem();
                     ItemStack var30 = var27.split(1);
                     if (var27.isEmpty()) {
                        var22.discard();
                     } else {
                        var22.setItem(var27);
                     }

                     var5.carriedItem = var30.copy();
                     var5.savedMainHand = var0.getMainHandItem().copy();
                     AddonBoryaState.of(var0).holdingVisualProp = true;
                     var0.setItemInHand(InteractionHand.MAIN_HAND, var30);
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                     var5.phase = BoryaSocialPlayHelper.FetchPhase.RETURN;
                     var5.untilTick = var3 + 180L;
                     return true;
                  } else {
                     if ((var3 - var5.startedTick) % 4L == 0L || var0.getNavigation().isDone()) {
                        var0.getNavigation().moveTo(var22, 1.28);
                     }

                     BoryaCombatHelper.turnSmoothlyToward(var0, var22.position(), 28.0F);
                     return true;
                  }
               } else {
                  cancel(var0);
                  return false;
               }
            } else if (var1.getEntity(var5.throwerUuid) instanceof ServerPlayer var21 && var21.isAlive() && var21.level() == var1) {
               double var24 = var0.distanceToSqr(var21);
               if (!(var24 > 6.25)) {
                  FETCH_JOBS.remove(var2);
                  var0.getNavigation().stop();
                  ItemStack var26 = var5.carriedItem.copy();
                  restoreHandsAndStowFetch(var0, var5, false);
                  Vec3 var29 = var0.getEyePosition().add(0.0, -0.15, 0.0);
                  Vec3 var31 = var21.getEyePosition().subtract(var29);
                  double var13 = Math.max(0.25, Math.hypot(var31.x, var31.z));
                  ItemEntity var15 = new ItemEntity(var1, var29.x, var29.y, var29.z, var26);
                  var15.setPickUpDelay(5);
                  var15.setThrower(var0);
                  var15.setDeltaMovement(var31.x / var13 * 0.24, 0.18, var31.z / var13 * 0.24);
                  var1.addFreshEntity(var15);
                  var0.swing(InteractionHand.MAIN_HAND);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.65F, 1.25F);
                  var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.9, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
                  BoryaReactionAnimHelper.playEmote(var0, var1, 15, 45);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.8F);
                  if (var0.meters() != null) {
                     double var16 = var0.meters().value("отношения");
                     var0.meters().set("отношения", Math.min(10.0, var16 + 0.15));
                  }

                  NEXT_FETCH_TICK.put(var2, var3 + 240L);
                  String var32 = var26.is(Items.BONE) ? "Принес косточку! Кидай еще!" : "Апорт выполнен, вот палочка! Я молодец?";
                  AddonSpeech.speakExact(var0, var32, "радость", 9, null, var21.getEyePosition());
                  return true;
               } else {
                  if (var3 % 4L == 0L || var0.getNavigation().isDone()) {
                     var0.getNavigation().moveTo(var21, 1.22);
                  }

                  BoryaCombatHelper.turnSmoothlyToward(var0, var21.getEyePosition(), 24.0F);
                  return true;
               }
            } else {
               cancel(var0);
               return false;
            }
         } else {
            cancel(var0);
            return false;
         }
      } else if (var3 >= NEXT_FETCH_SCAN_TICK.getOrDefault(var2, 0L) && var3 >= NEXT_FETCH_TICK.getOrDefault(var2, 0L)) {
         NEXT_FETCH_SCAN_TICK.put(var2, var3 + 30L);
         if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaCampHelper.isActive(var0)
            && var0.getTarget() == null
            && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))) {
            if (var0.tasks() != null && var0.tasks().current() != null && !var0.tasks().заТобой()) {
               return false;
            }

            boolean var6 = false;

            for (ServerPlayer var8 : var1.players()) {
               if (var8 != null && var8.isAlive() && !var8.isSpectator() && var8.distanceToSqr(var0) <= 324.0) {
                  var6 = true;
                  break;
               }
            }

            if (!var6) {
               return false;
            }

            List var20 = var1.getEntitiesOfClass(
               ItemEntity.class,
               var0.getBoundingBox().inflate(14.0),
               var0x -> var0x != null
                  && var0x.isAlive()
                  && var0x.onGround()
                  && var0x.getAge() >= 8
                  && var0x.getAge() <= 220
                  && !var0x.getItem().isEmpty()
                  && var0x.getItem().getCount() <= 4
                  && (var0x.getItem().is(Items.STICK) || var0x.getItem().is(Items.BONE))
            );
            if (var20.isEmpty()) {
               return false;
            }

            if (!var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(10.0), var0x -> var0x != null && var0x.isAlive()).isEmpty()) {
               return false;
            }

            for (ItemEntity var9 : var20) {
               if (var9.getOwner() instanceof ServerPlayer var10
                  && var10.isAlive()
                  && !var10.isSpectator()
                  && var10.level() == var1
                  && !BoryaMultiplayerHelper.isOwnedByOther(var0, var10)
                  && !(var10.distanceToSqr(var9) < 7.8)
                  && !(var10.distanceToSqr(var0) > 324.0)) {
                  STARE_STATES.remove(var2);
                  BoryaAfkAnimHelper.cancel(var0);
                  BoryaFriendAnimHelper.cancel(var0);
                  if (var0.tasks() != null && var0.tasks().current() != null) {
                     var0.tasks().прервать(var0, "fetch");
                  }

                  BoryaSocialPlayHelper.FetchJob var28 = new BoryaSocialPlayHelper.FetchJob();
                  var28.phase = BoryaSocialPlayHelper.FetchPhase.CHASE;
                  var28.itemEntityId = var9.getUUID();
                  var28.throwerUuid = var10.getUUID();
                  var28.startedTick = var3;
                  var28.untilTick = var3 + 200L;
                  FETCH_JOBS.put(var2, var28);
                  NEXT_FETCH_TICK.put(var2, var3 + 240L);
                  String var12 = var9.getItem().is(Items.BONE) ? "О, косточка! Бегу за ней!" : "Апорт! Бегу за палочкой!";
                  BoryaReactionAnimHelper.playEmote(var0, var1, 8, 35);
                  AddonSpeech.speakExact(var0, var12, "радость", 9, null, var9.position());
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isOtherExclusiveActive(BoryaEntity var0) {
      return var0.isPassenger()
         || var0.погиб()
         || var0.вОбмороке()
         || var0.isSleeping()
         || BoryaPetHelper.isAnyPetSessionActive(var0)
         || BoryaCookingHelper.isCookingActive(var0)
         || BoryaSmartChestHelper.isActive(var0)
         || CreeperRepairHelper.isRepairing(var0)
         || BoryaPortalAndSleepHelper.isSleepActive(var0)
         || PortalAndDimensionHelper.isEnteringPortal(var0)
         || BoryaCoopSocialHelper.isCoopActivityActive(var0)
         || BoryaCampHelper.isResting(var0);
   }

   private static void tickStareContest(BoryaEntity var0, ServerLevel var1) {
      UUID var2 = var0.getUUID();
      long var3 = var1.getGameTime();
      BoryaSocialPlayHelper.StareState var5 = STARE_STATES.get(var2);
      if (!isOtherExclusiveActive(var0)
         && !BoryaCampHelper.isActive(var0)
         && var0.getTarget() == null
         && (var0.tasks() == null || var0.tasks().current() == null)) {
         if (var5 != null && var5.active) {
            if (var0.tickCount % 10 == 0
               && !var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0), var0x -> var0x != null && var0x.isAlive()).isEmpty()) {
               STARE_STATES.remove(var2);
               NEXT_STARE_TICK.put(var2, var3 + 3600L);
            } else {
               Entity var9 = var1.getEntity(var5.playerUuid);
               if (!(
                  var9 instanceof ServerPlayer var7
                     && var7.isAlive()
                     && var7.level() == var1
                     && !(var7.distanceToSqr(var0) > 36.0)
                     && (var0.tickCount % 5 != 0 || isPlayerStaringAtBorya(var7, var0, 0.86))
               )) {
                  STARE_STATES.remove(var2);
                  NEXT_STARE_TICK.put(var2, var3 + 3600L);
                  if (var9 instanceof ServerPlayer var8 && var8.isAlive() && var8.level() == var1) {
                     BoryaReactionAnimHelper.playEmote(var0, var1, 4, 50);
                     BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.5F);
                     var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.9, var0.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
                     AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 1), "радость", 9, null, var8.getEyePosition());
                  }
               } else {
                  var0.getNavigation().stop();
                  BoryaCombatHelper.turnSmoothlyToward(var0, var7.getEyePosition(), 26.0F);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 1.0F);
                  if (var3 >= var5.endTick) {
                     STARE_STATES.remove(var2);
                     NEXT_STARE_TICK.put(var2, var3 + 3600L);
                     BoryaReactionAnimHelper.playEmote(var0, var1, 9, 55);
                     BoryaReactionAnimHelper.playEyeTrickSilent(var0, 6, 2.5F);
                     var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.9, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
                     AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 2), "удивление", 6, null, var7.getEyePosition());
                  }
               }
            }
         } else if (var3 >= NEXT_STARE_SCAN_TICK.getOrDefault(var2, 0L) && var3 >= NEXT_STARE_TICK.getOrDefault(var2, 0L)) {
            NEXT_STARE_SCAN_TICK.put(var2, var3 + 5L);
            ServerPlayer var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 4.5);
            if (var6 == null || var6.isSpectator() || var6.distanceToSqr(var0) > 20.25) {
               STARE_STATES.remove(var2);
            } else if (!isPlayerStaringAtBorya(var6, var0, 0.96)) {
               if (var5 != null) {
                  var5.chargeTicks = Math.max(0, var5.chargeTicks - 10);
                  if (var5.chargeTicks <= 0) {
                     STARE_STATES.remove(var2);
                  }
               }
            } else {
               if (var3 >= NEXT_STARE_MONSTER_SCAN_TICK.getOrDefault(var2, 0L)) {
                  NEXT_STARE_MONSTER_SCAN_TICK.put(var2, var3 + 15L);
                  if (!var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0), var0x -> var0x != null && var0x.isAlive()).isEmpty()) {
                     STARE_STATES.remove(var2);
                     return;
                  }
               }

               if (var5 == null || !var6.getUUID().equals(var5.playerUuid)) {
                  var5 = new BoryaSocialPlayHelper.StareState();
                  var5.playerUuid = var6.getUUID();
                  STARE_STATES.put(var2, var5);
               }

               var5.chargeTicks += 5;
               if (var5.chargeTicks >= 100) {
                  BoryaAfkAnimHelper.cancel(var0);
                  var5.active = true;
                  var5.endTick = var3 + 120L + RNG.nextInt(81);
                  NEXT_STARE_TICK.put(var2, var3 + 3600L);
                  var0.stop();
                  var0.getNavigation().stop();
                  BoryaCombatHelper.turnSmoothlyToward(var0, var6.getEyePosition(), 32.0F);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 3.0F);
                  AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 0), "прищур", 7, null, var6.getEyePosition());
               }
            }
         }
      } else {
         if (var5 != null && var5.active) {
            NEXT_STARE_TICK.put(var2, var3 + 3600L);
         }

         STARE_STATES.remove(var2);
      }
   }

   private static boolean isPlayerStaringAtBorya(ServerPlayer var0, BoryaEntity var1, double var2) {
      Vec3 var4 = var1.getEyePosition().subtract(var0.getEyePosition());
      double var5 = var4.length();
      if (var5 < 0.4) {
         return false;
      }

      Vec3 var7 = var0.getLookAngle().normalize();
      return var7.dot(var4.scale(1.0 / var5)) < var2 ? false : var0.hasLineOfSight(var1);
   }

   private static final class FetchJob {
      BoryaSocialPlayHelper.FetchPhase phase;
      UUID itemEntityId;
      UUID throwerUuid;
      ItemStack carriedItem = ItemStack.EMPTY;
      ItemStack savedMainHand = ItemStack.EMPTY;
      long startedTick;
      long untilTick;
   }

   private enum FetchPhase {
      CHASE,
      RETURN;
   }

   private static final class StareState {
      UUID playerUuid;
      int chargeTicks = 0;
      boolean active = false;
      long endTick = 0L;
   }
}
