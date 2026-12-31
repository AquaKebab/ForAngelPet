package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Foe;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.resources.ResourceKey;

public final class GhastAndCommandFixes {
   private static final Random RNG = new Random();
   private static final Set<UUID> HANDLED_FIREBALLS = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, Long> LAST_GHAST_MSG_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.OrderFollowState> FOLLOW_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_CHAT_CMD_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.LastBoryaLoc> LAST_BORYA_LOCS = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.PortalExitWalkState> PORTAL_EXIT_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.ComeHereSpotState> COME_HERE_SPOTS = new ConcurrentHashMap<>();
   private static final ThreadLocal<Boolean> CROSS_DIM_COME_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final String[] FOLLOW_ME_LINES = new String[]{
      "Понял, иду за тобой! Пока не скажешь «стой» — я рядом!",
      "Есть! Хвостиком за тобой, веди!",
      "Пошли! Следую за тобой, пока не остановишь!",
      "Хорошо, держусь за тобой!"
   };
   private static final String[] CATCH_UP_LINES = new String[]{
      "Фух, чуть отстал, еле догнал!",
      "Ой, потерял тебя на секунду — уже тут!",
      "Я прямо за тобой шёл, чуть задержался!",
      "Фух, догнал! Не убегай так быстро!",
      "Тут я, тут! Чуть замешкался позади!",
      "Уже рядом! Извини, немного отстал!"
   };
   private static final String[] GHAST_DEFLECT_LINES = new String[]{
      "ОТБИЛ ОБРАТНО В ГАСТА!! Лови свой шарик!",
      "Назад, огненный мячик!! Получай подачу!",
      "Ух, чётко отбил шар прямо в гаста!!",
      "Не попадёшь по нам!! Отправил обратно к хозяину!"
   };
   private static final String[] GHAST_SCARED_LINES = new String[]{
      "ААА, ШАР ГАСТА!! Страшно, отбегаю в сторону!!", "Ой-ой, слишком близко летит — прыгаем вбок!!"
   };
   private static final String[] GHAST_MISS_LINES = new String[]{"Ой, промахнулся по шару!! Ай!", "Блин, чуть-чуть не успел отбить... больно!!"};
   private static final String[] COME_HERE_LINES = new String[]{"Иду-иду! Уже бегу к тебе!", "Понял, спешу к тебе!", "Уже рядом, бегу!", "Ага, иду за тобой!"};
   private static final String[] WAIT_HERE_LINES = new String[]{
      "Хорошо, стою и жду тебя здесь!", "Понял, никуда не ухожу — посижу тут.", "Ладно, остаюсь на месте, позовёшь как будешь готов!"
   };

   private GhastAndCommandFixes() {
   }

   public static void clearAll() {
      HANDLED_FIREBALLS.clear();
      LAST_GHAST_MSG_TICK.clear();
      FOLLOW_STATES.clear();
      LAST_CHAT_CMD_TICK.clear();
      LAST_BORYA_LOCS.clear();
      PORTAL_EXIT_STATES.clear();
      COME_HERE_SPOTS.clear();
      CROSS_DIM_COME_ACTIVE.set(Boolean.FALSE);
      BuddyLifeHelper.clearAll();
      BoryaSmartBrain.clearAll();
      BoryaCuriosityHelper.clearAll();
      RainWaterHelper.clearAll();
      BoryaPingHelper.clearAll();
      CoopHuntHelper.clearAll();
      BoryaSmeltHelper.clearAll();
      BoryaXpShareHelper.clearAll();
      BoryaCombatHelper.clearAll();
   }

   public static boolean isFollowingPlayer(BoryaEntity var0) {
      return var0 != null && var0.switched("ходить за мной");
   }

   public static void cancelSpotAndFollowForExternalOrder(BoryaEntity var0) {
      if (var0 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      }
   }

   public static void clearComeHereSpot(BoryaEntity var0) {
      if (var0 != null) {
         COME_HERE_SPOTS.remove(var0.getUUID());
      }
   }

   public static boolean isWalkingToComeHereSpot(BoryaEntity var0) {
      return var0 != null && COME_HERE_SPOTS.containsKey(var0.getUUID());
   }

   public static Vec3 getComeHereSpotTarget(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      GhastAndCommandFixes.ComeHereSpotState var1 = COME_HERE_SPOTS.get(var0.getUUID());
      return var1 != null ? var1.targetVec : null;
   }

