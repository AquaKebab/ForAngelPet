package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;

public final class HumanCombatAndCreeper {
   private static final String[] CREEPER_UPSET_LINES = new String[]{
      "эх, всё-таки бахнул... жалко, не успел уберечь",
      "ой-ой... ну вот, опять воронка. обидно как-то",
      "блин, рванул-таки зелёный... аж настроение пропало",
      "уф, не уберёг... прости, я правда старался его отвести",
      "ну зачем он так громко... теперь яму засыпать, грустно",
      "эх, чуть-чуть не хватило... не люблю когда они взрываются",
      "ой, дымится всё... аж усы поникли от такого",
      "эх, проглядел зелёного... обидно, хорошо хоть целы",
      "бум и всё разлетелось... ну вот, испортил всю полянку",
      "мда, крипер своего добился... ладно, в следующий раз подальше отойду",
      "ух, аж сердце ёкнуло... жаль что не вышло его остановить",
      "опять эта зелёная зараза рванула... прямо руки опускаются",
      "эх... такая тишина была, и на тебе — бабах. грустно",
      "прости, не вышло его удержать... самому неприятно, честное слово",
      "ну вот, дыра в земле и пыль в носу... не задалось с этим крипером",
      "эх, рванул всё-таки... пойду потише, а то совсем расстроился"
   };
   private static final String[] CREEPER_UPSET_VOICES = new String[]{"ворчит", "ворчит", "ворчит", "испуг"};
   private static final int[] CREEPER_UPSET_FACES = new int[]{12, 12, 14, 5};
   private static final String[] CREEPER_CAUTION_LINES = new String[]{
      "тихо-тихо, там крипер... отойду подальше, не дай бог рванёт",
      "зелёный шипун рядом, держим дистанцию!",
      "аккуратнее, крипер близко — лучше обойдём стороной",
      "не подхожу к нему близко, пусть сам сдувается!",
      "стой, там крипер! не лезем вплотную, чтобы не бахнул"
   };
   private static final String[] CREEPER_SHOVE_LINES = new String[]{
      "отойди от него, крипер!!", "аккуратнее! оттолкнул его, отходим оба!", "не лезь к нам, зелёный! отходим подальше!"
   };
   private static final Map<UUID, List<Integer>> UPSET_BAGS = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_UPSET_INDEX = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_RETREAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, HumanCombatAndCreeper.CombatPatternState> COMBAT_PATTERNS = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> LAST_RETREAT_STRIKE_TICK = new ConcurrentHashMap<>();

   private HumanCombatAndCreeper() {
   }

   public static void clearAll() {
      UPSET_BAGS.clear();
      LAST_UPSET_INDEX.clear();
      LAST_RETREAT_TICK.clear();
      COMBAT_PATTERNS.clear();
      LAST_RETREAT_STRIKE_TICK.clear();
   }

   private static int nextUpsetLineIndex(UUID var0) {
      List var1 = UPSET_BAGS.computeIfAbsent(var0, var0x -> new ArrayList<>());
      if (var1.isEmpty()) {
         for (int var2 = 0; var2 < CREEPER_UPSET_LINES.length; var2++) {
            var1.add(var2);
         }

         Collections.shuffle(var1, RNG);
         Integer var3 = LAST_UPSET_INDEX.get(var0);
         if (var3 != null && var1.size() > 1 && ((Integer)var1.get(var1.size() - 1)).equals(var3)) {
            Collections.swap(var1, 0, var1.size() - 1);
         }
      }

      int var4 = (Integer)var1.remove(var1.size() - 1);
      LAST_UPSET_INDEX.put(var0, var4);
      return var4;
   }

