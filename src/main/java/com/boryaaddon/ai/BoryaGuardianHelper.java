package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.core.component.DataComponents;

public final class BoryaGuardianHelper {
   private static final Random RNG = new Random();
   private static final long RESCUE_COOLDOWN_TICKS = 300L;
   private static final long GUARD_SPEAK_COOLDOWN_TICKS = 1800L;
   private static final Map<UUID, Long> NEXT_RESCUE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_GUARD_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> GUARDING_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_DEFENSE_SWING_TICK = new ConcurrentHashMap<>();
   private static final String[] GUARD_BACK_LINES = new String[]{
      "Смотри сундук спокойно, я прикрою спину!", "Разбирай вещи, я на стреме сзади!", "Я присматриваю за твоей спиной, копайся смело!"
   };
   private static final String[] RESCUE_POTION_LINES = new String[]{
      "Держись! Кидаю лечебное зелье и отвлекаю монстра!", "Мало здоровья! Лови лечение, я прикрою!"
   };
   private static final String[] RESCUE_FOOD_LINES = new String[]{
      "Держись! Кидаю еду подлечиться, монстра беру на себя!", "Опасно! Лови перекус для регенерации, я задержу их!"
   };
   private static final String[] RESCUE_TAUNT_LINES = new String[]{
      "Отойди! Мало ХП, я отвлекаю монстра на себя!", "Прячься и хилься, я принимаю удар на себя!"
   };

   private BoryaGuardianHelper() {
   }

   public static void clearAll() {
      CombatArbiter.clear();
      NEXT_RESCUE_TICK.clear();
      NEXT_GUARD_SPEAK_TICK.clear();
      GUARDING_STATE.clear();
      NEXT_DEFENSE_SWING_TICK.clear();
   }