   public static void startComeHereSpotCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.getGameTime();
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.cancelPendingBoat(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         BoryaCaveEscapeHelper.scheduleFairCallRescue(var0, var1, var2);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 260L);
         var0.flip("ходить за мной", false);
         GhastAndCommandFixes.ComeHereSpotState var5 = new GhastAndCommandFixes.ComeHereSpotState();
         var5.targetVec = var2.position();
         var5.targetPos = var2.blockPosition();
         var5.callerId = var2.getUUID();
         var5.untilTick = var3 + 260L;
         COME_HERE_SPOTS.put(var0.getUUID(), var5);
         var0.sendTo(var5.targetPos, var2);
         var0.getNavigation().moveTo(var5.targetVec.x, var5.targetVec.y, var5.targetVec.z, 1.08);
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         if (!RainWaterHelper.tryHandleRainOrWaterCall(var0, var1, var2, "иди сюда", null)) {
            AddonSpeech.speakExact(var0, COME_HERE_LINES[RNG.nextInt(COME_HERE_LINES.length)], "радость", 9, null, var2.getEyePosition());
         }
      }
   }

   public static void startFollowMeCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.getGameTime();
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 220L);
         var0.flip("ходить за мной", true);
         var0.sendTo(var2.blockPosition(), var2);
         var0.getNavigation().moveTo(var2, 1.08);
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         if (!RainWaterHelper.tryHandleRainOrWaterCall(var0, var1, var2, "иди за мной", null)) {
            AddonSpeech.speakExact(var0, FOLLOW_ME_LINES[RNG.nextInt(FOLLOW_ME_LINES.length)], "радость", 9, null, var2.getEyePosition());
         }

         CoreBugFixHooks.onLegacyFollowStarted(var0);
      } else {
         CoreBugFixHooks.onLegacyFollowStarted(var0);
      }
   }

   public static void onWheelFollowSelected(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         var0.flip("ходить за мной", true);
         if (var2 != null) {
            var0.getNavigation().moveTo(var2, 1.28);
         }

         CoreBugFixHooks.onLegacyFollowStarted(var0);
      } else {
         CoreBugFixHooks.onLegacyFollowStarted(var0);
      }
   }

   public static void stopFollowingCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, true);
         var0.flip("ходить за мной", false);
         var0.getNavigation().stop();
         if (var2 != null) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         }

         AddonSpeech.speakExact(var0, WAIT_HERE_LINES[RNG.nextInt(WAIT_HERE_LINES.length)], "спокойно", 3, null, var2 != null ? var2.getEyePosition() : null);
      }
   }

   public static boolean isCrossDimTeleportActive() {
      return Boolean.TRUE.equals(CROSS_DIM_COME_ACTIVE.get());
   }

   public static void tickGhastFireballDefense(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      if (!BoryaCombatHelper.isIncapacitated(var0) && var1 != null) {
         if (HANDLED_FIREBALLS.size() > 64) {
            HANDLED_FIREBALLS.clear();
         }

         List var5 = var1.getEntitiesOfClass(
            LargeFireball.class,
            var0.getBoundingBox().inflate(14.0),
            var1x -> var1x.isAlive() && !(var1x.getOwner() instanceof BoryaEntity) && var0.hasLineOfSight(var1x)
         );
         if (!var5.isEmpty()) {
            long var6 = LAST_GHAST_MSG_TICK.getOrDefault(var0.getUUID(), 0L);

            for (LargeFireball var9 : var5) {
               Vec3 var10 = var9.getDeltaMovement();
               Vec3 var11 = var0.position().subtract(var9.position());
               boolean var12 = var11.dot(var10) > 0.0;
               boolean var13 = var2 != null && var2.position().subtract(var9.position()).dot(var10) > 0.0;
               if (var12 || var13) {
                  double var14 = var0.distanceToSqr(var9);
                  if (var14 > 81.0) {
                     if (var3 >= var6) {
                        LAST_GHAST_MSG_TICK.put(var0.getUUID(), var3 + 120L);
                        var0.eyes().вздрогнуть(var9.position(), 25);
                        AddonSpeech.speakExact(var0, "Осторожно, шар гаста летит!!", "испуг", 11, null, var9.position());
                     }
                  } else if (HANDLED_FIREBALLS.add(var9.getUUID())) {
                     float var16 = RNG.nextFloat();
                     if (var16 < 0.9F) {
                        Object var26 = var9.getOwner();
                        if (!(var26 instanceof Ghast) || !var26.isAlive()) {
                           List var18 = var1.getEntitiesOfClass(Ghast.class, var0.getBoundingBox().inflate(72.0), var0x -> var0x.isAlive());
                           if (!var18.isEmpty()) {
                              Ghast var28 = (Ghast)var18.get(0);
                              double var20 = var0.distanceToSqr(var28);

                              for (Ghast var23 : var18) {
                                 double var24 = var0.distanceToSqr(var23);
                                 if (var24 < var20) {
                                    var20 = var24;
                                    var28 = var23;
                                 }
                              }

                              var26 = var28;
                           }
                        }

                        Vec3 var27 = var9.position();
                        Vec3 var29;
                        if (var26 != null && var26.isAlive()) {
                           double var30 = var27.distanceTo(var26.position());
                           double var33 = Math.min(14.0, var30 / 1.5);
                           Vec3 var34 = var26.getDeltaMovement();
                           Vec3 var25 = new Vec3(
                              var26.getX() + var34.x * var33 * 0.5,
                              var26.getY() + var26.getBbHeight() * 0.5 + var34.y * var33 * 0.3,
                              var26.getZ() + var34.z * var33 * 0.5
                           );
                           var29 = var25.subtract(var27).normalize();
                        } else {
                           var29 = var10.lengthSqr() > 1.0E-4 ? var10.normalize().scale(-1.0) : var0.getLookAngle().normalize();
                        }

                        PortalAndDimensionHelper.facePointSmoothly(var0, var27);
                        var0.swing(InteractionHand.MAIN_HAND);
                        Vec3 var31 = var0.getEyePosition().add(var29.scale(1.55));
                        var9.discard();
                        LargeFireball var32 = new LargeFireball(var1, var0, var29, 1);
                        var32.setPos(var31.x, var31.y, var31.z);
                        var32.setDeltaMovement(var29.x * 1.45, var29.y * 1.45, var29.z * 1.45);
                        var32.accelerationPower = 0.1;
                        var32.hurtMarked = true;
                        HANDLED_FIREBALLS.add(var32.getUUID());
                        var1.addFreshEntity(var32);
                        var1.sendParticles(ParticleTypes.CRIT, var31.x, var31.y, var31.z, 10, 0.25, 0.25, 0.25, 0.1);
                        var1.playSound(null, var0.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.95F, 1.2F);
                        if (var3 >= var6) {
                           LAST_GHAST_MSG_TICK.put(var0.getUUID(), var3 + 100L);
                           AddonSpeech.speakExact(var0, GHAST_DEFLECT_LINES[RNG.nextInt(GHAST_DEFLECT_LINES.length)], "радость", 9, null, var31);
                        }

                        return;
                     }

                     if (var16 < 0.9F) {
                        double var17 = -var10.z;
                        double var19 = var10.x;
                        double var21 = Math.max(0.1, Math.hypot(var17, var19));
                        CoreBugFixHooks.safeGhastDodgeVelocity(var0, var17 / var21 * 0.36, 0.22, var19 / var21 * 0.36);
                        var0.eyes().вздрогнуть(var9.position(), 35);
                        if (var3 >= var6) {
                           LAST_GHAST_MSG_TICK.put(var0.getUUID(), var3 + 120L);
                           AddonSpeech.speakExact(var0, GHAST_SCARED_LINES[RNG.nextInt(GHAST_SCARED_LINES.length)], "испуг", 5, null, var9.position());
                        }

                        return;
                     }

                     PortalAndDimensionHelper.facePointSmoothly(var0, var9.position());
                     var0.swing(InteractionHand.MAIN_HAND);
                     if (var3 >= var6) {
                        LAST_GHAST_MSG_TICK.put(var0.getUUID(), var3 + 120L);
                        AddonSpeech.speakExact(var0, GHAST_MISS_LINES[RNG.nextInt(GHAST_MISS_LINES.length)], "испуг", 5, null, var9.position());
                     }
                  }
               }
            }
         }
      }
   }

   public static void tickForFriendTier4(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, AddonBoryaState.Data var3, long var4, double var6) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         if (!Foe.вНоре(var0) && var6 <= 144.0 && var2.getHealth() <= var2.getMaxHealth() * 0.4F && var4 >= var3.nextBerserkTick) {
            boolean var8 = PiglinBarterHelper.isBarteringActive(var0);
            List var9 = var1.getEntitiesOfClass(
               Monster.class,
               var0.getBoundingBox().inflate(8.0, 4.0, 8.0),
               var2x -> var2x.isAlive() && var0.hasLineOfSight(var2x) && (!var8 || !(var2x instanceof Piglin))
            );
            if (!var9.isEmpty()) {
               var3.nextBerserkTick = var4 + 800L;
               var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, false, true));
               var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0, false, true));
               Monster var10 = null;
               double var11 = Double.MAX_VALUE;

               for (Monster var14 : var9) {
                  if (var14 instanceof Mob) {
                     Monster var15 = var14;
                     var15.setTarget(var0);
                  }

                  double var26 = var0.distanceToSqr(var14);
                  if (!(var14 instanceof Creeper) && var26 <= 6.25) {
                     var14.knockback(0.45, var0.getX() - var14.getX(), var0.getZ() - var14.getZ());
                  }

                  if (!(var14 instanceof Creeper var17 && HumanCombatAndCreeper.isCreeperSwelling(var17)) && var26 < var11) {
                     var11 = var26;
                     var10 = var14;
                  }
               }

               if (var10 != null) {
                  CoreBugFixHooks.safeSetCombatTarget(var0, var10);
                  var0.sendTo(var10.blockPosition());
               }

               var0.eyes().лицоРеплики(11, 4.0F);
               var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 0.85F, 0.9F);
               Monster var23 = var10 != null ? var10 : (Monster)var9.get(0);
               AddonSpeech.speakExact(var0, "Держись, я прикрою!", "злой", 11, null, var23.getEyePosition());
            }
         }

         if (var6 <= 196.0 && var4 >= var3.nextAmbushWarnTick && !DragonFightHelper.isDragonAlive(var1)) {
            Vec3 var18 = var2.getLookAngle();
            Vec3 var19 = new Vec3(var18.x, 0.0, var18.z);
            if (var19.lengthSqr() > 1.0E-4) {
               var19 = var19.normalize();

               for (Monster var12 : var1.getEntitiesOfClass(
                  Monster.class,
                  var2.getBoundingBox().inflate(7.5, 3.0, 7.5),
                  var5 -> var5.isAlive()
                     && var4 >= var3.warnedAmbushMobs.getOrDefault(var5.getUUID(), 0L)
                     && var0.hasLineOfSight(var5)
                     && (var5 instanceof Creeper && var2.distanceToSqr(var5) <= 56.25 || var2.distanceToSqr(var5) <= 30.25 && var5.getTarget() == var2)
               )) {
                  Vec3 var24 = var12.position().subtract(var2.position());
                  Vec3 var25 = new Vec3(var24.x, 0.0, var24.z);
                  if (!(var25.lengthSqr() < 0.8) && var25.normalize().dot(var19) < -0.15) {
                     var3.warnedAmbushMobs.put(var12.getUUID(), var4 + 2400L);
                     var3.nextAmbushWarnTick = var4 + 1200L;
                     if (var3.warnedAmbushMobs.size() > 48) {
                        var3.warnedAmbushMobs.clear();
                     }

                     var12.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
                     var0.eyes().вздрогнуть(var12.getEyePosition(), 35);
                     if (var0.getTarget() == null && !(var12 instanceof Creeper var27 && HumanCombatAndCreeper.isCreeperSwelling(var27))) {
                        CoreBugFixHooks.safeSetCombatTarget(var0, var12);
                     }

                     var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.7F, 1.1F);
                     String var28 = var12 instanceof Creeper ? "СЗАДИ КРИПЕР!! Осторожнее!" : "Осторожно, прямо со спины моб подкрался!";
                     AddonSpeech.speakExact(var0, var28, "испуг", 11, null, var12.getEyePosition());
                     break;
                  }
               }
            }
         }
      }
   }

   public static boolean tryHandlePriorityChatCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String[] var4) {
      if (!BoryaCombatHelper.isIncapacitated(var0) && var1 != null && var2 != null && var3 != null && !var3.isEmpty()) {
         long var5 = var1.getGameTime();
         Long var7 = LAST_CHAT_CMD_TICK.get(var0.getUUID());
         if (var7 != null && var5 - var7 < 4L) {
            return false;
         }

         if (PlayerEmotionAndReactionsHelper.tryHandleApology(var0, var2, var3)) {
            LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
            return true;
         }

         boolean var8 = var3.contains("вылезь из лодки")
            || var3.contains("слезь с лодки")
            || var3.contains("вылезай из лодки")
            || var3.contains("выйди из лодки")
            || var3.contains("слезай с лодки")
            || var3.contains("выходи из лодки");
         if (var8) {
            LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
            BoryaSmartBrain.requestDismountBoat(var0, var1, var2);
            return true;
         }

         boolean var9 = var3.contains("сядь в лодку")
            || var3.contains("садись в лодку")
            || var3.contains("залезь в лодку")
            || var3.contains("залезай в лодку")
            || var3.equals("в лодку")
            || var3.contains("боря в лодку")
            || var3.contains("поплыли в лодке");
         if (var9) {
            LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
            BoryaSmartBrain.requestBoardBoat(var0, var1, var2);
            return true;
         }

         boolean var10 = var3.equals("отмена")
            || var3.equals("отмени")
            || var3.equals("стоп")
            || var3.equals("боря стоп")
            || var3.equals("хватит")
            || var3.equals("боря хватит")
            || var3.contains("отмени задание")
            || var3.contains("брось это");
         if (!var10
            || !PortalAndDimensionHelper.isGuidingToPortal(var0)
               && !PortalAndDimensionHelper.isEnteringPortal(var0)
               && !PiglinBarterHelper.isBarteringActive(var0)
               && !DragonFightHelper.isManualFocusActive(var0)
               && !BoryaSmeltHelper.isSmeltingActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)) {
            boolean var11 = var3.equals("стой")
               || var3.startsWith("стой ")
               || var3.endsWith(" стой")
               || var3.contains("жди тут")
               || var3.contains("жди здесь")
               || var3.contains("подожди тут")
               || var3.contains("останься тут")
               || var3.contains("останься здесь")
               || var3.contains("не иди за мной")
               || var3.contains("не ходи за мной");
            if (var11) {
               LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
               stopFollowingCommand(var0, var1, var2);
               return true;
            }

            boolean var12 = var3.contains("ходи за мной")
               || var3.contains("иди за мной")
               || var3.contains("пошли со мной")
               || var3.equals("за мной")
               || var3.endsWith(" за мной");
            if (var12) {
               LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
               startFollowMeCommand(var0, var1, var2);
               return true;
            }

            boolean var13 = var3.contains("иди сюда")
               || var3.contains("ко мне")
               || var3.contains("иди ко мне")
               || var3.contains("подойди")
               || var3.equals("сюда")
               || var3.equals("боря сюда")
               || var3.equals("сюда иди");
            if (var13) {
               LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
               startComeHereSpotCommand(var0, var1, var2);
               return true;
            }

            if (!var3.contains("сколько опыта") && !var3.contains("сколько у тебя опыта")) {
               boolean var14 = var3.contains("дай опыт")
                  || var3.contains("скинь опыт")
                  || var3.contains("отдай опыт")
                  || var3.contains("поделись опытом")
                  || var3.contains("сбрось опыт")
                  || var3.contains("кинь опыт");
               if (var14) {
                  LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                  BoryaXpShareHelper.requestDropXp(var0, var1, var2);
                  return true;
               } else {
                  boolean var15 = var3.contains("дай еды")
                     || var3.contains("дай поесть")
                     || var3.contains("поделись едой")
                     || var3.contains("дай покушать")
                     || var3.contains("скинь еды")
                     || var3.contains("кинь еды")
                     || var3.contains("еду дай")
                     || var3.contains("есть еда")
                     || var3.equals("хочу есть")
                     || var3.contains("боря дай еды")
                     || var3.contains("дай перекусить");
                  if (var15) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.handleGiveCookedFoodRequest(var0, var1, var2);
                     return true;
                  } else if (var3.contains("печник") || var3.contains("автоплавк") || var3.contains("авто-плавк") || var3.contains("авто плавк")) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.toggleAutoSmelt(var0, var1, var2);
                     return true;
                  } else if (var3.contains("забери из печк") || var3.contains("забери из плавильн") || var3.contains("забери готовое")) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "collect");
                     return true;
                  } else if (var3.contains("пожарь еду") || var3.contains("пожарь мясо") || var3.contains("приготовь еду") || var3.contains("жарь еду")) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "food");
                     return true;
                  } else if (var3.contains("переплавь руд") || var3.contains("плавь руд") || var3.contains("выплавь руд")) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "ore");
                     return true;
                  } else if (var3.contains("переплавь") || var3.contains("пожарь") || var3.contains("растопи печк") || var3.contains("в печку")) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "all");
                     return true;
                  } else if (PortalAndDimensionHelper.tryHandlePortalChat(var0, var1, var2, var3, var4)) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     return true;
                  } else if (BoryaChatCommands.tryExecute(var0, var1, var2, var3, var4)) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     return true;
                  } else if (tryHandleFriendlyCoopChat(var0, var1, var2, var3, var5)) {
                     LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
                     return true;
                  } else {
                     return false;
                  }
               }
            } else {
               LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
               BoryaXpShareHelper.reportStoredXp(var0, var2);
               return true;
            }
         } else {
            LAST_CHAT_CMD_TICK.put(var0.getUUID(), var5);
            PortalAndDimensionHelper.cancelActiveOrders(var0);
            PiglinBarterHelper.stopBarter(var0, null, false);
            DragonFightHelper.stopManualFocus(var0);
            BoryaSmeltHelper.cancelSmelt(var0);
            AddonBoryaState.stopOrder(var0);
            clearPausedFollow(var0);
            PortalAndDimensionHelper.interruptCompetingTasks(var0);
            var0.getNavigation().stop();
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
            AddonSpeech.speakExact(var0, "Понял, всё отменяю! Что делаем дальше?", "спокойно", 3, null, var2.getEyePosition());
            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean tryHandleFriendlyCoopChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, long var4) {
      Vec3 var6 = var2.getEyePosition();
      if (var3.contains("молодец")
         || var3.contains("хороший кот")
         || var3.contains("умница")
         || var3.contains("лучший друг")
         || var3.contains("ты лучший")
         || var3.contains("красавчик")
         || var3.equals("спасибо")
         || var3.startsWith("спасибо ")
         || var3.contains("спасибо боря")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.2, var0.getZ(), 6, 0.35, 0.3, 0.35, 0.02);
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.7F, 1.15F);
         String[] var14 = new String[]{
            "Мурр, спасибо!! С тобой в команде — хоть на край света!",
            "Хех, я стараюсь! Ты тоже отличный напарник!",
            "Ой, аж уши покраснели... Всегда рад помочь, друг!",
            "Мяу! Когда хвалишь — сразу сил вдвое больше!"
         };
         AddonSpeech.speakExact(var0, var14[RNG.nextInt(var14.length)], "радость", 9, "CELEBRATE_HOP", var6);
         return true;
      }

      if (var3.contains("как дела") || var3.contains("как ты") || var3.contains("как настроение") || var3.contains("ты как")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         float var13 = var0.getHealth() / Math.max(1.0F, var0.getMaxHealth());
         String var15;
         if (var13 < 0.5F) {
            var15 = "Честно говоря, потрёпанный немного... Подлечиться бы едой, а так держусь!";
         } else if (PortalAndDimensionHelper.isNether(var1)) {
            var15 = "Жарковато тут в Аду, но рядом с тобой спокойно! Куда дальше?";
         } else if (PortalAndDimensionHelper.isEnd(var1)) {
            var15 = "В Энде немного жутковато, зато красиво! Я начеку!";
         } else {
            String[] var16 = new String[]{
               "Отлично! Хвост трубой, усы бодрячком — готов к приключениям!",
               "Супер! Рад, что мы вместе бегаем по миру. Какие планы?",
               "Всё замечательно! Только рыбки бы попозже... шучу, я готов идти!"
            };
            var15 = var16[RNG.nextInt(var16.length)];
         }

         AddonSpeech.speakExact(var0, var15, "радость", 9, null, var6);
         return true;
      } else if (var3.contains("что в мешке") || var3.contains("что у тебя в мешке") || var3.contains("что у тебя есть")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         int var12 = 0;
         int var8 = 0;
         Container var9 = var0.bag();
         if (var9 != null) {
            for (int var10 = 0; var10 < var9.getContainerSize(); var10++) {
               ItemStack var11 = var9.getItem(var10);
               if (!var11.isEmpty()) {
                  var12++;
                  var8 += var11.getCount();
               }
            }
         }

         String var17 = var12 == 0
            ? "В мешке пока пусто — нажми Shift + ПКМ по мне, можешь сложить туда вещи!"
            : "В мешке занято " + var12 + " слотов (всего " + var8 + " шт.)! Открой на Shift + ПКМ, посмотри сам!";
         AddonSpeech.speakExact(var0, var17, "спокойно", 3, null, var6);
         return true;
      } else {
         if (var3.equals("привет") || var3.startsWith("привет ") || var3.contains("здарова") || var3.contains("приветик")) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var6);
            String[] var7 = new String[]{
               "Привееет!! Ну что, куда сегодня отправимся?", "Здарова, напарник! Я уже готов к приключениям!", "Мяу, привет! Рад тебя видеть!"
            };
            AddonSpeech.speakExact(var0, var7[RNG.nextInt(var7.length)], "радость", 9, null, var6);
            return true;
         }

         if (!var3.contains("спокойной ночи") && !var3.contains("сладких снов")) {
            return false;
         }

         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         AddonSpeech.speakExact(var0, "Спокойной ночи! Я покараулю, чтобы монстры не мешали.", "спокойно", 3, null, var6);
         return true;
      }
   }

   public static void tickResponsiveAssist(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         if (!BoryaCombatHelper.abortAllIfIncapacitated(var0)) {
            long var2 = var1.getGameTime();
            GhastAndCommandFixes.LastBoryaLoc var4 = LAST_BORYA_LOCS.computeIfAbsent(var0.getUUID(), var0x -> new GhastAndCommandFixes.LastBoryaLoc());
            var4.dimKey = var1.dimension();
            var4.chunkX = var0.blockPosition().getX() >> 4;
            var4.chunkZ = var0.blockPosition().getZ() >> 4;
            var4.updatedTick = var2;
            boolean var5 = tickPortalExitWalkOut(var0, var1, var2);
            tickComeHereSpotWalk(var0, var1, var2);
            BoryaPingHelper.tick(var0, var1, var2);
            BoryaSmeltHelper.tick(var0, var1, var2);
            BoryaXpShareHelper.tick(var0, var1, var2);
            CoopHuntHelper.tick(var0, var1, var2);
            BoryaSmartBrain.tickBoatBoarding(var0, var1, var2);
            if (!var5) {
               BoryaSmartBrain.tickBuddyProximity(var0, var1, var2);
               BoryaSmartBrain.tickStuckRecovery(var0, var1, var2);
            }

            if (PiglinBarterHelper.isBarteringActive(var0)) {
               if (var0.getTarget() instanceof Piglin) {
                  CoreBugFixHooks.safeSetCombatTarget(var0, null);
               }

               if (var0.getLastHurtByMob() instanceof Piglin) {
                  var0.setLastHurtByMob(null);
               }
            }

            GhastAndCommandFixes.OrderFollowState var6 = FOLLOW_STATES.computeIfAbsent(var0.getUUID(), var0x -> new GhastAndCommandFixes.OrderFollowState());
            boolean var7 = var5
               || PortalAndDimensionHelper.isGuidingToPortal(var0)
               || PortalAndDimensionHelper.isEnteringPortal(var0)
               || PiglinBarterHelper.isBarteringActive(var0)
               || BoryaSmeltHelper.isSmeltingActive(var0)
               || BoryaSmeltHelper.isDeliveringFood(var0)
               || BoryaXpShareHelper.isDeliveringXp(var0)
               || CoopHuntHelper.isCoopHunting(var0)
               || BoryaPingHelper.hasActivePingOrder(var0);
            if (var7) {
               if (!var6.pausedFollow) {
                  var6.savedFollowValue = var0.switched("ходить за мной");
                  var6.pausedFollow = true;
                  if (var6.savedFollowValue) {
                     CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", false);
                  }
               } else if (var0.switched("ходить за мной")) {
                  CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", false);
               }

               if (var2 - var6.lastMoveCheckTick >= 24L) {
                  double var8 = (var0.getX() - var6.lastX) * (var0.getX() - var6.lastX)
                     + (var0.getZ() - var6.lastZ) * (var0.getZ() - var6.lastZ);
                  var6.lastX = var0.getX();
                  var6.lastZ = var0.getZ();
                  var6.lastMoveCheckTick = var2;
                  if (var8 < 0.08 && var0.onGround() && !var0.getNavigation().isDone()) {
                     var0.setDeltaMovement(var0.getDeltaMovement().x, 0.42, var0.getDeltaMovement().z);
                     var0.hurtMarked = true;
                  }
               }
            } else if (var6.pausedFollow) {
               var6.pausedFollow = false;
               if (var6.savedFollowValue) {
                  CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", true);
               }
            }
         }
      }
   }

   public static void clearPausedFollow(BoryaEntity var0) {
      if (var0 != null) {
         GhastAndCommandFixes.OrderFollowState var1 = FOLLOW_STATES.get(var0.getUUID());
         if (var1 != null) {
            var1.pausedFollow = false;
         }
      }
   }

   private static void tickComeHereSpotWalk(BoryaEntity var0, ServerLevel var1, long var2) {
      GhastAndCommandFixes.ComeHereSpotState var4 = COME_HERE_SPOTS.get(var0.getUUID());
      if (var4 != null) {
         if (var2 <= var4.untilTick && !var0.switched("ходить за мной")) {
            double var5 = var0.getX() - var4.targetVec.x;
            double var7 = var0.getY() - var4.targetVec.y;
            double var9 = var0.getZ() - var4.targetVec.z;
            double var11 = var5 * var5 + var7 * var7 + var9 * var9;
            if (var11 <= 3.24) {
               COME_HERE_SPOTS.remove(var0.getUUID());
               var0.getNavigation().stop();
               if ((var4.callerId != null ? var1.getEntity(var4.callerId) : null) instanceof ServerPlayer var14) {
                  PortalAndDimensionHelper.facePointSmoothly(var0, var14.getEyePosition());
                  var0.eyes().смотреть(var14.getEyePosition(), false);
               }
            } else {
               if (var2 % 14L == 0L || var0.getNavigation().isDone()) {
                  var0.getNavigation().moveTo(var4.targetVec.x, var4.targetVec.y, var4.targetVec.z, 1.08);
               }
            }
         } else {
            COME_HERE_SPOTS.remove(var0.getUUID());
         }
      }
   }

   public static boolean tryCrossDimensionComeHere(ServerLevel var0, ServerPlayer var1, String var2) {
      return CoreBugFixHooks.safeTryCrossDimensionComeHere(var0, var1, var2);
   }

   public static void onAfterPortalExit(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive()) {
         var0.setPortalCooldown();
         var0.getNavigation().stop();
         var0.setDeltaMovement(0.0, 0.0, 0.0);
         BlockPos var2 = var0.blockPosition();
         BlockPos var3 = findPortalStepOutSpot(var1, var2);
         if (isDirectPortalBlock(var1, var2) && var3 != null) {
            double var4 = (var2.getX() + var3.getX()) * 0.5 + 0.5;
            double var6 = (var2.getZ() + var3.getZ()) * 0.5 + 0.5;
            BlockPos var8 = new BlockPos(Mth.floor(var4), var3.getY(), Mth.floor(var6));
            if (isCleanSafeStandable(var1, var8)) {
               var0.setPos(var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5);
            } else {
               var0.setPos(var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5);
            }

            var0.setDeltaMovement(0.0, 0.0, 0.0);
            var0.hurtMarked = true;
         }

         if (var3 != null) {
            GhastAndCommandFixes.PortalExitWalkState var9 = new GhastAndCommandFixes.PortalExitWalkState();
            var9.exitTarget = var3;
            var9.untilTick = var1.getGameTime() + 70L;
            PORTAL_EXIT_STATES.put(var0.getUUID(), var9);
            var0.getNavigation().moveTo(var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5, 1.18);
            PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var3));
         }
      }
   }

   private static boolean tickPortalExitWalkOut(BoryaEntity var0, ServerLevel var1, long var2) {
      GhastAndCommandFixes.PortalExitWalkState var4 = PORTAL_EXIT_STATES.get(var0.getUUID());
      if (var4 == null) {
         return false;
      }

      if (var2 <= var4.untilTick && var4.exitTarget != null) {
         double var5 = var4.exitTarget.getX() + 0.5 - var0.getX();
         double var7 = var4.exitTarget.getZ() + 0.5 - var0.getZ();
         double var9 = var5 * var5 + var7 * var7;
         if (var9 <= 0.45 && !isPortalBlockOrAdjacent(var1, var0.blockPosition())) {
            PORTAL_EXIT_STATES.remove(var0.getUUID());
            var0.getNavigation().stop();
            var0.setDeltaMovement(0.0, var0.getDeltaMovement().y, 0.0);
            return false;
         }

         if (var2 % 5L == 0L) {
            var0.getNavigation().moveTo(var4.exitTarget.getX() + 0.5, var4.exitTarget.getY(), var4.exitTarget.getZ() + 0.5, 1.18);
         }

         if (isDirectPortalBlock(var1, var0.blockPosition())) {
            double var11 = Math.max(0.1, Math.hypot(var5, var7));
            var0.setDeltaMovement(var5 / var11 * 0.22, var0.getDeltaMovement().y, var7 / var11 * 0.22);
            var0.hurtMarked = true;
         }

         return true;
      } else {
         PORTAL_EXIT_STATES.remove(var0.getUUID());
         var0.getNavigation().stop();
         return false;
      }
   }

   private static BlockPos findPortalStepOutSpot(ServerLevel var0, BlockPos var1) {
      int[] var2 = new int[]{2, 3, 1, 4};

      for (int var6 : var2) {
         BlockPos var7 = null;
         double var8 = Double.MAX_VALUE;

         for (int var10 = -var6; var10 <= var6; var10++) {
            for (int var11 = -var6; var11 <= var6; var11++) {
               if (Math.max(Math.abs(var10), Math.abs(var11)) == var6) {
                  for (int var12 = 0; var12 <= 1; var12++) {
                     BlockPos var13 = var1.offset(var10, var12, var11);
                     if (isCleanSafeStandable(var0, var13) && (var6 >= 2 ? !isPortalBlockOrAdjacent(var0, var13) : !isDirectPortalBlock(var0, var13))) {
                        double var14 = var10 * var10 + var11 * var11 + var12 * 1.5;
                        if (var14 < var8) {
                           var8 = var14;
                           var7 = var13;
                        }
                     }
                  }

                  BlockPos var16 = var1.offset(var10, -1, var11);
                  if (isCleanSafeStandable(var0, var16) && (var6 >= 2 ? !isPortalBlockOrAdjacent(var0, var16) : !isDirectPortalBlock(var0, var16))) {
                     double var17 = var10 * var10 + var11 * var11 + 2.0;
                     if (var17 < var8) {
                        var8 = var17;
                        var7 = var16;
                     }
                  }
               }
            }
         }

         if (var7 != null) {
            return var7;
         }
      }

      return findSafeNonPortalExitSpot(var0, var1, 5);
   }

   private static boolean isDirectPortalBlock(ServerLevel var0, BlockPos var1) {
      Block var2 = var0.getBlockState(var1).getBlock();
      Block var3 = var0.getBlockState(var1.above()).getBlock();
      return var2 instanceof NetherPortalBlock || var2 instanceof EndPortalBlock || var3 instanceof NetherPortalBlock || var3 instanceof EndPortalBlock;
   }

   private static BoryaEntity findAwakeBoryaInWorld(ServerLevel var0, ResourceKey<Level> var1) {
      for (Entity var3 : var0.getAllEntities()) {
         if (var3 instanceof BoryaEntity var4 && !BoryaCombatHelper.isIncapacitated(var4)) {
            return var4;
         }
      }

      for (GhastAndCommandFixes.LastBoryaLoc var8 : LAST_BORYA_LOCS.values()) {
         if (var8 != null && var1.equals(var8.dimKey)) {
            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var5 = -1; var5 <= 1; var5++) {
                  var0.getChunk(var8.chunkX + var9, var8.chunkZ + var5);
               }
            }

            for (Entity var11 : var0.getAllEntities()) {
               if (var11 instanceof BoryaEntity var6 && !BoryaCombatHelper.isIncapacitated(var6)) {
                  return var6;
               }
            }
         }
      }

      return null;
   }

   private static Vec3 findSafeBehindPlayerSpot(ServerLevel var0, ServerPlayer var1) {
      Vec3 var2 = var1.position();
      Vec3 var3 = var1.getLookAngle();
      double var4 = var3.x;
      double var6 = var3.z;
      double var8 = Math.hypot(var4, var6);
      if (var8 < 1.0E-4) {
         var4 = 0.0;
         var6 = 1.0;
      } else {
         var4 /= var8;
         var6 /= var8;
      }

      double var10 = -var4;
      double var12 = -var6;
      double var14 = Math.atan2(var12, var10);
      int var16 = Mth.floor(var2.y);
      double[] var17 = new double[]{4.8, 4.2, 5.5, 6.0, 4.0};
      double[] var18 = new double[]{0.0, 16.0, -16.0, 32.0, -32.0, 48.0, -48.0};
      BlockPos var19 = scanArcForSafeSpot(var0, var2, var16, var14, var17, var18);
      if (var19 != null) {
         return new Vec3(var19.getX() + 0.5, var19.getY(), var19.getZ() + 0.5);
      }

      double[] var20 = new double[]{3.2, 6.8, 2.6, 7.5};
      double[] var21 = new double[]{0.0, 25.0, -25.0, 60.0, -60.0, 85.0, -85.0};
      var19 = scanArcForSafeSpot(var0, var2, var16, var14, var20, var21);
      if (var19 != null) {
         return new Vec3(var19.getX() + 0.5, var19.getY(), var19.getZ() + 0.5);
      }

      BlockPos var22 = findSafeNonPortalExitSpot(var0, var1.blockPosition(), 5);
      return var22 != null ? new Vec3(var22.getX() + 0.5, var22.getY(), var22.getZ() + 0.5) : var2;
   }

   private static BlockPos scanArcForSafeSpot(ServerLevel var0, Vec3 var1, int var2, double var3, double[] var5, double[] var6) {
      int[] var7 = new int[]{0, 1, -1, 2, -2, 3, -3};

      for (double var11 : var5) {
         for (double var16 : var6) {
            double var18 = var3 + Math.toRadians(var16);
            int var20 = Mth.floor(var1.x + Math.cos(var18) * var11);
            int var21 = Mth.floor(var1.z + Math.sin(var18) * var11);

            for (int var25 : var7) {
               BlockPos var26 = new BlockPos(var20, var2 + var25, var21);
               if (isCleanSafeStandable(var0, var26)) {
                  return var26;
               }
            }
         }
      }

      return null;
   }

   private static BlockPos findSafeNonPortalExitSpot(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = 2; var6 <= var2; var6++) {
         for (int var7 = -var6; var7 <= var6; var7++) {
            for (int var8 = -var6; var8 <= var6; var8++) {
               if (Math.max(Math.abs(var7), Math.abs(var8)) == var6) {
                  for (int var9 = -2; var9 <= 2; var9++) {
                     BlockPos var10 = var1.offset(var7, var9, var8);
                     if (isCleanSafeStandable(var0, var10) && !isPortalBlockOrAdjacent(var0, var10)) {
                        double var11 = var7 * var7 + var8 * var8 + Math.abs(var9) * 2.0;
                        if (var11 < var4) {
                           var4 = var11;
                           var3 = var10;
                        }
                     }
                  }
               }
            }
         }

         if (var3 != null) {
            return var3;
         }
      }

      for (int var13 = 1; var13 <= var2; var13++) {
         for (int var14 = -var13; var14 <= var13; var14++) {
            for (int var15 = -var13; var15 <= var13; var15++) {
               for (int var16 = -2; var16 <= 2; var16++) {
                  BlockPos var17 = var1.offset(var14, var16, var15);
                  if (isCleanSafeStandable(var0, var17)) {
                     return var17;
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isCleanSafeStandable(ServerLevel var0, BlockPos var1) {
      BlockPos var2 = var1.below();
      BlockPos var3 = var1.above();
      BlockState var4 = var0.getBlockState(var2);
      BlockState var5 = var0.getBlockState(var1);
      BlockState var6 = var0.getBlockState(var3);
      if (var4.getCollisionShape(var0, var2).isEmpty()) {
         return false;
      } else if (isHazardOrPortal(var4) || isHazardOrPortal(var5) || isHazardOrPortal(var6)) {
         return false;
      } else {
         return !var5.getFluidState().isEmpty() || !var6.getFluidState().isEmpty()
            ? false
            : var5.getCollisionShape(var0, var1).isEmpty() && var6.getCollisionShape(var0, var3).isEmpty();
      }
   }

   private static boolean isHazardOrPortal(BlockState var0) {
      Block var1 = var0.getBlock();
      return var1 instanceof NetherPortalBlock
         || var1 instanceof EndPortalBlock
         || var1 instanceof FireBlock
         || var1 instanceof SoulFireBlock
         || var1 instanceof MagmaBlock
         || var1 instanceof CactusBlock;
   }

   private static boolean isPortalBlockOrAdjacent(ServerLevel var0, BlockPos var1) {
      for (int var2 = -1; var2 <= 1; var2++) {
         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = 0; var4 <= 1; var4++) {
               Block var5 = var0.getBlockState(var1.offset(var2, var4, var3)).getBlock();
               if (var5 instanceof NetherPortalBlock || var5 instanceof EndPortalBlock) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static float faceYawTowards(Vec3 var0, Vec3 var1) {
      double var2 = var1.x - var0.x;
      double var4 = var1.z - var0.z;
      return (float)(Math.atan2(var4, var2) * (180.0 / Math.PI)) - 90.0F;
   }

   private static final class ComeHereSpotState {
      Vec3 targetVec;
      BlockPos targetPos;
      UUID callerId;
      long untilTick;
   }

   private static final class LastBoryaLoc {
      ResourceKey<Level> dimKey;
      int chunkX;
      int chunkZ;
      long updatedTick;
   }

   private static final class OrderFollowState {
      boolean pausedFollow;
      boolean savedFollowValue;
      double lastX;
      double lastZ;
      long lastMoveCheckTick;
   }

   private static final class PortalExitWalkState {
      BlockPos exitTarget;
      long untilTick;
   }
}