   public static void onCreeperExploded(Creeper var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var2) {
         List var3 = var2.getEntitiesOfClass(BoryaEntity.class, var0.getBoundingBox().inflate(20.0), var0x -> var0x.isAlive() && !var0x.вОбмороке());
         if (!var3.isEmpty()) {
            long var4 = var2.getGameTime();

            for (Object var7 : var3) {
               AddonBoryaState.Data var8 = AddonBoryaState.of((BoryaEntity)var7);
               var8.creeperAlertUntilTick = 0L;
               var8.creeperShameUntilTick = var4 + 160L;
               double var9 = ((BoryaEntity)var7).meters().value("энергия");
               if (var9 > 0.25) {
                  ((BoryaEntity)var7).meters().set("энергия", Math.max(0.25, var9 - 0.015));
               }

               ((BoryaEntity)var7).eyes().смотреть(var0.position(), false);
               ((BoryaEntity)var7).eyes().лицоРеплики(12, 3.5F);
               var2.sendParticles(
                  ParticleTypes.SMOKE,
                  ((BoryaEntity)var7).getX(),
                  ((BoryaEntity)var7).getY() + 1.0,
                  ((BoryaEntity)var7).getZ(),
                  6,
                  0.25,
                  0.3,
                  0.25,
                  0.02
               );
               var2.playSound((Player)null, ((BoryaEntity)var7).blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.55F, 0.85F);
               if (var4 >= var8.nextCreeperStopLineTick && !((BoryaEntity)var7).isSleeping()) {
                  var8.nextCreeperStopLineTick = var4 + 80L;
                  int var11 = nextUpsetLineIndex(((BoryaEntity)var7).getUUID());
                  String var12 = CREEPER_UPSET_LINES[var11];
                  String var13 = CREEPER_UPSET_VOICES[var11 % CREEPER_UPSET_VOICES.length];
                  int var14 = CREEPER_UPSET_FACES[var11 % CREEPER_UPSET_FACES.length];
                  String var15 = var11 % 4 == 0 ? "SHOCK_BACK" : null;
                  AddonSpeech.speakExact((BoryaEntity)var7, var12, var13, var14, var15, var0.position());
               }
            }
         }
      }
   }

   public static void tickFast(BoryaEntity var0) {
      if (var0.level() instanceof ServerLevel var2 && var0.isAlive()) {
         long var3 = var2.getGameTime();
         AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
         boolean var6 = var0.isSleeping();
         if (var5.wasSleeping && !var6 && !var0.вОбмороке()) {
            ServerPlayer var7 = findNearestPlayer(var2, var0, 24.0);
            Vec3 var8 = var7 != null ? var7.getEyePosition() : null;
            AddonSpeech.speak(var0, AddonSpeech.Group.WAKE_UP, var8, true, 100L);
         }

         var5.wasSleeping = var6;
         if (!var0.вОбмороке() && !var6) {
            boolean var9 = var0.isInWater();
            if (!var5.wasInWater && var9 && var3 >= var5.nextWetReactTick) {
               var5.nextWetReactTick = var3 + 260L;
               AddonSpeech.speak(var0, AddonSpeech.Group.WATER_WET_CAT, (Vec3)null, true, 120L);
            }

            var5.wasInWater = var9;
            tickAntiCreeperUrgent(var0, var2, var5, var3);
            RainWaterHelper.tick(var0, var2, var3);
            PortalAndDimensionHelper.tickFast(var0, var2, var3);
         }
      }
   }

   public static void tickAntiCreeperUrgent(BoryaEntity var0, ServerLevel var1, AddonBoryaState.Data var2, long var3) {
      var2.creeperAlertUntilTick = 0L;
      HumanCombatAndCreeper.CombatPatternState var5 = COMBAT_PATTERNS.get(var0.getUUID());
      if (!ElytraFlightHelper.isFlying(var0) && !isHidingOrEnclosed(var0, var1)) {
         ServerPlayer var6 = findNearestPlayer(var1, var0, 16.0);
         List var7 = var1.getEntitiesOfClass(
            Creeper.class,
            var0.getBoundingBox().inflate(11.0, 4.0, 11.0),
            var3x -> var3x.isAlive()
               && hasUnobstructedLine(var1, var0, var3x)
               && (
                  var3x.getSwellDir() > 0
                     || var3x.isIgnited()
                     || var0.distanceToSqr(var3x) <= 36.0
                     || var6 != null && var6.distanceToSqr(var3x) <= 16.0 && var0.distanceToSqr(var3x) <= 100.0
               )
         );
         if (var7.isEmpty()) {
            if (var5 != null && var5.creeperShieldRaised) {
               var5.creeperShieldRaised = false;
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }
            }
         } else {
            Creeper var8 = (Creeper)var7.get(0);

            for (Object var10 : var7) {
               boolean var11 = isCreeperSwelling((Creeper)var10);
               boolean var12 = isCreeperSwelling(var8);
               if (var11 && !var12) {
                  var8 = (Creeper)var10;
               } else if (var11 == var12 && var0.distanceToSqr((Entity)var10) < var0.distanceToSqr(var8)) {
                  var8 = (Creeper)var10;
               }
            }

            double var16 = var0.distanceToSqr(var8);
            boolean var17 = isCreeperSwelling(var8);
            if (var17) {
               if (var16 <= 72.25) {
                  var0.eyes().вздрогнуть(var8.getEyePosition(), 24);
                  float var18 = var8.getSwelling(1.0F);
                  if (var18 >= 0.85F && var16 <= 20.25 && var0.щитМожно()) {
                     var0.getLookControl().setLookAt(var8.getX(), var8.getEyePosition().y, var8.getZ(), 60.0F, 45.0F);
                     var0.поднятьЩит();
                     COMBAT_PATTERNS.computeIfAbsent(var0.getUUID(), var0x -> new HumanCombatAndCreeper.CombatPatternState()).creeperShieldRaised = true;
                  } else {
                     if (var5 != null && var5.creeperShieldRaised) {
                        var5.creeperShieldRaised = false;
                     }

                     if (var0.щитПоднят() || var0.isUsingItem() && var0.getUseItem().is(Items.SHIELD)) {
                        var0.опуститьЩит();
                        var0.stopUsingItem();
                     }

                     fleeFromCreeperFast(var0, var1, var8, var3);
                  }
               } else if (var5 != null && var5.creeperShieldRaised) {
                  var5.creeperShieldRaised = false;
                  if (var0.щитПоднят()) {
                     var0.опуститьЩит();
                  }
               }
            } else {
               if (var5 != null && var5.creeperShieldRaised) {
                  var5.creeperShieldRaised = false;
                  if (var0.щитПоднят()) {
                     var0.опуститьЩит();
                  }
               }

               ItemStack var19 = var0.getMainHandItem();
               boolean var13 = !var19.isEmpty() && (var19.getItem() instanceof SwordItem || var19.getItem() instanceof AxeItem);
               if (var6 != null
                  && var6.distanceToSqr(var8) <= 10.25
                  && var16 <= 6.25
                  && hasUnobstructedLine(var1, var0, var8)
                  && var3 >= var2.nextAntiCreeperTick) {
                  var2.nextAntiCreeperTick = var3 + 36L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var8.getEyePosition());
                  var0.swing(InteractionHand.MAIN_HAND);
                  float var20 = var13 ? Math.min(7.0F, Math.max(3.5F, Снаряжение.урон(var19, var8))) : 2.0F;
                  var8.hurtClient(var1.damageSources().mobAttack(var0), var20);
                  var8.knockback(0.65, var0.getX() - var8.getX(), var0.getZ() - var8.getZ());
                  if (var13 && OpenSkills.открыт("fight", "размах")) {
                     var1.sendParticles(ParticleTypes.SWEEP_ATTACK, var8.getX(), var8.getY() + 0.9, var8.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                     var1.playSound((Player)null, var8.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 1.0F);
                  } else {
                     var1.sendParticles(ParticleTypes.CRIT, var8.getX(), var8.getY() + 0.9, var8.getZ(), 4, 0.25, 0.25, 0.25, 0.08);
                     var1.playSound((Player)null, var8.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.85F, 1.05F);
                  }

                  if (var13) {
                     var19.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
                  }

                  sendRetreat(var0, var1, var8, 6.8, var3);
                  if (var3 >= var2.nextCreeperStopLineTick) {
                     var2.nextCreeperStopLineTick = var3 + 160L;
                     String var15 = CREEPER_SHOVE_LINES[RNG.nextInt(CREEPER_SHOVE_LINES.length)];
                     AddonSpeech.speakExact(var0, var15, "испуг", 5, (String)null, var8.getEyePosition());
                  }
               } else if (!var13 && var16 <= 9.0 && !hasImmediateNonCreeperThreat(var1, var0, 4.8)
                  || var16 <= 5.76 && !hasImmediateNonCreeperThreat(var1, var0, 3.8)) {
                  var0.eyes().смотреть(var8.getEyePosition(), false);
                  sendRetreat(var0, var1, var8, 5.2, var3);
                  if (var3 >= var2.nextCreeperStopLineTick && !var0.неДоРазговоров() && var16 <= 12.0) {
                     var2.nextCreeperStopLineTick = var3 + 300L;
                     String var14 = CREEPER_CAUTION_LINES[RNG.nextInt(CREEPER_CAUTION_LINES.length)];
                     AddonSpeech.speakExact(var0, var14, "ворчит", 15, (String)null, var8.getEyePosition());
                  }
               }
            }
         }
      } else {
         if (var5 != null && var5.creeperShieldRaised) {
            var5.creeperShieldRaised = false;
            if (var0.щитПоднят()) {
               var0.опуститьЩит();
            }
         }
      }
   }

   public static boolean hasImmediateNonCreeperThreat(ServerLevel var0, BoryaEntity var1, double var2) {
      return !var0.getEntitiesOfClass(
            Monster.class,
            var1.getBoundingBox().inflate(var2, 2.5, var2),
            var1x -> var1x.isAlive() && !(var1x instanceof Creeper) && var1.hasLineOfSight(var1x)
         )
         .isEmpty();
   }

   public static Mob pickBetterCrowdTarget(BoryaEntity var0, Mob var1) {
      if (var0 != null && var0.level() instanceof ServerLevel var3) {
         if (var1 instanceof Creeper var4) {
            boolean var5 = isCreeperSwelling(var4);
            double var6 = var0.distanceToSqr(var4);
            if (!var5 || var6 > 17.64) {
               List var8 = var3.getEntitiesOfClass(
                  Monster.class,
                  var0.getBoundingBox().inflate(6.0, 3.0, 6.0),
                  var1x -> var1x.isAlive() && !(var1x instanceof Creeper) && var0.hasLineOfSight(var1x)
               );
               Object var9 = null;
               double var10 = Double.MAX_VALUE;

               for (Object var13 : var8) {
                  double var14 = var0.distanceToSqr((Entity)var13);
                  boolean var16 = ((Monster)var13).getTarget() == var0;
                  double var17 = var14 - (var16 ? 6.0 : 0.0);
                  if (var17 < var10) {
                     var10 = var17;
                     var9 = var13;
                  }
               }

               if (var9 != null && (var0.distanceToSqr((Entity)var9) <= 25.0 || var0.distanceToSqr((Entity)var9) < var6)) {
                  return (Mob)var9;
               }
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   public static void onBoryaLandedHit(BoryaEntity var0, LivingEntity var1, long var2) {
      if (var0 != null && var1 != null) {
         HumanCombatAndCreeper.CombatPatternState var4 = COMBAT_PATTERNS.computeIfAbsent(
            var0.getUUID(), var0x -> new HumanCombatAndCreeper.CombatPatternState()
         );
         if (!var1.getUUID().equals(var4.lastTargetId)) {
            var4.lastTargetId = var1.getUUID();
            var4.hitsOnTarget = 0;
         }

         var4.hitsOnTarget++;
         if (!(var1 instanceof Creeper) && var4.hitsOnTarget >= 2 + RNG.nextInt(2)) {
            var4.hitsOnTarget = 0;
            if (RNG.nextFloat() < 0.55F) {
               var4.microBackstepUntilTick = var2 + 10L + RNG.nextInt(5);
            }
         }
      }
   }

   public static void tickCombatPatterns(BoryaEntity var0, Mob var1, long var2) {
      if (var0 != null
         && var1 != null
         && var1.isAlive()
         && var0.level() instanceof ServerLevel var5
         && !isHidingOrEnclosed(var0, var5)
         && var0.onGround()
         && !var0.isInWater()
         && !(var1 instanceof Creeper)) {
         HumanCombatAndCreeper.CombatPatternState var6 = COMBAT_PATTERNS.computeIfAbsent(
            var0.getUUID(), var0x -> new HumanCombatAndCreeper.CombatPatternState()
         );
         if (var2 < var6.shieldBraceUntilTick) {
            if (var0.щитМожно()) {
               var0.поднятьЩит();
            }
         } else {
            if (var6.shieldBraceUntilTick > 0L && var2 >= var6.shieldBraceUntilTick) {
               var6.shieldBraceUntilTick = 0L;
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }
            }

            double var7 = var0.distanceToSqr(var1);
            List var9 = var5.getEntitiesOfClass(
               Monster.class,
               var0.getBoundingBox().inflate(3.6, 2.0, 3.6),
               var1x -> var1x.isAlive() && !(var1x instanceof Creeper) && var0.hasLineOfSight(var1x)
            );
            if (var9.size() >= 2 && var0.getHealth() < var0.getMaxHealth() * 0.7F && var0.щитМожно() && var2 >= var6.nextShieldBraceTick) {
               var6.shieldBraceUntilTick = var2 + 14L;
               var6.nextShieldBraceTick = var2 + 90L;
               var0.поднятьЩит();
            } else if (var2 >= var6.nextPatternMoveTick) {
               Vec3 var10 = var0.position();
               Vec3 var11 = var1.position();
               double var12 = var10.x - var11.x;
               double var14 = var10.z - var11.z;
               double var16 = Math.hypot(var12, var14);
               if (!(var16 < 0.05)) {
                  double var18 = var12 / var16;
                  double var20 = var14 / var16;
                  if (var2 < var6.microBackstepUntilTick && var7 < 6.25) {
                     double var27 = var18 * 0.14;
                     double var28 = var20 * 0.14;
                     if (isSafeFootStep(var5, var0, var27 * 5.0, var28 * 5.0)) {
                        Vec3 var29 = var0.getDeltaMovement();
                        var0.setDeltaMovement(var29.x * 0.5 + var27, var29.y, var29.z * 0.5 + var28);
                     }

                     var6.nextPatternMoveTick = var2 + 2L;
                  } else if (var7 >= 4.0 && var7 <= 27.0) {
                     if (var2 >= var6.nextStrafeFlipTick) {
                        var6.strafeDir = RNG.nextBoolean() ? 1 : -1;
                        var6.nextStrafeFlipTick = var2 + 32L + RNG.nextInt(24);
                     }

                     double var22 = -var20 * var6.strafeDir * 0.09;
                     double var24 = var18 * var6.strafeDir * 0.09;
                     if (isSafeFootStep(var5, var0, var22 * 8.0, var24 * 8.0)) {
                        Vec3 var26 = var0.getDeltaMovement();
                        var0.setDeltaMovement(var26.x + var22, var26.y, var26.z + var24);
                        var6.nextPatternMoveTick = var2 + 3L;
                     } else {
                        var6.strafeDir = -var6.strafeDir;
                        var6.nextPatternMoveTick = var2 + 8L;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isSafeFootStep(ServerLevel var0, BoryaEntity var1, double var2, double var4) {
      int var6 = Mth.floor(var1.getX() + var2);
      int var7 = var1.blockPosition().getY();
      int var8 = Mth.floor(var1.getZ() + var4);
      BlockPos var9 = new BlockPos(var6, var7, var8);
      if (!isPassableColumn(var0, var9)) {
         return false;
      }

      for (int var10 = 1; var10 <= 2; var10++) {
         BlockPos var11 = var9.below(var10);
         BlockState var12 = var0.getBlockState(var11);
         if (!var12.getFluidState().isEmpty()) {
            return false;
         }

         if (!var12.getCollisionShape(var0, var11).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static void tickForFriendTier4(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, AddonBoryaState.Data var3, long var4, double var6) {
      if (!isHidingOrEnclosed(var0, var1) && var6 <= 144.0 && var2.getHealth() <= var2.getMaxHealth() * 0.4F && var4 >= var3.nextBerserkTick) {
         List var8 = var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(8.0, 4.0, 8.0), var1x -> var1x.isAlive() && var0.hasLineOfSight(var1x));
         if (!var8.isEmpty()) {
            var3.nextBerserkTick = var4 + 800L;
            var0.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0, false, true));
            Object var9 = null;
            double var10 = Double.MAX_VALUE;

            for (Object var13 : var8) {
               if (var13 instanceof Mob) {
                  ((Mob)var13).setTarget(var0);
               }

               double var14 = var0.distanceToSqr((Entity)var13);
               if (!(var13 instanceof Creeper) && var14 <= 6.25) {
                  ((Monster)var13)
                     .knockback(0.45, var0.getX() - ((Monster)var13).getX(), var0.getZ() - ((Monster)var13).getZ());
               }

               if (!(var13 instanceof Creeper var16 && isCreeperSwelling(var16)) && var14 < var10) {
                  var10 = var14;
                  var9 = var13;
               }
            }

            if (var9 != null) {
               var0.setTarget((LivingEntity)var9);
               var0.sendTo(((Monster)var9).blockPosition());
            }

            var0.eyes().лицоРеплики(11, 4.0F);
            var1.playSound((Player)null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 0.85F, 0.9F);
            Monster var21 = (Monster)(var9 != null ? var9 : (Monster)var8.get(0));
            AddonSpeech.speakExact(var0, "держись, я прикрою!", "злой", 11, (String)null, var21.getEyePosition());
         }
      }

      if (var6 <= 256.0 && var4 >= var3.nextAmbushWarnTick && !DragonFightHelper.isDragonAlive(var1)) {
         Vec3 var17 = var2.getLookAngle();
         Vec3 var18 = new Vec3(var17.x, 0.0, var17.z);
         if (var18.lengthSqr() > 1.0E-4) {
            var18 = var18.normalize();

            for (Object var11 : var1.getEntitiesOfClass(
               Monster.class,
               var2.getBoundingBox().inflate(13.0, 4.0, 13.0),
               var4x -> var4x.isAlive() && var4 >= var3.warnedAmbushMobs.getOrDefault(var4x.getUUID(), 0L) && var0.hasLineOfSight(var4x)
            )) {
               Vec3 var22 = ((Monster)var11).position().subtract(var2.position());
               Vec3 var23 = new Vec3(var22.x, 0.0, var22.z);
               if (!(var23.lengthSqr() < 1.0) && var23.normalize().dot(var18) < 0.15) {
                  var3.warnedAmbushMobs.put(((Monster)var11).getUUID(), var4 + 240L);
                  var3.nextAmbushWarnTick = var4 + 100L;
                  if (var3.warnedAmbushMobs.size() > 48) {
                     var3.warnedAmbushMobs.clear();
                  }

                  ((Monster)var11).addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                  var0.eyes().вздрогнуть(((Monster)var11).getEyePosition(), 45);
                  if (var0.getTarget() == null && !(var11 instanceof Creeper var24 && isCreeperSwelling(var24))) {
                     var0.setTarget((LivingEntity)var11);
                  }

                  var1.playSound((Player)null, var0.blockPosition(), SoundEvents.CAT_HISS, SoundSource.NEUTRAL, 0.75F, 1.1F);
                  String var25 = var11 instanceof Creeper ? "СЗАДИ КРИПЕР!! осторожнее!" : "осторожно, со спины моб подкрался!";
                  AddonSpeech.speakExact(var0, var25, "испуг", 11, (String)null, ((Monster)var11).getEyePosition());
                  break;
               }
            }
         }
      }
   }

   public static void onAfterMobDamage(LivingEntity var0, DamageSource var1, float var2, float var3, boolean var4) {
      if (!var4 && var0 instanceof Monster var5 && var0.level() instanceof ServerLevel var7) {
         long var8 = var7.getGameTime();
         Entity var10 = var1.getEntity();
         if (var10 instanceof BoryaEntity var11) {
            onBoryaLandedHit(var11, var5, var8);
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_LUCK)) {
            if (var10 instanceof ServerPlayer var15) {
               BoryaEntity var12 = findNearBorya(var7, var15, 16.0);
               if (var12 != null && !var12.isSleeping() && !var12.вОбмороке()) {
                  if (canBoryaSafelyTarget(var12, var5)) {
                     var12.setTarget(var5);
                  }

                  AddonBoryaState.Data var13 = AddonBoryaState.of(var12);
                  var13.lastPlayerHitMobId = var5.getUUID();
                  var13.lastPlayerHitTick = var8;
                  if (var5.getUUID().equals(var13.lastBoryaHitMobId) && var8 - var13.lastBoryaHitTick <= 50L && var8 >= var13.nextComboTick) {
                     triggerComboCrit(var7, var5, var15.position(), var3, var13, var8, var15);
                  }
               }
            } else if (var10 instanceof BoryaEntity var16) {
               AddonBoryaState.Data var19 = AddonBoryaState.of(var16);
               var19.lastBoryaHitMobId = var5.getUUID();
               var19.lastBoryaHitTick = var8;
               if (var5.getUUID().equals(var19.lastPlayerHitMobId) && var8 - var19.lastPlayerHitTick <= 50L && var8 >= var19.nextComboTick) {
                  triggerComboCrit(var7, var5, var16.position(), var3, var19, var8, var16);
               }
            }
         }

         if (var10 instanceof BoryaEntity var17) {
            float var20 = PortalAndDimensionHelper.bonusDamageForDimensionSkills(var17, var5, var3);
            if (var20 > 0.2F && var0.isAlive()) {
               float var22 = Math.max(0.5F, var0.getHealth() - var20);
               if (var22 < var0.getHealth()) {
                  var0.setHealth(var22);
               }
            }
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_TEAMWORK)) {
            if (var10 instanceof ServerPlayer var18) {
               if (findNearBorya(var7, var18, 14.0) != null) {
                  float var23 = var3 * 0.15F;
                  if (var23 > 0.25F && var0.isAlive()) {
                     float var14 = Math.max(0.5F, var0.getHealth() - var23);
                     if (var14 < var0.getHealth()) {
                        var0.setHealth(var14);
                     }
                  }
               }
            } else if (var10 instanceof BoryaEntity var21 && !var7.getEntitiesOfClass(ServerPlayer.class, var21.getBoundingBox().inflate(14.0)).isEmpty()) {
               float var24 = var3 * 0.15F;
               if (var24 > 0.25F && var0.isAlive()) {
                  float var25 = Math.max(0.5F, var0.getHealth() - var24);
                  if (var25 < var0.getHealth()) {
                     var0.setHealth(var25);
                  }
               }
            }
         }
      }
   }

   public static void triggerComboCrit(ServerLevel var0, Monster var1, Vec3 var2, float var3, AddonBoryaState.Data var4, long var5, Entity var7) {
      var4.nextComboTick = var5 + 60L;
      float var8 = Math.max(1.5F, var3 * 0.25F);
      if (var1.isAlive()) {
         float var9 = Math.max(0.5F, var1.getHealth() - var8);
         if (var9 < var1.getHealth()) {
            var1.setHealth(var9);
         }
      }

      var1.knockback(0.4, var2.x - var1.getX(), var2.z - var1.getZ());
      boolean var11;
      if (var7 instanceof LivingEntity var10 && !var10.getMainHandItem().isEmpty() && var10.getMainHandItem().getItem() instanceof SwordItem) {
         var11 = true;
      } else {
         var11 = false;
      }

      boolean var12 = var11;
      if (var12) {
         var0.sendParticles(ParticleTypes.SWEEP_ATTACK, var1.getX(), var1.getY() + 0.9, var1.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      }

      var0.sendParticles(ParticleTypes.CRIT, var1.getX(), var1.getY() + 0.9, var1.getZ(), 6, 0.3, 0.3, 0.3, 0.12);
      var0.playSound((Player)null, var1.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.85F, 1.1F);
   }

   public static boolean isCreeperSwelling(Creeper var0) {
      return var0.isAlive() && (var0.getSwellDir() > 0 || var0.isIgnited());
   }

   private static boolean canBoryaSafelyTarget(BoryaEntity var0, Monster var1) {
      if (var1 instanceof Creeper var2) {
         if (isCreeperSwelling(var2)) {
            return false;
         }

         ItemStack var3 = var0.getMainHandItem();
         return !var3.isEmpty() && (var3.getItem() instanceof SwordItem || var3.getItem() instanceof AxeItem) && var0.hasLineOfSight(var2);
      } else {
         return true;
      }
   }

   private static boolean isHidingOrEnclosed(BoryaEntity var0, ServerLevel var1) {
      if (Foe.вНоре(var0)) {
         return true;
      } else {
         return var0.tasks() != null && var0.tasks().current() instanceof Foe ? true : isEnclosedInShelter(var1, var0.blockPosition());
      }
   }

   private static boolean isEnclosedInShelter(ServerLevel var0, BlockPos var1) {
      int[][] var2 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

      for (int[] var6 : var2) {
         BlockPos var7 = var1.offset(var6[0], 0, var6[1]);
         if (isPassableColumn(var0, var7) || isPassableColumn(var0, var7.above())) {
            return false;
         }
      }

      return true;
   }

   private static boolean isPassableColumn(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1);
      BlockState var3 = var0.getBlockState(var1.above());
      return var2.getCollisionShape(var0, var1).isEmpty()
         && var2.getFluidState().isEmpty()
         && var3.getCollisionShape(var0, var1.above()).isEmpty()
         && var3.getFluidState().isEmpty();
   }

   private static boolean hasUnobstructedLine(ServerLevel var0, BoryaEntity var1, Entity var2) {
      if (!var1.hasLineOfSight(var2)) {
         return false;
      }

      Vec3 var3 = var1.getEyePosition();
      Vec3 var4 = var2.getEyePosition();
      BlockHitResult var5 = var0.clip(new ClipContext(var3, var4, Block.COLLIDER, Fluid.NONE, var1));
      return var5.getType() == Type.MISS;
   }

   public static void fleeFromCreeperFast(BoryaEntity var0, ServerLevel var1, Creeper var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive()) {
         if (var0.щитПоднят() || var0.isUsingItem() && var0.getUseItem().is(Items.SHIELD)) {
            var0.опуститьЩит();
            var0.stopUsingItem();
         }

         double var5 = var0.distanceToSqr(var2);
         float var7 = var2.getSwelling(1.0F);
         AddonBoryaState.Data var8 = AddonBoryaState.of(var0);
         if (var5 <= 10.89 && var7 < 0.45F && var3 >= var8.nextAntiCreeperTick && hasUnobstructedLine(var1, var0, var2)) {
            var8.nextAntiCreeperTick = var3 + 26L;
            var0.swing(InteractionHand.MAIN_HAND);
            var2.knockback(0.95, var0.getX() - var2.getX(), var0.getZ() - var2.getZ());
            var1.playSound((Player)null, var2.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.85F, 1.05F);
         }

         BlockPos var9 = findSafeRetreatPos(var0, var1, var2, 9.5);
         Long var10 = LAST_RETREAT_TICK.get(var0.getUUID());
         if (var9 != null && (var10 == null || var3 - var10 >= 5L)) {
            LAST_RETREAT_TICK.put(var0.getUUID(), var3);
            var0.setSprinting(true);
            var0.sendTo(var9);
            var0.getNavigation().moveTo(var9.getX() + 0.5, var9.getY(), var9.getZ() + 0.5, 1.38);
         }

         double var11 = var9 != null ? var9.getX() + 0.5 - var0.getX() : var0.getX() - var2.getX();
         double var13 = var9 != null ? var9.getZ() + 0.5 - var0.getZ() : var0.getZ() - var2.getZ();
         double var15 = Math.hypot(var11, var13);
         if (var15 > 0.05 && var0.onGround()) {
            double var17 = var11 / var15;
            double var19 = var13 / var15;
            BlockPos var21 = BlockPos.containing(var0.getX() + var17 * 0.9, var0.getY(), var0.getZ() + var19 * 0.9);
            boolean var22 = var1.getFluidState(var21).isEmpty()
               && var1.getFluidState(var21.below()).isEmpty()
               && !CoreBugFixHooks.isOverEndVoid(var1, var21);
            if (var22) {
               double var23 = var0.horizontalCollision ? 0.42 : var0.getDeltaMovement().y;
               var0.setDeltaMovement(var17 * 0.34, var23, var19 * 0.34);
               var0.hurtMarked = true;
            }
         }
      }
   }

   private static void sendRetreat(BoryaEntity var0, ServerLevel var1, Entity var2, double var3, long var5) {
      Long var7 = LAST_RETREAT_TICK.get(var0.getUUID());
      if (var7 == null || var5 - var7 >= 6L) {
         BlockPos var8 = findSafeRetreatPos(var0, var1, var2, var3);
         if (var8 != null) {
            LAST_RETREAT_TICK.put(var0.getUUID(), var5);
            var0.sendTo(var8);
            var0.getNavigation().moveTo(var8.getX() + 0.5, var8.getY(), var8.getZ() + 0.5, 1.32);
         }
      }
   }

   private static BlockPos findSafeRetreatPos(BoryaEntity var0, ServerLevel var1, Entity var2, double var3) {
      Vec3 var5 = var0.position();
      Vec3 var6 = var2.position();
      double var7 = var5.x - var6.x;
      double var9 = var5.z - var6.z;
      double var11 = Math.hypot(var7, var9);
      double var13 = var11 > 0.05 ? Math.atan2(var9, var7) : var0.getYHeadRot() * Math.PI / 180.0;
      int[] var15 = new int[]{0, 28, -28, 56, -56, 85, -85};
      BlockPos var16 = null;
      double var17 = -1.0;
      BlockPos var19 = var0.blockPosition();
      int var20 = var19.getY();

      for (int var24 : var15) {
         double var25 = var13 + Math.toRadians(var24);
         double var27 = Math.cos(var25);
         double var29 = Math.sin(var25);
         int var31 = (int)Math.round(var27);
         int var32 = (int)Math.round(var29);
         if (var31 != 0 || var32 != 0) {
            BlockPos var33 = var19.offset(var31, 0, var32);
            if (!isPassableColumn(var1, var33) && !isPassableColumn(var1, var33.above()) && !isPassableColumn(var1, var33.below())) {
               continue;
            }
         }

         int var44 = Mth.floor(var6.x + var27 * var3);
         int var34 = Mth.floor(var6.z + var29 * var3);

         for (int var38 : new int[]{0, 1, -1, 2, -2}) {
            BlockPos var39 = new BlockPos(var44, var20 + var38, var34);
            if (isStandable(var1, var39)) {
               double var40 = var39.distSqr(var2.blockPosition());
               double var42 = var40 - Math.abs(var24) * 0.15;
               if (var42 > var17) {
                  var17 = var42;
                  var16 = var39;
               }
               break;
            }
         }
      }

      return var16;
   }

   public static boolean hasMeleeWeaponInHandOrBag(BoryaEntity var0) {
      return var0 == null
         ? false
         : ToolCheckHelper.hasWorkingItem(
            var0, var0x -> !var0x.isEmpty() && (var0x.getItem() instanceof SwordItem || var0x.getItem() instanceof AxeItem)
         );
   }

   public static boolean hasHostileNear(ServerLevel var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         List var4 = var0.getEntitiesOfClass(Monster.class, var1.getBoundingBox().inflate(var2, 3.5, var2), var0x -> {
            if (var0x.isAlive()) {
               if (!(var0x instanceof NeutralMob var1x)) {
                  return true;
               }

               if (var1x.isAngry()) {
                  return true;
               }
            }

            return false;
         });
         return !var4.isEmpty();
      } else {
         return false;
      }
   }

   public static void equipBestWeaponForDefense(BoryaEntity var0) {
      if (var0 != null) {
         ItemStack var1 = var0.getMainHandItem();
         if (var1.isEmpty() || !(var1.getItem() instanceof SwordItem) && !(var1.getItem() instanceof AxeItem)) {
            Container var2 = var0.bag();
            if (var2 != null) {
               int var3 = -1;
               float var4 = -1.0F;
               int var5 = var2.getContainerSize();

               for (int var6 = 0; var6 < var5; var6++) {
                  ItemStack var7 = var2.getItem(var6);
                  if (!var7.isEmpty() && (var7.getItem() instanceof SwordItem || var7.getItem() instanceof AxeItem)) {
                     float var8 = var7.getItem() instanceof SwordItem ? Снаряжение.силаМеча(var7) + 2.0F : 4.0F;
                     if (var8 > var4) {
                        var4 = var8;
                        var3 = var6;
                     }
                  }
               }

               if (var3 >= 0) {
                  ItemStack var9 = var2.getItem(var3);
                  var2.setItem(var3, var1.isEmpty() ? ItemStack.EMPTY : var1.copy());
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var9.copy());
               }
            }
         }
      }
   }

   public static void tickFightingRetreat(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.вОбмороке() && !isEnclosedInShelter(var1, var0.blockPosition())) {
         List var2 = var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(6.0, 2.5, 6.0), var2x -> {
            if (var2x.isAlive()) {
               if (var2x instanceof Creeper var3x && isCreeperSwelling(var3x)) {
                  return false;
               }

               if (hasUnobstructedLine(var1, var0, var2x)) {
                  return true;
               }
            }

            return false;
         });
         if (!var2.isEmpty()) {
            equipBestWeaponForDefense(var0);
            long var3 = var1.getGameTime();
            Long var5 = LAST_RETREAT_STRIKE_TICK.get(var0.getUUID());
            if (var5 == null || var3 - var5 >= 18L) {
               Object var6 = null;
               double var7 = 10.89;

               for (Object var10 : var2) {
                  double var11 = var0.distanceToSqr((Entity)var10);
                  if (var11 < var7) {
                     var7 = var11;
                     var6 = var10;
                  }
               }

               if (var6 != null) {
                  LAST_RETREAT_STRIKE_TICK.put(var0.getUUID(), var3);
                  ItemStack var13 = var0.getMainHandItem();
                  boolean var14 = !var13.isEmpty() && var13.getItem() instanceof SwordItem;
                  boolean var15 = !var13.isEmpty() && var13.getItem() instanceof AxeItem;
                  float var12 = var14 ? Math.max(4.0F, Снаряжение.урон(var13, (Entity)var6)) : (var15 ? 5.5F : 2.0F);
                  PortalAndDimensionHelper.facePointSmoothly(var0, ((Monster)var6).getEyePosition());
                  var0.swing(InteractionHand.MAIN_HAND);
                  ((Monster)var6).hurtClient(var1.damageSources().mobAttack(var0), var12);
                  ((Monster)var6)
                     .knockback(0.48, var0.getX() - ((Monster)var6).getX(), var0.getZ() - ((Monster)var6).getZ());
                  if (var14 || var15) {
                     var13.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
                  }

                  var1.sendParticles(
                     ParticleTypes.CRIT,
                     ((Monster)var6).getX(),
                     ((Monster)var6).getY() + 0.9,
                     ((Monster)var6).getZ(),
                     4,
                     0.25,
                     0.25,
                     0.25,
                     0.08
                  );
                  var1.playSound(
                     (Player)null,
                     ((Monster)var6).blockPosition(),
                     var14 ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                     SoundSource.PLAYERS,
                     0.8F,
                     1.05F
                  );
               }
            }
         }
      }
   }

   private static boolean isStandable(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1.below());
      if (var2.isAir() || !var2.getFluidState().isEmpty()) {
         return false;
      }

      if (var2.getCollisionShape(var0, var1.below()).isEmpty()) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1);
      BlockState var4 = var0.getBlockState(var1.above());
      return var3.getCollisionShape(var0, var1).isEmpty()
         && var3.getFluidState().isEmpty()
         && var4.getCollisionShape(var0, var1.above()).isEmpty()
         && var4.getFluidState().isEmpty();
   }

   private static BoryaEntity findNearBorya(ServerLevel var0, Entity var1, double var2) {
      List var4 = var0.getEntitiesOfClass(BoryaEntity.class, var1.getBoundingBox().inflate(var2), var0x -> var0x.isAlive() && !var0x.вОбмороке());
      return var4.isEmpty() ? null : (BoryaEntity)var4.get(0);
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      Object var4 = null;
      double var5 = var2 * var2;

      for (Object var8 : var0.players()) {
         if (!((ServerPlayer)var8).isSpectator()) {
            double var9 = var1.distanceToSqr((Entity)var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return (ServerPlayer)var4;
   }

   private static final class CombatPatternState {
      int hitsOnTarget;
      UUID lastTargetId;
      int strafeDir = 1;
      long nextStrafeFlipTick;
      long microBackstepUntilTick;
      long shieldBraceUntilTick;
      long nextShieldBraceTick;
      long nextPatternMoveTick;
      boolean creeperShieldRaised;
   }
}