   private static boolean isRetreatingOrInBunker(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return !var0.нораСтоя() && !Foe.вНоре(var0) ? var0.tasks() != null && var0.tasks().current() instanceof Foe : true;
      } catch (Throwable var2) {
         return false;
      }
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         GUARDING_STATE.remove(var0.getUUID());
         NEXT_DEFENSE_SWING_TICK.remove(var0.getUUID());
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      try {
         if (var0 == null || var1 == null || CombatArbiter.beforeGuardian(var0) || var0.isPassenger() || var0.isSleeping()) {
            return;
         }

         if (var0.tickCount % 8 == 0
            && CoreBugFixHooks.canBoryaFight()
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaFollowHelper.isStayMode(var0)
            && !ElytraFlightHelper.isFlying(var0)) {
            try {
               ServerPlayer var2 = findNearestGuardablePlayer(var1, var0, 18.0);
               if (var2 != null && tickActivePlayerDefense(var0, var1, var2, var1.getGameTime())) {
               }
            } catch (Throwable var13) {
            }
         }

         if (var0.tickCount % 20 != 18 && !GUARDING_STATE.containsKey(var0.getUUID())) {
            return;
         }

         if (var0.tickCount % 10 != 0 && GUARDING_STATE.containsKey(var0.getUUID())) {
            return;
         }

         UUID var15 = var0.getUUID();
         long var3 = var1.getGameTime();
         ServerPlayer var5 = findNearestGuardablePlayer(var1, var0, 22.0);
         if (var5 == null) {
            GUARDING_STATE.remove(var15);
            return;
         }

         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         if (!var5.isCreative() && !var5.isSpectator() && var5.getHealth() > 0.0F && var5.getHealth() <= 6.0F) {
            List var7 = var1.getEntitiesOfClass(Monster.class, var5.getBoundingBox().inflate(16.0), var2x -> isHostileThreat(var5, var0, var2x));
            boolean var8 = var5.hurtTime > 0
               || var5.getLastHurtByMob() != null && var5.tickCount - var5.getLastHurtByMobTimestamp() >= 0 && var5.tickCount - var5.getLastHurtByMobTimestamp() <= 100;
            if ((!var7.isEmpty() || var8) && var3 >= NEXT_RESCUE_TICK.getOrDefault(var15, 0L)) {
               NEXT_RESCUE_TICK.put(var15, var3 + 300L);
               executeEmergencyRescue(var0, var1, var5, var7, var6, var3);
               return;
            }
         }

         double var16 = var0.distanceToSqr(var5);
         if (var16 > 196.0) {
            GUARDING_STATE.remove(var15);
            return;
         }

         if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0) && tickBehindPlayerAmbush(var0, var1, var5, var6, var3)) {
            return;
         }

         boolean var9 = !CoreBugFixHooks.canBoryaFight()
            || CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            || BoryaSocialPlayHelper.isActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaFollowHelper.isStayMode(var0)
            || AddonBoryaState.hasAnyOrder(var0)
            || BoryaOrderController.hasActivePlayerOrder(var0)
            || var0.getTarget() != null
            || var0.tasks() != null && var0.tasks().current() != null;
         if (var9 || var16 > 100.0 || Math.abs(var0.getY() - var5.getY()) > 3.0 || isBoryaStrandedOverLava(var1, var0)) {
            GUARDING_STATE.remove(var15);
            return;
         }

         String var10 = var5.containerMenu != null ? var5.containerMenu.getClass().getName() : "";
         boolean var11 = var5.containerMenu != null
            && var5.containerMenu != var5.inventoryMenu
            && !var10.contains("BoryaBag")
            && !var10.contains("BagMenu")
            && !var10.startsWith("net.donila.friend.");
         if (!var11) {
            GUARDING_STATE.remove(var15);
            return;
         }

         boolean var12 = isRiskyAreaForPlayer(var1, var5, var0);
         if (!var12) {
            GUARDING_STATE.remove(var15);
            return;
         }

         performContainerGuardBack(var0, var1, var5, var3);
      } catch (Throwable var14) {
      }
   }

   private static ServerPlayer findNearestGuardablePlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, var2);
      if (var4 != null && var4.isAlive() && !var4.isSpectator()) {
         return var4;
      }

      double var5 = var2 * var2;
      ServerPlayer var7 = null;

      for (ServerPlayer var9 : var0.players()) {
         if (var9 != null && var9.isAlive() && !var9.isSpectator() && !BoryaMultiplayerHelper.isOwnedByOther(var1, var9)) {
            double var10 = var9.distanceToSqr(var1);
            if (var10 < var5) {
               var5 = var10;
               var7 = var9;
            }
         }
      }

      return var7;
   }

   private static void executeEmergencyRescue(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, List<Monster> var3, AddonBoryaState.Data var4, long var5) {
      if (!isRetreatingOrInBunker(var0)) {
         BoryaSocialPlayHelper.cancel(var0);
         BoryaCampHelper.cancel(var0);
         BoryaAfkAnimHelper.cancel(var0);
         BoryaFriendAnimHelper.cancel(var0);
         Monster var7 = null;
         double var8 = Double.MAX_VALUE;

         for (Monster var11 : var3) {
            double var12 = var11.distanceToSqr(var2);
            if (var12 < var8) {
               var8 = var12;
               var7 = var11;
            }
         }

         boolean var18 = CombatArbiter.canShieldCharge(var0);
         if (var7 != null && var18) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            CombatArbiter.accept(var0, var7);
            if (var7.getTarget() == null || var7.getTarget() == var2) {
               var7.setTarget(var0);
            }

            var0.getNavigation().moveTo(var7, 1.32);
         }

         boolean var19 = false;
         Container var20 = var0.bag();
         if (var20 != null) {
            if (var5 >= var4.nextMedicPotionTick) {
               ItemStack var13 = takeHealingSplashFromBag(var20);
               if (!var13.isEmpty()) {
                  var4.nextMedicPotionTick = var5 + 260L;
                  AbstractThrownPotion var14 = new AbstractThrownPotion(var1, var0);
                  var14.setItem(var13);
                  Vec3 var15 = var2.getEyePosition().subtract(var0.getEyePosition());
                  double var16 = Math.hypot(var15.x, var15.z);
                  var14.shoot(var15.x, var15.y + var16 * 0.22, var15.z, 0.78F, 3.5F);
                  var1.addFreshEntity(var14);
                  var0.swing(InteractionHand.MAIN_HAND);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.NEUTRAL, 0.8F, 1.0F);
                  AddonSpeech.speakExact(var0, RESCUE_POTION_LINES[RNG.nextInt(RESCUE_POTION_LINES.length)], "радость", 10, null, var2.getEyePosition());
                  var19 = true;
               }
            }

            if (!var19 && var5 >= var4.nextFoodShareTick) {
               ItemStack var21 = takeBestEmergencyFoodFromBag(var20);
               if (!var21.isEmpty()) {
                  var4.nextFoodShareTick = var5 + 260L;
                  tossItemTowardPlayer(var1, var0, var2, var21);
                  var0.swing(InteractionHand.MAIN_HAND);
                  AddonSpeech.speakExact(var0, RESCUE_FOOD_LINES[RNG.nextInt(RESCUE_FOOD_LINES.length)], "радость", 10, null, var2.getEyePosition());
                  var19 = true;
               }
            }
         }

         if (!var19 && var7 != null && var18) {
            AddonSpeech.speakExact(var0, RESCUE_TAUNT_LINES[RNG.nextInt(RESCUE_TAUNT_LINES.length)], "злость", 10, null, var7.getEyePosition());
         }

         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 10, 2.5F);
      }
   }

   private static boolean tickBehindPlayerAmbush(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, AddonBoryaState.Data var3, long var4) {
      if (var3 != null && var4 >= var3.nextAmbushWarnTick && !isRetreatingOrInBunker(var0)) {
         if (var3.warnedAmbushMobs.size() > 64) {
            var3.warnedAmbushMobs.entrySet().removeIf(var2x -> var2x.getValue() == null || var4 - var2x.getValue() > 400L);
         }

         Vec3 var6 = var2.getLookAngle();
         double var7 = Math.hypot(var6.x, var6.z);
         if (var7 < 0.05) {
            return false;
         }

         double var9 = var6.x / var7;
         double var11 = var6.z / var7;
         double var13 = var2.getX();
         double var15 = var2.getY();
         double var17 = var2.getZ();
         List var19 = var1.getEntitiesOfClass(
            Monster.class,
            var2.getBoundingBox().inflate(14.0, 4.5, 14.0),
            var8 -> isHostileThreat(var2, var0, var8)
               && Math.abs(var8.getY() - var15) <= 4.0
               && (var8.getTarget() == var2 || var8.distanceToSqr(var13, var15, var17) <= 81.0)
         );
         Monster var20 = null;
         double var21 = Double.MAX_VALUE;

         for (Monster var24 : var19) {
            double var25 = var24.getX() - var13;
            double var27 = var24.getZ() - var17;
            double var29 = Math.hypot(var25, var27);
            if (!(var29 < 0.5) && !(var29 > 14.0)) {
               double var31 = (var9 * var25 + var11 * var27) / var29;
               if (var31 < 0.25) {
                  double var33 = var24.distanceToSqr(var13, var15, var17);
                  if (var33 < var21) {
                     Long var35 = var3.warnedAmbushMobs.get(var24.getUUID());
                     if ((var35 == null || var4 - var35 >= 400L) && (var0.hasLineOfSight(var24) || var2.hasLineOfSight(var24))) {
                        var21 = var33;
                        var20 = var24;
                     }
                  }
               }
            }
         }

         if (var20 == null) {
            return false;
         }

         Long var36 = var3.warnedAmbushMobs.get(var20.getUUID());
         if (var36 != null && var4 - var36 < 400L) {
            return false;
         }

         if (var4 < var3.nextAmbushWarnTick) {
            return false;
         }

         var3.warnedAmbushMobs.put(var20.getUUID(), var4);
         var3.nextAmbushWarnTick = var4 + 500L;
         String var37 = nameMobRu(var20);
         boolean var38 = CoreBugFixHooks.canBoryaFight();
         String var26 = var38 ? "Осторожно, сзади " + var37 + "! Прикрываю, разворачивайся!" : "Осторожно, сзади " + var37 + "! Разворачивайся!";
         AddonSpeech.speakExact(var0, var26, "страх", 11, null, var20.getEyePosition());
         BoryaReactionAnimHelper.playEmote(var0, var1, 8, 40);
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 11, 2.5F);
         if (var38 && var0.getTarget() == null) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            CombatArbiter.accept(var0, var20);
            if (var20.distanceToSqr(var0) <= 100.0 && (var20.getTarget() == null || var20.getTarget() == var2)) {
               var20.setTarget(var0);
            }

            var0.getNavigation().moveTo(var20, 1.25);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void performContainerGuardBack(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      UUID var5 = var0.getUUID();
      Vec3 var6 = var2.getLookAngle();
      Vec3 var7 = new Vec3(var6.x, 0.0, var6.z);
      double var8 = var7.length();
      if (var8 < 0.05) {
         var7 = new Vec3(0.0, 0.0, 1.0);
      } else {
         var7 = var7.scale(1.0 / var8);
      }

      Vec3 var10 = var2.position().subtract(var7.scale(1.9));
      BlockPos var11 = BlockPos.containing(var10.x, var2.getY(), var10.z);
      Vec3 var12 = CoreBugFixHooks.findAdjacentStandablePos(var0, var11);
      if (var12 == null) {
         var12 = var10;
      }

      BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
      equipShieldOffhandIfEmpty(var0);
      double var13 = var0.distanceToSqr(var12);
      if (var13 > 2.25) {
         var0.getNavigation().moveTo(var12.x, var12.y, var12.z, 1.15);
      } else {
         var0.getNavigation().stop();
         Vec3 var15 = var2.getEyePosition().subtract(var7.scale(7.0));
         BoryaCombatHelper.turnSmoothlyToward(var0, var15, 22.0F);
      }

      BoryaReactionAnimHelper.playEyeTrickSilent(var0, 15, 1.6F);
      boolean var18 = Boolean.TRUE.equals(GUARDING_STATE.put(var5, Boolean.TRUE));
      if (!var18 && var3 >= NEXT_GUARD_SPEAK_TICK.getOrDefault(var5, 0L) && !var0.неДоРазговоров()) {
         NEXT_GUARD_SPEAK_TICK.put(var5, var3 + 1800L);
         String var16 = GUARD_BACK_LINES[RNG.nextInt(GUARD_BACK_LINES.length)];
         AddonSpeech.speakExact(var0, var16, "спокойно", 15, null, var2.getEyePosition());
      }
   }

   private static boolean tickActivePlayerDefense(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      if (CoreBugFixHooks.canBoryaFight() && !isRetreatingOrInBunker(var0)) {
         if (var0.getHealth() < var0.getMaxHealth() * 0.25F) {
            return false;
         }

         if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
            return false;
         }

         List var5 = var1.getEntitiesOfClass(
            Monster.class,
            var2.getBoundingBox().inflate(14.0, 6.0, 14.0),
            var2x -> isHostileThreat(var2, var0, var2x)
               && !(var2x instanceof Creeper)
               && Math.abs(var2x.getY() - var0.getY()) <= 4.5
               && (
                  var2x.getTarget() == var2
                     || var2x.getTarget() == var0
                     || var2x instanceof ZombifiedPiglin var4 && var4.isAngry()
                     || var2x instanceof EnderMan var3x && var3x.isCreepy()
               )
         );
         if (var5.isEmpty()) {
            return false;
         }

         Monster var6 = null;
         double var7 = Double.MAX_VALUE;

         for (Monster var10 : var5) {
            if (!var10.isInLava() && !var1.getFluidState(var10.blockPosition()).is(FluidTags.LAVA)) {
               double var11 = var0.distanceToSqr(var10);
               double var13 = var2.distanceToSqr(var10);
               double var15 = var11 * 0.65 + var13 * 0.35;
               if (var15 < var7 && var11 <= 225.0) {
                  var7 = var15;
                  var6 = var10;
               }
            }
         }

         if (var6 == null) {
            return false;
         }

         BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
         CombatArbiter.accept(var0, var6);
         BoryaCombatHelper.turnSmoothlyToward(var0, var6.getEyePosition(), 28.0F);
         double var17 = var0.distanceToSqr(var6);
         if (var17 > 7.29 && !CombatArbiter.chase(var0, var6.blockPosition())) {
            var0.getNavigation().moveTo(var6, 1.28);
         }

         if (var17 <= 10.5 && var0.hasLineOfSight(var6)) {
            long var18 = NEXT_DEFENSE_SWING_TICK.getOrDefault(var0.getUUID(), 0L);
            if (var3 >= var18) {
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }

               if (BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var6, 38.0F)) {
                  NEXT_DEFENSE_SWING_TICK.put(var0.getUUID(), var3 + Math.max(10L, BoryaCombatHelper.getMeleeCooldownTicks(var0)));
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isHostileThreat(ServerPlayer var0, BoryaEntity var1, Monster var2) {
      return var2 == null || !var2.isAlive() || var2.isRemoved() || var2.isInvulnerable() || var2 instanceof Warden
         ? false
         : !CoreBugFixHooks.isProtectedNonHostileMob(var1, var2) && !CoreBugFixHooks.isUnsafeDimensionCombatTarget(var1, var2);
   }

   private static boolean isRiskyAreaForPlayer(ServerLevel var0, ServerPlayer var1, BoryaEntity var2) {
      if (!var0.dimension().equals(Level.NETHER) && !var0.dimension().equals(Level.END)) {
         BlockPos var3 = var1.blockPosition();
         if (var0.getMaxLocalRawBrightness(var3) <= 7) {
            return true;
         } else {
            return !var0.dimension().equals(Level.OVERWORLD)
                  || !var0.isDarkOutside()
                  || !var0.canSeeSky(var3.above()) && var0.getMaxLocalRawBrightness(var3) > 9
               ? !var0.getEntitiesOfClass(Monster.class, var1.getBoundingBox().inflate(18.0), var2x -> isHostileThreat(var1, var2, var2x)).isEmpty()
               : true;
         }
      } else {
         return true;
      }
   }

   private static boolean isBoryaStrandedOverLava(ServerLevel var0, BoryaEntity var1) {
      if (!var1.isInLava() && var1.onGround()) {
         BlockPos var2 = var1.blockPosition();
         int var3 = 0;

         for (int var4 = -1; var4 <= 1; var4++) {
            for (int var5 = -1; var5 <= 1; var5++) {
               if ((var4 != 0 || var5 != 0)
                  && (
                     var0.getFluidState(var2.offset(var4, 0, var5)).is(FluidTags.LAVA)
                        || var0.getFluidState(var2.offset(var4, -1, var5)).is(FluidTags.LAVA)
                  )) {
                  var3++;
               }
            }
         }

         return var3 >= 3;
      } else {
         return true;
      }
   }

   private static void equipShieldOffhandIfEmpty(BoryaEntity var0) {
      if (CoreBugFixHooks.canBoryaUseShield() && var0.getOffhandItem().isEmpty() && var0.bag() != null) {
         Container var1 = var0.bag();

         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            ItemStack var3 = var1.getItem(var2);
            if (!var3.isEmpty() && var3.is(Items.SHIELD)) {
               var1.setItem(var2, ItemStack.EMPTY);
               var1.setChanged();
               var0.setItemInHand(InteractionHand.OFF_HAND, var3);
               return;
            }
         }
      }
   }

   private static ItemStack takeHealingSplashFromBag(Container var0) {
      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && (var2.is(Items.SPLASH_POTION) || var2.is(Items.LINGERING_POTION))) {
            PotionContents var3 = (PotionContents)var2.get(DataComponents.POTION_CONTENTS);
            if (var3 != null) {
               boolean var4 = false;

               for (MobEffectInstance var6 : var3.getAllEffects()) {
                  if (var6.getEffect().equals(MobEffects.INSTANT_HEALTH) || var6.getEffect().equals(MobEffects.REGENERATION)) {
                     var4 = true;
                     break;
                  }
               }

               if (var4) {
                  ItemStack var7 = var2.split(1);
                  if (var2.isEmpty()) {
                     var0.setItem(var1, ItemStack.EMPTY);
                  }

                  var0.setChanged();
                  return var7;
               }
            }
         }
      }

      return ItemStack.EMPTY;
   }

   private static ItemStack takeBestEmergencyFoodFromBag(Container var0) {
      int var1 = -1;
      int var2 = -1;

      for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty()) {
            if (var4.is(Items.ENCHANTED_GOLDEN_APPLE)) {
               var1 = var3;
               short var8 = 1000;
               break;
            }

            if (var4.is(Items.GOLDEN_APPLE) && var2 < 500) {
               var1 = var3;
               var2 = 500;
            } else if (BoryaCookingHelper.isReadyToEatFood(var4) && !BoryaCookingHelper.isDangerousRawOrBadFood(var4)) {
               FoodProperties var5 = (FoodProperties)var4.get(DataComponents.FOOD);
               int var6 = var5 != null ? var5.comp_2491() : 2;
               int var7 = var6 * 10 + (BoryaCookingHelper.isCookedOutput(var4) ? 20 : 0);
               if (var7 > var2) {
                  var2 = var7;
                  var1 = var3;
               }
            }
         }
      }

      if (var1 < 0) {
         return ItemStack.EMPTY;
      }

      ItemStack var9 = var0.getItem(var1);
      int var10 = !var9.is(Items.GOLDEN_APPLE) && !var9.is(Items.ENCHANTED_GOLDEN_APPLE) ? Math.min(2, var9.getCount()) : 1;
      ItemStack var11 = var9.split(var10);
      if (var9.isEmpty()) {
         var0.setItem(var1, ItemStack.EMPTY);
      }

      var0.setChanged();
      return var11;
   }

   private static void tossItemTowardPlayer(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, ItemStack var3) {
      Vec3 var4 = var1.getEyePosition().add(0.0, -0.15, 0.0);
      Vec3 var5 = var2.getEyePosition().subtract(var4);
      double var6 = Math.max(0.25, Math.hypot(var5.x, var5.z));
      ItemEntity var8 = new ItemEntity(var0, var4.x, var4.y, var4.z, var3);
      var8.setPickUpDelay(5);
      var8.setThrower(var1);
      double var9 = Math.min(0.45, var6 * 0.08 + 0.16);
      var8.setDeltaMovement(var5.x / var6 * var9, 0.22, var5.z / var6 * var9);
      var0.addFreshEntity(var8);
      var0.sendParticles(ParticleTypes.HEART, var4.x, var4.y + 0.3, var4.z, 2, 0.2, 0.2, 0.2, 0.02);
      var0.playSound(null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.1F);
   }

   private static String nameMobRu(Mob var0) {
      if (var0 == null) {
         return "монстр";
      }

      if (var0 instanceof ZombifiedPiglin) {
         return "зомби-пиглин";
      }

      if (var0 instanceof Piglin) {
         return "пиглин";
      }

      if (var0 instanceof Creeper) {
         return "крипер";
      }

      if (var0 instanceof Skeleton) {
         return "скелет";
      }

      if (var0 instanceof Zombie) {
         return "зомби";
      }

      if (var0 instanceof Spider) {
         return "паук";
      }

      if (var0 instanceof EnderMan) {
         return "эндермен";
      }

      if (var0 instanceof Witch) {
         return "ведьма";
      }

      if (var0 instanceof Pillager) {
         return "разбойник";
      }

      if (var0 instanceof Vindicator) {
         return "поборник";
      }

      if (var0 instanceof Blaze) {
         return "ифрит";
      }

      if (var0 instanceof Warden) {
         return "Хранитель";
      }

      try {
         String var1 = var0.getDisplayName().getString();
         if (var1 != null && !var1.isBlank() && var1.length() <= 24 && !var1.startsWith("entity.")) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return "монстр";
   }
}
