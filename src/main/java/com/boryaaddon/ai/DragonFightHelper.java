package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.server.MinecraftServer;

public final class DragonFightHelper {
   private static final Map<UUID, DragonFightHelper.DragonState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> SHOCKED_BORYAS = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final String[] DRAGON_FIRST_SHOCK = new String[]{
      "ЧТО ЭТО ЗА ГРОМАДНЫЙ ЧЁРНЫЙ ДРАКОН?! У МЕНЯ ШЕРСТЬ ДЫБОМ!! ОН ЖЕ ОГРОМНЫЙ!!",
      "ОГО-ОГО!! ЭТО ЖЕ ДРАКОН КРАЯ!! У меня аж лапы подкосились, но я тебя не брошу!",
      "МАМОЧКИ, ДРАКОН!! Настоящий летающий дракон!! Держись, будем ломать его кристаллы!"
   };
   private static final String[] CRYSTAL_BOW_LINES = new String[]{
      "Вижу кристалл на башне, натягиваю лук!",
      "Щас сниму этот фиолетовый кристалл стрелой!",
      "Занимаю позицию и бью по кристаллу из лука!",
      "Цель на кристалл, лови стрелу!"
   };
   private static final String[] CRYSTAL_ELYTRA_LINES = new String[]{
      "Взлетаю на элитрах прямо к кристаллу!", "Сейчас с воздуха разнесу эту башню на элитрах!", "Запускаю фейерверк, лечу ломать кристалл!"
   };
   private static final String[] CRYSTAL_PILLAR_LINES = new String[]{
      "Стрел нет или решётка мешает, строюсь на башню руками!",
      "Лезу блоками к кристаллу, прикрой снизу!",
      "Раз стрелять нельзя, поднимусь столбом прямо к кристаллу!"
   };
   private static final String[] DRAGON_CRIT_LINES = new String[]{
      "Дракон сел! Бью критами прямо в голову!", "Лови крит, ящерица крылатая!", "Получай по башке! Накидываю критами!"
   };
   private static final String[] DRAGON_VICTORY_LINES = new String[]{
      "МЫ ПОБЕДИЛИ ДРАКОНА!! МЫ ЭТО СДЕЛАЛИ!! УРААА, МЯУ!!",
      "ОН ПОВЕРЖЕН!! Мы одолели Дракона Края!! Лучшая команда в мире!",
      "ПОБЕДА!! Вот это битва была!! У меня до сих пор хвост трясётся от радости!!"
   };

   private DragonFightHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      SHOCKED_BORYAS.clear();
   }

   public static boolean isDragonAlive(ServerLevel var0) {
      return var0 != null && PortalAndDimensionHelper.isEnd(var0) && !var0.getDragons().isEmpty();
   }

   public static boolean isManualFocusActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      DragonFightHelper.DragonState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.manualFocusRequested;
   }

   public static boolean isControllingBorya(BoryaEntity var0) {
      if (var0 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
         if (var0.level() instanceof ServerLevel var1 && isDragonAlive(var1)) {
            DragonFightHelper.DragonState var3 = STATES.get(var0.getUUID());
            return var3 != null && var3.controllingActive && !var3.pausedByPlayer;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isProtectedFromCrystalBlast(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      DragonFightHelper.DragonState var3 = STATES.get(var0.getUUID());
      return var3 != null && var1 <= var3.crystalBlastSafeUntilTick;
   }

   public static boolean isHoldingPortalCritStance(BoryaEntity var0) {
      if (!isControllingBorya(var0)) {
         return false;
      }

      DragonFightHelper.DragonState var1 = STATES.get(var0.getUUID());
      return var1 != null && var1.holdingPortalCritStance;
   }

   public static void stopManualFocus(BoryaEntity var0) {
      if (var0 != null) {
         DragonFightHelper.DragonState var1 = STATES.get(var0.getUUID());
         if (var1 != null) {
            long var2 = var0.level() != null ? var0.level().getGameTime() : 0L;
            var1.manualFocusRequested = false;
            var1.pausedByPlayer = true;
            var1.controllingActive = false;
            var1.holdingPortalCritStance = false;
            cancelBowDraw(var0, var1, var2);
            var1.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
            var1.currentCrystalId = null;
            var1.elytraTargetPos = null;
            var1.elytraLandedOnTower = false;
            var1.cageRetreatPhase = false;
            var1.critJumpPending = false;
            if (var0.level() instanceof ServerLevel var4 && ElytraFlightHelper.isTargetFlightActive(var0)) {
               ElytraFlightHelper.stopTargetFlight(var0, var4, var4.getGameTime());
            }
         }
      }
   }

   public static boolean toggleDragonHelp(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      DragonFightHelper.DragonState var3 = STATES.get(var0.getUUID());
      if (var3 != null && (var3.manualFocusRequested || var3.controllingActive && !var3.pausedByPlayer)) {
         stopManualFocus(var0);
         var0.getNavigation().stop();
         AddonSpeech.speakExact(var0, "Хорошо, отхожу от Дракона, держусь рядом с тобой!", "спокойно", 3, null, var2 != null ? var2.getEyePosition() : null);
         return true;
      } else {
         return requestDragonHelp(var0, var1, var2);
      }
   }

   public static boolean requestDragonHelp(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (PortalAndDimensionHelper.isEnd(var1) && isDragonAlive(var1)) {
         long var3 = var1.getGameTime();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 2400L);
         DragonFightHelper.DragonState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new DragonFightHelper.DragonState());
         var5.pausedByPlayer = false;
         var5.manualFocusRequested = true;
         var5.manualFocusUntilTick = var3 + 3600L;
         var5.nextBowShotTick = 0L;
         var5.nextMeleeHitTick = 0L;
         var5.currentCrystalId = null;
         var5.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
         var5.elytraTargetPos = null;
         var5.elytraLandedOnTower = false;
         var5.cageRetreatPhase = false;
         var5.placedShieldBlockForCrystal = false;
         List var6 = var1.getEntitiesOfClass(EndCrystal.class, var0.getBoundingBox().inflate(128.0), Entity::isAlive);
         if (!var6.isEmpty()) {
            var5.hadCrystalsAlive = true;
            var5.announcedAllCrystalsGone = false;
            if (canShootBow(var0, var1)) {
               AddonSpeech.speakExact(
                  var0,
                  "Есть! Вижу кристаллы (" + var6.size() + " шт.), сбиваю их, а потом сразу к порталу на Дракона!",
                  "злой",
                  11,
                  null,
                  ((EndCrystal)var6.get(0)).position()
               );
            } else if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
               AddonSpeech.speakExact(
                  var0, "Есть! Взлетаю на элитрах сносить кристаллы (" + var6.size() + " шт.)!", "злой", 11, null, ((EndCrystal)var6.get(0)).position()
               );
            } else {
               AddonSpeech.speakExact(
                  var0,
                  "Стрел нет, буду строиться блоками к башням и ломать кристаллы (" + var6.size() + " шт.)!",
                  "злой",
                  11,
                  null,
                  ((EndCrystal)var6.get(0)).position()
               );
            }
         } else {
            var5.announcedAllCrystalsGone = true;
            AddonSpeech.speakExact(
               var0,
               "Кристаллов уже нет, бегу к центру портала ждать Дракона и бить его критами!",
               "злой",
               11,
               null,
               ((EnderDragon)var1.getDragons().get(0)).position()
            );
         }

         return true;
      } else {
         AddonSpeech.speakExact(
            var0, "Дракона Края тут сейчас нет, можно спокойно исследовать мир!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null
         );
         return true;
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
   }

   public static void tickEveryTick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null && PortalAndDimensionHelper.isEnd(var1)) {
         if (var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
            DragonFightHelper.DragonState var9 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new DragonFightHelper.DragonState());
            if (isBowStack(var0.getMainHandItem())) {
               if (var9.bowHeldTicks < 100) {
                  var9.bowHeldTicks++;
               }
            } else {
               var9.bowHeldTicks = 0;
            }

            List var5 = var1.getDragons();
            if (var5.isEmpty()) {
               var9.controllingActive = false;
               var9.holdingPortalCritStance = false;
               cancelBowDraw(var0, var9, var2);
               if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                  ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
               }

               if (var9.sawDragonAlive) {
                  var9.sawDragonAlive = false;
                  var9.manualFocusRequested = false;
                  var9.pausedByPlayer = false;
                  var9.hadCrystalsAlive = false;
                  var9.announcedAllCrystalsGone = false;
                  var9.currentCrystalId = null;
                  var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                  var9.elytraTargetPos = null;
                  var9.elytraLandedOnTower = false;
                  var9.cageRetreatPhase = false;
                  MinecraftServer var10 = var1.getServer();
                  if (var10 != null) {
                     AddonSkillsData.get(var10).addXp(var10, AddonBranch.END, 120);
                  }

                  var0.eyes().лицоРеплики(9, 5.0F);
                  var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.2, var0.getZ(), 20, 0.7, 0.7, 0.7, 0.08);
                  var1.sendParticles(ParticleTypes.FIREWORK, var0.getX(), var0.getY() + 1.4, var0.getZ(), 18, 0.5, 0.6, 0.5, 0.12);
                  var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.9F, 1.25F);
                  AddonSpeech.speakExact(var0, DRAGON_VICTORY_LINES[RNG.nextInt(DRAGON_VICTORY_LINES.length)], "радость", 9, "CELEBRATE_HOP", null);
               }
            } else {
               EnderDragon var6 = (EnderDragon)var5.get(0);
               if (var6.isAlive() && !(var6.getHealth() <= 0.0F)) {
                  var9.sawDragonAlive = true;
                  if (var9.manualFocusRequested && var2 > var9.manualFocusUntilTick) {
                     var9.manualFocusRequested = false;
                  }

                  if (SHOCKED_BORYAS.add(var0.getUUID())) {
                     var0.eyes().вздрогнуть(var6.position(), 60);
                     var0.eyes().лицоРеплики(5, 5.0F);
                     AddonSpeech.speakExact(var0, DRAGON_FIRST_SHOCK[RNG.nextInt(DRAGON_FIRST_SHOCK.length)], "испуг", 5, "SHOCK_BACK", var6.position());
                     var9.nextDragonLineTick = var2 + 200L;
                  }

                  if (var9.pausedByPlayer || !CoreBugFixHooks.canBoryaFight()) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else if (ElytraFlightHelper.isFlying(var0) && !ElytraFlightHelper.isTargetFlightActive(var0)) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else if (PortalAndDimensionHelper.isEnteringPortal(var0)) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else {
                     boolean var7 = var0.meters() != null && var0.meters().value("сытость") <= 2.5;
                     if ((var7 || var0.getHealth() <= var0.getMaxHealth() * 0.35F)
                        && !ElytraFlightHelper.isFlying(var0)
                        && var0.onGround()
                        && !var9.holdingPortalCritStance
                        && BoryaCookingHelper.hasReadyFoodInBag(var0)) {
                        var9.controllingActive = false;
                        cancelBowDraw(var0, var9, var2);
                     } else {
                        var9.controllingActive = true;
                        if (ElytraFlightHelper.isFlying(var0) || !tickEmergencyDodge(var0, var1, var6, var9, var2)) {
                           List var8 = var1.getEntitiesOfClass(EndCrystal.class, var0.getBoundingBox().inflate(128.0), Entity::isAlive);
                           if (!var8.isEmpty()) {
                              var9.holdingPortalCritStance = false;
                              var9.hadCrystalsAlive = true;
                              var9.announcedAllCrystalsGone = false;
                              tickCrystalPhase(var0, var1, var8, var9, var2);
                           } else {
                              if (var9.hadCrystalsAlive && !var9.announcedAllCrystalsGone) {
                                 var9.announcedAllCrystalsGone = true;
                                 var9.currentCrystalId = null;
                                 var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                                 var9.elytraTargetPos = null;
                                 var9.elytraLandedOnTower = false;
                                 var9.cageRetreatPhase = false;
                                 cancelBowDraw(var0, var9, var2);
                                 if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                                    ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
                                 }

                                 AddonSpeech.speakExact(
                                    var0, "ВСЕ КРИСТАЛЛЫ СЛОМАНЫ!! Бегу к центру портала ждать Дракона!", "злой", 11, "CELEBRATE_HOP", var6.position()
                                 );
                              } else if (var9.crystalPlan != DragonFightHelper.CrystalPlan.NONE) {
                                 var9.currentCrystalId = null;
                                 var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                                 var9.elytraTargetPos = null;
                                 var9.elytraLandedOnTower = false;
                                 var9.cageRetreatPhase = false;
                                 cancelBowDraw(var0, var9, var2);
                                 if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                                    ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
                                 }
                              }

                              tickPortalAndDragonPhase(var0, var1, var6, var9, var2);
                           }
                        }
                     }
                  }
               } else {
                  var9.controllingActive = false;
                  var9.holdingPortalCritStance = false;
                  cancelBowDraw(var0, var9, var2);
               }
            }
         } else {
            DragonFightHelper.DragonState var4 = STATES.get(var0.getUUID());
            if (var4 != null) {
               var4.controllingActive = false;
               var4.holdingPortalCritStance = false;
               cancelBowDraw(var0, var4, var2);
               if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                  ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
               }
            }
         }
      }
   }

   private static boolean isSafeDodgeDirection(ServerLevel var0, BoryaEntity var1, double var2, double var4) {
      for (double var9 : new double[]{1.2, 2.2}) {
         double var11 = var1.getX() + var2 * var9;
         double var13 = var1.getZ() + var4 * var9;
         BlockPos var15 = BlockPos.containing(var11, var1.getY(), var13);
         boolean var16 = false;

         for (int var17 = 0; var17 >= -3; var17--) {
            BlockPos var18 = var15.offset(0, var17, 0);
            if (!var0.getFluidState(var18).isEmpty()) {
               return false;
            }

            if (!var0.getBlockState(var18).getCollisionShape(var0, var18).isEmpty()) {
               var16 = true;
               break;
            }
         }

         if (!var16) {
            return false;
         }
      }

      return true;
   }

   private static boolean tickEmergencyDodge(BoryaEntity var0, ServerLevel var1, EnderDragon var2, DragonFightHelper.DragonState var3, long var4) {
      List var6 = var1.getEntitiesOfClass(DragonFireball.class, var0.getBoundingBox().inflate(11.0), Entity::isAlive);
      if (!var6.isEmpty()) {
         DragonFireball var24 = (DragonFireball)var6.get(0);
         Vec3 var26 = var24.getDeltaMovement();
         double var28 = -var26.z;
         double var30 = var26.x;
         double var32 = Math.hypot(var28, var30);
         if (var32 < 0.05) {
            var28 = var0.getX() - var24.getX();
            var30 = var0.getZ() - var24.getZ();
            var32 = Math.max(0.1, Math.hypot(var28, var30));
         }

         double var33 = var28 / var32;
         double var34 = var30 / var32;
         boolean var19 = isSafeDodgeDirection(var1, var0, var33, var34);
         if (!var19 && isSafeDodgeDirection(var1, var0, -var33, -var34)) {
            var33 = -var33;
            var34 = -var34;
            var19 = true;
         }

         cancelBowDraw(var0, var3, var4);
         if (var19) {
            var0.setDeltaMovement(var33 * 0.34, Math.max(var0.getDeltaMovement().y, 0.14), var34 * 0.34);
            var0.hurtMarked = true;
         }

         if (var4 >= var3.nextDodgeLineTick) {
            var3.nextDodgeLineTick = var4 + 180L;
            AddonSpeech.speakExact(var0, "Осторожно, шар дракона летит!! В сторону!", "испуг", 11, null, var24.position());
         }

         return true;
      } else {
         List var7 = var1.getEntitiesOfClass(AreaEffectCloud.class, var0.getBoundingBox().inflate(2.6), Entity::isAlive);
         if (!var7.isEmpty()) {
            AreaEffectCloud var25 = (AreaEffectCloud)var7.get(0);
            double var27 = var0.getX() - var25.getX();
            double var29 = var0.getZ() - var25.getZ();
            double var31 = Math.hypot(var27, var29);
            if (var31 < 0.1) {
               var27 = 1.0;
               var29 = 0.0;
               var31 = 1.0;
            }

            double var15 = var27 / var31;
            double var17 = var29 / var31;
            cancelBowDraw(var0, var3, var4);
            if (isSafeDodgeDirection(var1, var0, var15, var17)) {
               var0.setDeltaMovement(var15 * 0.3, var0.getDeltaMovement().y, var17 * 0.3);
               var0.hurtMarked = true;
               if (var4 % 6L == 0L) {
                  var0.getNavigation().moveTo(var0.getX() + var15 * 4.5, var0.getY(), var0.getZ() + var17 * 4.5, 1.3);
               }
            }

            return true;
         } else {
            DragonPhaseInstance var8 = var2.getPhaseManager().getCurrentPhase();
            boolean var9 = var8.isSitting() || var8.getPhase() == EnderDragonPhase.LANDING || var8.getPhase() == EnderDragonPhase.LANDING_APPROACH;
            Vec3 var10 = var2.getDeltaMovement();
            double var11 = Math.hypot(var10.x, var10.z);
            if (!var9 && !var3.holdingPortalCritStance && var0.distanceToSqr(var2) < 100.0 && var11 > 0.3) {
               Vec3 var13 = var0.position().subtract(var2.position());
               if (var13.x * var10.x + var13.z * var10.z > 0.0) {
                  double var14 = -var10.z;
                  double var16 = var10.x;
                  double var18 = Math.max(0.1, Math.hypot(var14, var16));
                  double var20 = var14 / var18;
                  double var22 = var16 / var18;
                  if (!isSafeDodgeDirection(var1, var0, var20, var22)) {
                     if (!isSafeDodgeDirection(var1, var0, -var20, -var22)) {
                        return false;
                     }

                     var20 = -var20;
                     var22 = -var22;
                  }

                  cancelBowDraw(var0, var3, var4);
                  var0.setDeltaMovement(var20 * 0.32, var0.getDeltaMovement().y, var22 * 0.32);
                  var0.hurtMarked = true;
                  if (var4 >= var3.nextDodgeLineTick) {
                     var3.nextDodgeLineTick = var4 + 220L;
                     AddonSpeech.speakExact(var0, "Дракон пикирует!! Отскакиваем!", "испуг", 5, null, var2.position());
                  }

                  return true;
               }
            }

            return false;
         }
      }
   }

   private static void tickCrystalPhase(BoryaEntity var0, ServerLevel var1, List<EndCrystal> var2, DragonFightHelper.DragonState var3, long var4) {
      EndCrystal var6 = findCrystalById(var2, var3.currentCrystalId);
      if (var6 == null || var3.crystalPlan == DragonFightHelper.CrystalPlan.NONE || var4 > var3.planTimeoutTick) {
         cancelBowDraw(var0, var3, var4);
         if (ElytraFlightHelper.isTargetFlightActive(var0)) {
            ElytraFlightHelper.stopTargetFlight(var0, var1, var4);
         }

         chooseCrystalAndStrategy(var0, var1, var2, var3, var4);
         var6 = findCrystalById(var2, var3.currentCrystalId);
         if (var6 == null) {
            return;
         }
      }

      switch (var3.crystalPlan) {
         case BOW:
            tickCrystalBow(var0, var1, var6, var3, var4);
            break;
         case ELYTRA:
            tickCrystalElytra(var0, var1, var6, var3, var4);
            break;
         case PILLAR:
            tickCrystalPillar(var0, var1, var6, var3, var4);
            break;
         default:
            var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
      }
   }

   private static void chooseCrystalAndStrategy(BoryaEntity var0, ServerLevel var1, List<EndCrystal> var2, DragonFightHelper.DragonState var3, long var4) {
      boolean var6 = canShootBow(var0, var1);
      boolean var7 = ElytraFlightHelper.canLaunchWithElytra(var0, var1);
      boolean var8 = countBuildingBlocks(var0) >= 4 || !findPickaxe(var0).isEmpty();
      EndCrystal var9 = null;
      double var10 = Double.MAX_VALUE;

      for (EndCrystal var13 : var2) {
         double var14 = Math.sqrt(var0.distanceToSqr(var13));
         boolean var16 = isCrystalCaged(var1, var13);
         double var17 = var14;
         if (var16 && var6 && !var7) {
            var17 += 18.0;
         }

         if (var17 < var10) {
            var10 = var17;
            var9 = var13;
         }
      }

      if (var9 != null) {
         boolean var19 = isCrystalCaged(var1, var9);
         DragonFightHelper.CrystalPlan var20;
         if (var19) {
            if (var7) {
               var20 = DragonFightHelper.CrystalPlan.ELYTRA;
            } else if (var8) {
               var20 = DragonFightHelper.CrystalPlan.PILLAR;
            } else if (var6) {
               var20 = DragonFightHelper.CrystalPlan.BOW;
            } else {
               var20 = DragonFightHelper.CrystalPlan.PILLAR;
            }
         } else if (var6 && var7) {
            double var21 = var0.distanceToSqr(var9);
            float var22 = var21 > 1024.0 ? 0.35F : 0.2F;
            var20 = RNG.nextFloat() < var22 ? DragonFightHelper.CrystalPlan.ELYTRA : DragonFightHelper.CrystalPlan.BOW;
         } else if (var6) {
            var20 = DragonFightHelper.CrystalPlan.BOW;
         } else if (var7) {
            var20 = DragonFightHelper.CrystalPlan.ELYTRA;
         } else {
            var20 = DragonFightHelper.CrystalPlan.PILLAR;
         }

         var3.currentCrystalId = var9.getUUID();
         var3.crystalPlan = var20;
         var3.planChosenTick = var4;
         var3.planTimeoutTick = var4 + (var20 == DragonFightHelper.CrystalPlan.PILLAR ? 900L : 520L);
         var3.bowBlockedTicks = 0;
         var3.bowMissCrystalId = var9.getUUID();
         var3.consecutiveCrystalShots = 0;
         var3.pillarBasePos = null;
         var3.pillarBlocksPlaced = 0;
         var3.pillarStuckTicks = 0;
         var3.elytraAssaultActive = false;
         var3.elytraTargetPos = null;
         var3.elytraLandedOnTower = false;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         if (var4 >= var3.nextDragonLineTick && !var0.bubble().говорит()) {
            var3.nextDragonLineTick = var4 + 220L;
            if (var20 == DragonFightHelper.CrystalPlan.BOW) {
               AddonSpeech.speakExact(var0, CRYSTAL_BOW_LINES[RNG.nextInt(CRYSTAL_BOW_LINES.length)], "злой", 11, null, var9.position());
            } else if (var20 == DragonFightHelper.CrystalPlan.ELYTRA) {
               AddonSpeech.speakExact(var0, CRYSTAL_ELYTRA_LINES[RNG.nextInt(CRYSTAL_ELYTRA_LINES.length)], "радость", 9, null, var9.position());
            } else {
               AddonSpeech.speakExact(var0, CRYSTAL_PILLAR_LINES[RNG.nextInt(CRYSTAL_PILLAR_LINES.length)], "злой", 11, null, var9.position());
            }
         }
      }
   }

   private static void tickCrystalBow(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonFightHelper.DragonState var3, long var4) {
      if (!canShootBow(var0, var1)) {
         cancelBowDraw(var0, var3, var4);
         if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
            var3.elytraTargetPos = null;
            var3.elytraLandedOnTower = false;
            var3.planTimeoutTick = var4 + 520L;
            AddonSpeech.speakExact(var0, "Стрелы кончились! Взлетаю на элитрах к кристаллу!", "злой", 11, null, var2.position());
         } else {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
            var3.planTimeoutTick = var4 + 900L;
            AddonSpeech.speakExact(var0, "Стрелы кончились! Строюсь к башне руками!", "злой", 11, null, var2.position());
         }
      } else {
         if (!isBowStack(var0.getMainHandItem())) {
            equipBestBow(var0);
            var3.bowHeldTicks = 0;
         }

         Vec3 var6 = var2.position().add(0.0, 1.15, 0.0);
         double var7 = Math.hypot(var2.getX() - var0.getX(), var2.getZ() - var0.getZ());
         boolean var9 = hasClearBowShot(var1, var0, var6);
         boolean var10 = isPerchedHighOnTower(var1, var0);
         double var11 = var10 ? 74.0 : 52.0;
         boolean var13 = var7 >= 8.0 && var7 <= var11;
         boolean var14 = var2.getUUID().equals(var3.bowMissCrystalId) && var3.consecutiveCrystalShots >= 3;
         if (var3.drawingBow) {
            if (var9 && !(var7 > var11 + 6.0) && !var14) {
               tickActiveBowDraw(var0, var1, var2, var6, var3, var4);
               return;
            }

            cancelBowDraw(var0, var3, var4);
         }

         if (var14) {
            var3.consecutiveCrystalShots = 0;
            var3.bowBlockedTicks = 0;
            if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
               var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
               var3.elytraTargetPos = null;
               var3.elytraLandedOnTower = false;
               var3.planTimeoutTick = var4 + 520L;
            } else {
               var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
               var3.planTimeoutTick = var4 + 900L;
            }
         } else if (var9 && var13) {
            var3.bowBlockedTicks = 0;
            var0.getNavigation().stop();
            aimBodyAndHeadAt(var0, var6);
            if (var4 >= var3.nextBowShotTick) {
               startBowDraw(var0, var3, var2, var6, false, var4);
            }
         } else {
            var3.bowBlockedTicks++;
            if (var10 && var3.bowBlockedTicks >= 16) {
               var3.bowBlockedTicks = 0;
               descendSafelyFromTowerToward(var0, var1, var2.position(), var3, var4);
            } else if (var3.bowBlockedTicks > 85) {
               if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
                  var3.elytraTargetPos = null;
                  var3.elytraLandedOnTower = false;
                  var3.planTimeoutTick = var4 + 520L;
               } else {
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
                  var3.planTimeoutTick = var4 + 900L;
               }

               var3.bowBlockedTicks = 0;
            } else {
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 14L;
                  BlockPos var15 = findGoodBowVantagePos(var1, var0, var2);
                  if (var15 != null) {
                     var0.getNavigation().moveTo(var15.getX() + 0.5, var15.getY(), var15.getZ() + 0.5, 1.25);
                  } else {
                     double var16 = var2.getX() - var0.getX();
                     double var18 = var2.getZ() - var0.getZ();
                     double var20 = Math.max(0.1, Math.hypot(var16, var18));
                     double var22;
                     double var24;
                     if (var7 < 9.0) {
                        var22 = var0.getX() - var16 / var20 * 11.0;
                        var24 = var0.getZ() - var18 / var20 * 11.0;
                     } else if (var7 > 34.0) {
                        var22 = var0.getX() + var16 / var20 * 12.0;
                        var24 = var0.getZ() + var18 / var20 * 12.0;
                     } else {
                        var22 = var0.getX() - var18 / var20 * 10.0;
                        var24 = var0.getZ() + var16 / var20 * 10.0;
                     }

                     var0.getNavigation().moveTo(var22, var0.getY(), var24, 1.22);
                  }
               }

               aimBodyAndHeadAt(var0, var6);
            }
         }
      }
   }

   private static void tickCrystalElytra(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonFightHelper.DragonState var3, long var4) {
      Vec3 var6 = var2.position();
      double var7 = Math.hypot(var0.getX() - var6.x, var0.getZ() - var6.z);
      if (var3.elytraTargetPos == null) {
         var3.elytraTargetPos = computeFixedTowerLandingSpot(var1, var0, var2);
      }

      if (!var3.elytraLandedOnTower && var0.getY() >= var6.y - 3.0 && var7 <= 5.8) {
         if (ElytraFlightHelper.isTargetFlightActive(var0)) {
            ElytraFlightHelper.stopTargetFlight(var0, var1, var4);
         }

         var3.elytraLandedOnTower = true;
         var3.elytraAssaultActive = false;
      }

      if (var3.elytraLandedOnTower) {
         if (!(var0.getY() < var6.y - 7.5)) {
            tickTowerTopCrystalDestroy(var0, var1, var2, var3, var4);
            return;
         }

         var3.elytraLandedOnTower = false;
         var3.elytraTargetPos = null;
         if (canShootBow(var0, var1) && (!isCrystalCaged(var1, var2) || var3.cageBarsBrokenForCrystal > 0)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.BOW;
            var3.planTimeoutTick = var4 + 460L;
            return;
         }
      }

      if (ElytraFlightHelper.isTargetFlightActive(var0)) {
         ElytraFlightHelper.updateTargetFlight(var0, var3.elytraTargetPos, var4);
      } else if (ElytraFlightHelper.canLaunchWithElytra(var0, var1) && ElytraFlightHelper.startTargetFlight(var0, var1, var3.elytraTargetPos, var4)) {
         var3.elytraAssaultActive = true;
         var3.elytraAssaultStartTick = var4;
      } else {
         var3.elytraTargetPos = null;
         if (canShootBow(var0, var1) && !isCrystalCaged(var1, var2)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.BOW;
            var3.planTimeoutTick = var4 + 440L;
         } else {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
            var3.planTimeoutTick = var4 + 900L;
         }
      }
   }

   private static void tickCrystalPillar(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonFightHelper.DragonState var3, long var4) {
      Vec3 var6 = var2.position();
      double var7 = var0.position().distanceTo(var6);
      boolean var9 = !isCrystalCaged(var1, var2);
      double var10 = var9 ? var6.y - 1.15 : var6.y - 1.65;
      if ((!(var7 <= 5.5) || !(var0.getY() >= var10)) && (!var3.cageRetreatPhase || !var2.getUUID().equals(var3.cageBreachedCrystalId))) {
         if (var0.getY() >= var6.y - 1.2 && var7 > 4.5) {
            double var27 = var6.x - var0.getX();
            double var28 = var6.z - var0.getZ();
            double var29 = Math.max(0.1, Math.hypot(var27, var28));
            var0.getNavigation().moveTo(var6.x, var6.y, var6.z, 1.2);
            var0.setDeltaMovement(var27 / var29 * 0.16, var0.getDeltaMovement().y, var28 / var29 * 0.16);
            var0.hurtMarked = true;
            aimBodyAndHeadAt(var0, var6.add(0.0, 0.8, 0.0));
         } else if (countBuildingBlocks(var0) < 4) {
            BlockPos var26 = findNearbyEndStoneToHarvest(var1, var0.blockPosition());
            if (var26 != null) {
               if (var0.blockPosition().distSqr(var26) > 12.0) {
                  if (var4 >= var3.nextNavTick) {
                     var3.nextNavTick = var4 + 12L;
                     var0.getNavigation().moveTo(var26.getX() + 0.5, var26.getY() + 1.0, var26.getZ() + 0.5, 1.2);
                  }
               } else {
                  var0.getNavigation().stop();
                  equipPickaxe(var0);
                  aimBodyAndHeadAt(var0, Vec3.atCenterOf(var26));
                  if (var4 >= var3.nextCageMineTick) {
                     var3.nextCageMineTick = var4 + 14L;
                     BlockState var13 = var1.getBlockState(var26);
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, var13),
                        var26.getX() + 0.5,
                        var26.getY() + 0.5,
                        var26.getZ() + 0.5,
                        8,
                        0.25,
                        0.25,
                        0.25,
                        0.05
                     );
                     var1.playSound(null, var26, var13.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.7F, 1.0F);
                     var1.destroyBlock(var26, false, var0);
                     AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.END_STONE, 1));
                  }
               }
            } else {
               if (var4 >= var3.nextNoAmmoWarnTick && !var0.bubble().говорит()) {
                  var3.nextNoAmmoWarnTick = var4 + 360L;
                  AddonSpeech.speakExact(var0, "Нет ни стрел, ни блоков, чтобы залезть на башню! Кинь стрелы или блоки!", "вопрос", 6, null, null);
               }
            }
         } else {
            if (var3.pillarBasePos == null) {
               var3.pillarBasePos = findPillarClimbBase(var1, var0, var2);
               if (var3.pillarBasePos == null) {
                  var3.currentCrystalId = null;
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                  return;
               }
            }

            double var12 = Math.hypot(
               var0.getX() - (var3.pillarBasePos.getX() + 0.5), var0.getZ() - (var3.pillarBasePos.getZ() + 0.5)
            );
            if (var12 > 3.5 && var0.getY() > var3.pillarBasePos.getY() + 4.5) {
               descendSafelyFromTowerToward(var0, var1, Vec3.atCenterOf(var3.pillarBasePos), var3, var4);
            } else if (var0.getY() <= var3.pillarBasePos.getY() + 1.5 && var12 > 1.35) {
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 10L;
                  var0.getNavigation()
                     .moveTo(var3.pillarBasePos.getX() + 0.5, var3.pillarBasePos.getY(), var3.pillarBasePos.getZ() + 0.5, 1.25);
               }
            } else {
               var0.getNavigation().stop();
               double var14 = var3.pillarBasePos.getX() + 0.5;
               double var16 = var3.pillarBasePos.getZ() + 0.5;
               double var18 = Mth.clamp((var14 - var0.getX()) * 0.25, -0.14, 0.14);
               double var20 = Mth.clamp((var16 - var0.getZ()) * 0.25, -0.14, 0.14);
               BlockPos var22 = var0.blockPosition().above(2);
               BlockState var23 = var1.getBlockState(var22);
               if (var23.isAir() || var23.is(Blocks.OBSIDIAN) || var23.is(Blocks.BEDROCK)) {
                  equipBuildingBlock(var0);
                  aimBodyAndHeadAt(var0, new Vec3(var14, var0.getY() - 0.5, var16));
                  if (var0.onGround() && var4 >= var3.nextPillarPlaceTick) {
                     var0.setDeltaMovement(var18, 0.44, var20);
                     var0.setOnGround(false);
                     var0.hurtMarked = true;
                     var3.pillarJumpStartTick = var4;
                     var3.pillarWaitingToPlace = true;
                  } else if (var3.pillarWaitingToPlace) {
                     BlockPos var24 = new BlockPos(
                        var3.pillarBasePos.getX(), Mth.floor(var0.getY() - 0.85), var3.pillarBasePos.getZ()
                     );
                     if (var0.getY() >= var24.getY() + 0.92 && var1.getBlockState(var24).canBeReplaced()) {
                        BlockState var25 = consumeOneBuildingBlock(var0);
                        if (var25 != null) {
                           var1.setBlock(var24, var25, 3);
                           var1.playSound(null, var24, var25.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                           var0.swing(InteractionHand.MAIN_HAND);
                           var3.pillarBlocksPlaced++;
                           var3.nextPillarPlaceTick = var4 + 7L;
                           var3.pillarWaitingToPlace = false;
                           var0.setDeltaMovement(var18, Math.min(var0.getDeltaMovement().y, 0.05), var20);
                           var0.hurtMarked = true;
                        } else {
                           var3.pillarWaitingToPlace = false;
                        }
                     } else if (var4 - var3.pillarJumpStartTick <= 12L && !var0.onGround()) {
                        var0.setDeltaMovement(var18, var0.getDeltaMovement().y, var20);
                        var0.hurtMarked = true;
                     } else {
                        var3.pillarWaitingToPlace = false;
                        var3.nextPillarPlaceTick = var4 + 4L;
                     }
                  }
               } else if (var23.is(Blocks.IRON_BARS)) {
                  mineIronBarBlock(var0, var1, var22, var3, var4);
               } else {
                  if (var23.getDestroySpeed(var1, var22) >= 0.0F && var4 >= var3.nextCageMineTick) {
                     var3.nextCageMineTick = var4 + 10L;
                     equipPickaxe(var0);
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.destroyBlock(var22, true, var0);
                  }
               }
            }
         }
      } else {
         tickTowerTopCrystalDestroy(var0, var1, var2, var3, var4);
      }
   }

   private static void tickTowerTopCrystalDestroy(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonFightHelper.DragonState var3, long var4) {
      Vec3 var6 = var2.position();
      Vec3 var7 = var6.add(0.0, 0.75, 0.0);
      if (!var2.getUUID().equals(var3.cageBreachedCrystalId)) {
         var3.cageBreachedCrystalId = var2.getUUID();
         var3.cageBarsBrokenForCrystal = 0;
         var3.cageBreachedBarPos = null;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         var3.towerTopTicks = 0;
      }

      var3.towerTopTicks++;
      double var8 = Math.hypot(var0.getX() - var6.x, var0.getZ() - var6.z);
      double var10 = var0.position().distanceTo(var6);
      boolean var12 = var8 < 1.85 && Math.abs(var0.getY() - var6.y) <= 2.0;
      boolean var13 = var3.towerTopTicks >= 45 && var10 <= 6.2;
      if (var12 || var3.towerTopTicks >= 18 && var0.horizontalCollision) {
         BlockPos var14 = findTouchingIronBar(var1, var0.blockPosition());
         if (var14 != null && var3.cageBarsBrokenForCrystal < 4) {
            if (mineIronBarBlock(var0, var1, var14, var3, var4)) {
               var3.cageBarsBrokenForCrystal++;
            }

            return;
         }
      }

      if (!var12 && !var13) {
         if (!var3.cageRetreatPhase) {
            if (var3.cageBarsBrokenForCrystal == 0 && !hasClearBowShot(var1, var0, var7)) {
               BlockPos var40 = findSingleCageBarToBreak(var1, var0, var2);
               if (var40 != null) {
                  Vec3 var15 = Vec3.atCenterOf(var40);
                  if (var0.position().distanceTo(var15) > 4.2) {
                     double var46 = var15.x - var0.getX();
                     double var48 = var15.z - var0.getZ();
                     double var49 = Math.max(0.1, Math.hypot(var46, var48));
                     var0.setDeltaMovement(var46 / var49 * 0.16, var0.getDeltaMovement().y, var48 / var49 * 0.16);
                     var0.hurtMarked = true;
                     aimBodyAndHeadAt(var0, var15);
                     return;
                  }

                  var0.getNavigation().stop();
                  if (mineIronBarBlock(var0, var1, var40, var3, var4)) {
                     var3.cageBarsBrokenForCrystal++;
                     var3.cageBreachedBarPos = var40;
                     var3.cageRetreatPhase = true;
                     var3.cageRetreatStartTick = var4;
                     if (!var0.bubble().говорит()) {
                        AddonSpeech.speakExact(var0, "Пробил одну решётку, отхожу подальше чтобы не задело взрывом!", "злой", 11, null, var7);
                     }
                  }

                  return;
               }
            }

            var3.cageRetreatPhase = true;
            var3.cageRetreatStartTick = var4;
         }

         double var41;
         double var44;
         if (var3.cageBreachedBarPos != null) {
            var41 = var3.cageBreachedBarPos.getX() + 0.5 - var6.x;
            var44 = var3.cageBreachedBarPos.getZ() + 0.5 - var6.z;
         } else {
            var41 = var0.getX() - var6.x;
            var44 = var0.getZ() - var6.z;
         }

         double var47 = Math.hypot(var41, var44);
         if (var47 < 0.1) {
            var41 = 1.0;
            var44 = 0.0;
            var47 = 1.0;
         }

         var41 /= var47;
         var44 /= var47;
         double var20 = var0.position().distanceTo(var6);
         double var22 = Math.hypot(var0.getX() - var6.x, var0.getZ() - var6.z);
         long var24 = var4 - var3.cageRetreatStartTick;
         if (var3.drawingBow) {
            if (canShootBow(var0, var1)) {
               var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 40L);
               tickActiveBowDraw(var0, var1, var2, var7, var3, var4);
               return;
            }

            cancelBowDraw(var0, var3, var4);
         }

         boolean var26 = canShootBow(var0, var1) && (!var2.getUUID().equals(var3.bowMissCrystalId) || var3.consecutiveCrystalShots < 1);
         if (var26) {
            if (!isBowStack(var0.getMainHandItem())) {
               equipBestBow(var0);
               var3.bowHeldTicks = 0;
            }

            boolean var27 = var22 < 4.6 && var24 < 16L;
            if (var27) {
               double var28 = var0.getX() + var41 * 0.65;
               double var30 = var0.getZ() + var44 * 0.65;
               double var32 = var0.getX() + var41 * 1.25;
               double var34 = var0.getZ() + var44 * 1.25;
               boolean var36 = hasSolidSupportWithin(
                     var1, Mth.floor(var28), Mth.floor(var0.getY()), Mth.floor(var30), 0
                  )
                  && hasSolidSupportWithin(
                     var1, Mth.floor(var32), Mth.floor(var0.getY()), Mth.floor(var34), 0
                  );
               if (var36) {
                  var0.setDeltaMovement(var41 * 0.2, var0.getDeltaMovement().y, var44 * 0.2);
                  var0.hurtMarked = true;
                  aimBodyAndHeadAt(var0, var7);
                  return;
               }
            }

            boolean var53 = hasClearBowShot(var1, var0, var7);
            if (var53 && var22 >= 3.8 && var0.getEyeY() >= var6.y + 0.15) {
               var0.getNavigation().stop();
               aimBodyAndHeadAt(var0, var7);
               var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 55L);
               if (var4 >= var3.nextBowShotTick) {
                  startBowDraw(var0, var3, var2, var7, false, var4);
               }

               return;
            }

            if (!var53 && var3.cageBarsBrokenForCrystal < 2 && var24 >= 10L) {
               BlockPos var29 = findRayBlockingIronBar(var1, var0, var7);
               if (var29 != null && var0.position().distanceTo(Vec3.atCenterOf(var29)) <= 4.6) {
                  if (mineIronBarBlock(var0, var1, var29, var3, var4)) {
                     var3.cageBarsBrokenForCrystal++;
                     var3.cageRetreatStartTick = var4;
                  }

                  return;
               }
            }

            if (var22 >= 3.8 && var24 < 20L) {
               aimBodyAndHeadAt(var0, var7);
               return;
            }
         }

         if (var22 < 3.0 && var24 < 12L) {
            double var50 = var0.getX() + var41 * 0.65;
            double var56 = var0.getZ() + var44 * 0.65;
            double var31 = var0.getX() + var41 * 1.25;
            double var33 = var0.getZ() + var44 * 1.25;
            if (hasSolidSupportWithin(var1, Mth.floor(var50), Mth.floor(var0.getY()), Mth.floor(var56), 0)
               && hasSolidSupportWithin(var1, Mth.floor(var31), Mth.floor(var0.getY()), Mth.floor(var33), 0)) {
               var0.setDeltaMovement(var41 * 0.2, var0.getDeltaMovement().y, var44 * 0.2);
               var0.hurtMarked = true;
               aimBodyAndHeadAt(var0, var7);
               return;
            }
         }

         if (!var3.placedShieldBlockForCrystal && var22 >= 2.2 && var0.getY() >= var6.y - 0.55 && countBuildingBlocks(var0) >= 1) {
            BlockPos var51 = BlockPos.containing(
               var0.getX() - var41 * 1.15, Mth.floor(var0.getY()), var0.getZ() - var44 * 1.15
            );
            if (!var51.equals(var2.blockPosition())
               && !var51.equals(var0.blockPosition())
               && var1.getBlockState(var51).canBeReplaced()
               && !var1.getBlockState(var51.below()).getCollisionShape(var1, var51.below()).isEmpty()) {
               equipBuildingBlock(var0);
               BlockState var54 = consumeOneBuildingBlock(var0);
               if (var54 != null) {
                  var1.setBlock(var51, var54, 3);
                  var1.playSound(null, var51, var54.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                  var0.swing(InteractionHand.MAIN_HAND);
                  var3.placedShieldBlockForCrystal = true;
                  var3.cageRetreatStartTick = var4 - 6L;
                  return;
               }
            }

            var3.placedShieldBlockForCrystal = true;
         }

         boolean var52 = !isCrystalCaged(var1, var2);
         if (!var52 && var24 < 8L) {
            aimBodyAndHeadAt(var0, var7);
         } else if (!(var20 > 5.6)) {
            var0.getNavigation().stop();
            equipBestMeleeWeapon(var0);
            aimBodyAndHeadAt(var0, var7);
            var0.swing(InteractionHand.MAIN_HAND);
            var3.crystalBlastSafeUntilTick = var4 + 85L;
            var2.hurtClient(var1.damageSources().mobAttack(var0), 2.0F);
            var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 140, 0, true, false));
            if (hasSolidSupportWithin(
               var1,
               Mth.floor(var0.getX() + var41),
               Mth.floor(var0.getY()),
               Mth.floor(var0.getZ() + var44),
               1
            )) {
               var0.setDeltaMovement(var41 * 0.22, 0.22, var44 * 0.22);
               var0.hurtMarked = true;
            } else {
               var0.setDeltaMovement(0.0, 0.1, 0.0);
               var0.hurtMarked = true;
            }

            var3.currentCrystalId = null;
            var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
            var3.pillarBasePos = null;
            var3.elytraTargetPos = null;
            var3.elytraLandedOnTower = false;
            var3.cageRetreatPhase = false;
            var3.placedShieldBlockForCrystal = false;
         } else {
            double var55 = var6.x - var0.getX();
            double var57 = var6.z - var0.getZ();
            double var58 = Math.max(0.1, Math.hypot(var55, var57));
            double var59 = var0.horizontalCollision && var0.onGround() ? 0.44 : var0.getDeltaMovement().y;
            var0.setDeltaMovement(var55 / var58 * 0.16, var59, var57 / var58 * 0.16);
            var0.hurtMarked = true;
            aimBodyAndHeadAt(var0, var7);
         }
      } else {
         if (var13 && var3.cageBarsBrokenForCrystal < 4) {
            BlockPos var37 = findRayBlockingIronBar(var1, var0, var7);
            if (var37 != null && var0.position().distanceTo(Vec3.atCenterOf(var37)) <= 4.8) {
               if (mineIronBarBlock(var0, var1, var37, var3, var4)) {
                  var3.cageBarsBrokenForCrystal++;
               }

               return;
            }
         }

         cancelBowDraw(var0, var3, var4);
         var0.getNavigation().stop();
         equipBestMeleeWeapon(var0);
         aimBodyAndHeadAt(var0, var7);
         var0.swing(InteractionHand.MAIN_HAND);
         var3.crystalBlastSafeUntilTick = var4 + 90L;
         var2.hurtClient(var1.damageSources().mobAttack(var0), 2.0F);
         var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 140, 0, true, false));
         double var38 = var0.getX() - var6.x;
         double var16 = var0.getZ() - var6.z;
         double var18 = Math.hypot(var38, var16);
         if (var18 < 0.1) {
            var38 = 1.0;
            var16 = 0.0;
            var18 = 1.0;
         }

         var38 /= var18;
         var16 /= var18;
         var0.setDeltaMovement(var38 * 0.28, 0.24, var16 * 0.28);
         var0.hurtMarked = true;
         var3.currentCrystalId = null;
         var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
         var3.pillarBasePos = null;
         var3.elytraTargetPos = null;
         var3.elytraLandedOnTower = false;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         var3.towerTopTicks = 0;
      }
   }

   private static boolean isPerchedHighOnTower(ServerLevel var0, BoryaEntity var1) {
      if (var0 != null && var1 != null && !(var1.getY() < 71.0)) {
         BlockPos var2 = var1.blockPosition();

         for (int var3 = 1; var3 <= 4; var3++) {
            BlockState var4 = var0.getBlockState(var2.below(var3));
            if (var4.is(Blocks.OBSIDIAN) || var4.is(Blocks.BEDROCK) || var4.is(Blocks.IRON_BARS)) {
               return true;
            }
         }

         int var7 = 0;

         for (Direction var5 : Plane.HORIZONTAL) {
            BlockPos var6 = var2.relative(var5);
            if (!hasSolidSupportWithin(var0, var6.getX(), var6.getY(), var6.getZ(), 4)) {
               var7++;
            }
         }

         return var7 >= 3;
      } else {
         return false;
      }
   }

   private static void descendSafelyFromTowerToward(BoryaEntity var0, ServerLevel var1, Vec3 var2, DragonFightHelper.DragonState var3, long var4) {
      if (var0 != null && var1 != null && var2 != null) {
         var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false));
         var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 90L);
         if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
            Vec3 var6 = new Vec3(var2.x, Math.max(64.0, var2.y + 4.0), var2.z);
            if (ElytraFlightHelper.startTargetFlight(var0, var1, var6, var4)) {
               return;
            }
         }

         double var29 = Math.atan2(var2.z - var0.getZ(), var2.x - var0.getX());
         double var8 = Math.atan2(-var0.getZ(), -var0.getX());
         double var10 = Math.cos(var8);
         double var12 = Math.sin(var8);
         boolean var14 = false;
         double[] var15 = new double[]{0.0, 0.55, -0.55, 1.1, -1.1, 1.8, -1.8, Math.PI};

         for (double var19 : var15) {
            double var21 = var29 + var19;
            double var23 = Math.cos(var21);
            double var25 = Math.sin(var21);
            int var27 = Mth.floor(var0.getX() + var23 * 5.0);
            int var28 = Mth.floor(var0.getZ() + var25 * 5.0);
            if (findSurfaceStandPos(var1, var27, var28, 64) != null) {
               var10 = var23;
               var12 = var25;
               var14 = true;
               break;
            }
         }

         if (!var14) {
            double var30 = Math.max(0.1, Math.hypot(-var0.getX(), -var0.getZ()));
            var10 = -var0.getX() / var30;
            var12 = -var0.getZ() / var30;
         }

         var0.getNavigation().stop();
         double var31 = var0.onGround() ? 0.36 : Math.max(-0.18, var0.getDeltaMovement().y);
         var0.setDeltaMovement(var10 * 0.34, var31, var12 * 0.34);
         var0.hurtMarked = true;
         var0.fallDistance = 0.0F;
         aimBodyAndHeadAt(var0, new Vec3(var0.getX() + var10 * 6.0, var0.getY() - 2.0, var0.getZ() + var12 * 6.0));
      }
   }

   private static boolean mineIronBarBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2, DragonFightHelper.DragonState var3, long var4) {
      equipPickaxe(var0);
      aimBodyAndHeadAt(var0, Vec3.atCenterOf(var2));
      if (var4 >= var3.nextCageMineTick) {
         var3.nextCageMineTick = var4 + 12L;
         BlockState var6 = var1.getBlockState(var2);
         var0.swing(InteractionHand.MAIN_HAND);
         var1.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, var6),
            var2.getX() + 0.5,
            var2.getY() + 0.5,
            var2.getZ() + 0.5,
            8,
            0.25,
            0.25,
            0.25,
            0.05
         );
         var1.playSound(null, var2, var6.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
         var1.destroyBlock(var2, false, var0);
         ItemStack var7 = var0.getMainHandItem();
         if (var7.isDamageableItem()) {
            var7.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void tickPortalAndDragonPhase(BoryaEntity var0, ServerLevel var1, EnderDragon var2, DragonFightHelper.DragonState var3, long var4) {
      BlockPos var6 = getEndPortalCenter(var1, var3);
      Vec3 var7 = new Vec3(var6.getX() + 0.5, var6.getY(), var6.getZ() + 0.5);
      double var8 = Math.hypot(var0.getX() - var7.x, var0.getZ() - var7.z);
      if (var8 > 9.0 && isPerchedHighOnTower(var1, var0)) {
         var3.holdingPortalCritStance = false;
         descendSafelyFromTowerToward(var0, var1, var7, var3, var4);
      } else {
         DragonPhaseInstance var10 = var2.getPhaseManager().getCurrentPhase();
         EnderDragonPhase var11 = var10.getPhase();
         boolean var12 = var10.isSitting() || var11 == EnderDragonPhase.LANDING || var11 == EnderDragonPhase.LANDING_APPROACH;
         if (!var12) {
            var3.critJumpPending = false;
            var3.holdingPortalCritStance = var8 <= 3.2;
            if (var3.drawingBow) {
               Vec3 var35 = predictDragonPosition(var0, var2);
               double var38 = var0.distanceToSqr(var2);
               if (!(var38 > 3600.0) && hasClearBowShot(var1, var0, var35)) {
                  tickActiveBowDraw(var0, var1, var2, var35, var3, var4);
                  return;
               }

               cancelBowDraw(var0, var3, var4);
            }

            if (var8 > 3.2) {
               double var37 = var0.distanceToSqr(var2);
               if (canShootBow(var0, var1) && var4 >= var3.nextBowShotTick && var37 >= 144.0 && var37 <= 2500.0) {
                  Vec3 var39 = predictDragonPosition(var0, var2);
                  if (hasClearBowShot(var1, var0, var39)) {
                     var0.getNavigation().stop();
                     startBowDraw(var0, var3, var2, var39, true, var4);
                     return;
                  }
               }

               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 10L;
                  Vec3 var40 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.55);
                  var0.getNavigation().moveTo(var40.x, var40.y, var40.z, 1.35);
               }

               if (canShootBow(var0, var1)) {
                  if (!isBowStack(var0.getMainHandItem())) {
                     equipBestBow(var0);
                     var3.bowHeldTicks = 0;
                  }
               } else {
                  equipBestMeleeWeapon(var0);
               }

               aimBodyAndHeadAt(var0, var2.position());
            } else {
               var0.getNavigation().stop();
               double var36 = var0.distanceToSqr(var2);
               if (canShootBow(var0, var1)) {
                  if (!isBowStack(var0.getMainHandItem())) {
                     equipBestBow(var0);
                     var3.bowHeldTicks = 0;
                  }

                  if (var4 >= var3.nextBowShotTick && var36 >= 100.0 && var36 <= 2704.0) {
                     Vec3 var15 = predictDragonPosition(var0, var2);
                     if (hasClearBowShot(var1, var0, var15)) {
                        startBowDraw(var0, var3, var2, var15, true, var4);
                        return;
                     }
                  }
               } else {
                  equipBestMeleeWeapon(var0);
               }

               aimBodyAndHeadAt(var0, var2.position());
            }
         } else if (var8 > 13.0) {
            var3.holdingPortalCritStance = false;
            if (!var10.isSitting() && canShootBow(var0, var1)) {
               Vec3 var33 = var2.head.position();
               if (!isBowStack(var0.getMainHandItem())) {
                  equipBestBow(var0);
                  var3.bowHeldTicks = 0;
               }

               if (var3.drawingBow) {
                  if (hasClearBowShot(var1, var0, var33)) {
                     tickActiveBowDraw(var0, var1, var2, var33, var3, var4);
                     return;
                  }

                  cancelBowDraw(var0, var3, var4);
               } else if (var4 >= var3.nextBowShotTick && hasClearBowShot(var1, var0, var33)) {
                  startBowDraw(var0, var3, var2, var33, true, var4);
                  return;
               }
            } else {
               cancelBowDraw(var0, var3, var4);
               equipBestMeleeWeapon(var0);
            }

            if (var4 >= var3.nextNavTick) {
               var3.nextNavTick = var4 + 8L;
               Vec3 var34 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.5);
               var0.getNavigation().moveTo(var34.x, var34.y, var34.z, 1.4);
            }

            aimBodyAndHeadAt(var0, var2.head.position());
         } else {
            cancelBowDraw(var0, var3, var4);
            equipBestMeleeWeapon(var0);
            Vec3 var13 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.45);
            double var14 = Math.hypot(var0.getX() - var13.x, var0.getZ() - var13.z);
            var3.holdingPortalCritStance = var8 <= 3.8;
            if (var3.holdingPortalCritStance) {
               Vec3 var16 = var0.getDeltaMovement();
               double var17 = var0.getX() - var7.x;
               double var19 = var0.getZ() - var7.z;
               double var21 = Math.max(0.1, Math.hypot(var17, var19));
               double var23 = (var16.x * var17 + var16.z * var19) / var21;
               if (var23 > 0.24) {
                  var0.setDeltaMovement(var16.x * 0.2, Math.min(var16.y, 0.42), var16.z * 0.2);
                  var0.hurtMarked = true;
               }
            }

            if (var14 > 1.15) {
               var3.critJumpPending = false;
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 6L;
                  var0.getNavigation().moveTo(var13.x, var13.y, var13.z, 1.38);
               }

               if (var8 <= 6.5) {
                  double var42 = var13.x - var0.getX();
                  double var44 = var13.z - var0.getZ();
                  double var45 = Math.max(0.1, Math.hypot(var42, var44));
                  double var46 = var0.getDeltaMovement().y;
                  if (var0.onGround() && (var0.horizontalCollision || var13.y > var0.getY() + 0.3)) {
                     var46 = 0.43;
                  }

                  var0.setDeltaMovement(var42 / var45 * 0.24, var46, var44 / var45 * 0.24);
                  var0.hurtMarked = true;
               }

               aimBodyAndHeadAt(var0, var2.head.position());
            } else {
               Vec3 var41 = var2.head.position();
               Vec3 var43 = var2.position().add(0.0, 1.8, 0.0);
               double var18 = var0.distanceToSqr(var41);
               double var20 = var0.distanceToSqr(var43);
               double var22 = var0.distanceToSqr(var2);
               boolean var24 = var18 <= 32.0;
               boolean var25 = var20 <= 32.0 || var22 <= 36.0;
               Vec3 var26 = var24 ? var41 : var43;
               var0.getNavigation().stop();
               aimBodyAndHeadAt(var0, var26);
               double var27 = Mth.clamp((var13.x - var0.getX()) * 0.18, -0.14, 0.14);
               double var29 = Mth.clamp((var13.z - var0.getZ()) * 0.18, -0.14, 0.14);
               if (!var24 && !var25) {
                  var3.critJumpPending = false;
                  if (var14 > 0.45) {
                     var0.setDeltaMovement(var27, var0.getDeltaMovement().y, var29);
                     var0.hurtMarked = true;
                  }
               } else {
                  if (var4 >= var3.nextMeleeHitTick) {
                     if (!var3.critJumpPending && var0.onGround()) {
                        var0.setDeltaMovement(var27, 0.42, var29);
                        var0.setOnGround(false);
                        var0.hurtMarked = true;
                        var3.critJumpPending = true;
                        var3.critJumpStartTick = var4;
                        return;
                     }

                     boolean var31 = !var0.onGround() && var0.getDeltaMovement().y < -0.02;
                     boolean var32 = var3.critJumpPending && var4 - var3.critJumpStartTick >= 8L;
                     if (var31 || var32 || !var3.critJumpPending) {
                        var3.critJumpPending = false;
                        var3.nextMeleeHitTick = var4 + 16L;
                        performMeleeCritStrikeOnDragon(var0, var1, var2, var3, var4, var31 || var32, var24);
                     }
                  }
               }
            }
         }
      }
   }

   private static void performMeleeCritStrikeOnDragon(
      BoryaEntity var0, ServerLevel var1, EnderDragon var2, DragonFightHelper.DragonState var3, long var4, boolean var6, boolean var7
   ) {
      equipBestMeleeWeapon(var0);
      ItemStack var8 = var0.getMainHandItem();
      float var9 = computeMeleeDamage(var1, var8, var2);
      float var10 = var6 ? var9 * 1.5F : var9;
      Vec3 var11 = var7 ? var2.head.position() : var2.position().add(0.0, 1.8, 0.0);
      aimBodyAndHeadAt(var0, var11);
      var0.swing(InteractionHand.MAIN_HAND);
      DamageSource var12 = var1.damageSources().mobAttack(var0);
      boolean var13 = var2.hurt(var2.head, var12, var10);
      if (!var13) {
         var2.hurtClient(var12, var10);
      }

      if (!var8.isEmpty() && var8.isDamageableItem()) {
         var8.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
         if (var0.bag() != null) {
            var0.bag().setChanged();
         }
      }

      var1.sendParticles(ParticleTypes.CRIT, var11.x, var11.y + 0.4, var11.z, var6 ? 14 : 7, 0.55, 0.45, 0.55, 0.14);
      var1.playSound(null, var0.blockPosition(), var6 ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.95F, var6 ? 1.05F : 1.0F);
      if (var4 >= var3.nextDragonLineTick && !var0.bubble().говорит()) {
         var3.nextDragonLineTick = var4 + 240L;
         AddonSpeech.speakExact(var0, DRAGON_CRIT_LINES[RNG.nextInt(DRAGON_CRIT_LINES.length)], "злой", 11, null, var11);
      }
   }

   private static void startBowDraw(BoryaEntity var0, DragonFightHelper.DragonState var1, Entity var2, Vec3 var3, boolean var4, long var5) {
      boolean var7 = isBowStack(var0.getMainHandItem());
      if (!var7) {
         if (!equipBestBow(var0)) {
            return;
         }

         var1.bowHeldTicks = 0;
      }

      var0.getNavigation().stop();
      var1.drawingBow = true;
      var1.bowDrawStarted = false;
      var1.bowDrawTicks = 0;
      var1.bowTargetId = var2 != null ? var2.getUUID() : null;
      var1.bowAimPos = var3;
      var1.bowTargetIsDragon = var4;
      aimBodyAndHeadAt(var0, var3);
      if (var1.bowHeldTicks >= 4 && var5 > var1.lastStopUseTick) {
         var0.startUsingItem(InteractionHand.MAIN_HAND);
         var1.bowDrawStarted = true;
      }
   }

   private static void tickActiveBowDraw(BoryaEntity var0, ServerLevel var1, Entity var2, Vec3 var3, DragonFightHelper.DragonState var4, long var5) {
      ItemStack var7 = var0.getMainHandItem();
      if (isBowStack(var7) && canShootBow(var0, var1)) {
         var0.getNavigation().stop();
         var4.bowAimPos = var3;
         aimBodyAndHeadAt(var0, var3);
         if (!var4.bowDrawStarted) {
            if (var4.bowHeldTicks >= 4 && var5 > var4.lastStopUseTick) {
               var0.startUsingItem(InteractionHand.MAIN_HAND);
               var4.bowDrawStarted = true;
               var4.bowDrawTicks = 0;
            }
         } else {
            if (!var0.isUsingItem() || !isBowStack(var0.getUseItem())) {
               if (var5 > var4.lastStopUseTick) {
                  var0.startUsingItem(InteractionHand.MAIN_HAND);
                  if (var4.bowDrawTicks < 8) {
                     var4.bowDrawTicks = 0;
                  }
               }

               var4.bowDrawTicks++;
               if (var4.bowDrawTicks < 28) {
                  return;
               }
            }

            var4.bowDrawTicks++;
            if (var4.bowDrawTicks >= 22 && (var0.getTicksUsingItem() >= 18 || var4.bowDrawTicks >= 28)) {
               var0.stopUsingItem();
               var4.lastStopUseTick = var5;
               var4.drawingBow = false;
               var4.bowDrawStarted = false;
               var4.bowDrawTicks = 0;
               var4.nextBowShotTick = var5 + (var4.bowTargetIsDragon ? 34L : 26L);
               ItemStack var8 = consumeOneArrow(var0, var1, var7);
               if (!var8.isEmpty()) {
                  fireRealBowArrow(var1, var0, var7, var8, var3, var4);
                  if (!var4.bowTargetIsDragon && var2 instanceof EndCrystal var9) {
                     if (var9.getUUID().equals(var4.bowMissCrystalId)) {
                        var4.consecutiveCrystalShots++;
                     } else {
                        var4.bowMissCrystalId = var9.getUUID();
                        var4.consecutiveCrystalShots = 1;
                     }
                  }
               }
            }
         }
      } else {
         cancelBowDraw(var0, var4, var5);
      }
   }

   private static void cancelBowDraw(BoryaEntity var0, DragonFightHelper.DragonState var1, long var2) {
      if (var1.drawingBow) {
         var1.drawingBow = false;
         var1.bowDrawStarted = false;
         var1.bowDrawTicks = 0;
         var1.bowTargetId = null;
         var1.bowAimPos = null;
         if (var0.isUsingItem() && isBowStack(var0.getUseItem())) {
            var0.stopUsingItem();
            var1.lastStopUseTick = var2;
         }
      }
   }

   private static void fireRealBowArrow(ServerLevel var0, BoryaEntity var1, ItemStack var2, ItemStack var3, Vec3 var4, DragonFightHelper.DragonState var5) {
      aimBodyAndHeadAt(var1, var4);
      Vec3 var6 = var1.getEyePosition();
      double var7 = var4.x - var6.x;
      double var9 = var4.y - var6.y;
      double var11 = var4.z - var6.z;
      float var13 = 3.0F;
      double var14 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
      double var16 = var14 / var13;
      double var18 = 0.0265 * var16 * var16;
      double var20 = var9 + var18;
      Object var22;
      if (var3.getItem() instanceof ArrowItem var23) {
         var22 = var23.createArrow(var0, var3, var1, var2);
      } else {
         var22 = new Arrow(var0, var1, var3, var2);
      }

      var22.setOwner(var1);
      var22.setPos(var6.x, var6.y - 0.1, var6.z);
      var22.setCritArrow(true);
      int var25 = getEnchantLevel(var0, var2, Enchantments.POWER);
      if (var25 > 0) {
         var22.setBaseDamage(var22.getBaseDamage() + var25 * 0.5 + 0.5);
      }

      int var26 = getEnchantLevel(var0, var2, Enchantments.FLAME);
      if (var26 > 0) {
         var22.igniteForSeconds(100.0F);
      }

      var22.shoot(var7, var20, var11, var13, 0.55F);
      ((AbstractArrow)var22).pickup = hasInfinity(var0, var2) && var3.is(Items.ARROW) ? Pickup.CREATIVE_ONLY : Pickup.ALLOWED;
      var0.addFreshEntity((Entity)var22);
      if (var2.isDamageableItem()) {
         var2.hurtAndBreak(1, var1, EquipmentSlot.MAINHAND);
         if (var1.bag() != null) {
            var1.bag().setChanged();
         }

         var5.bowHeldTicks = 0;
      }

      var0.playSound(
         null, var1.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (var0.getRandom().nextFloat() * 0.4F + 1.2F) + 0.5F
      );
   }

   private static boolean isBowStack(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && (var0.is(Items.BOW) || var0.getItem() instanceof BowItem);
   }

   private static boolean isArrowStack(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.is(ItemTags.ARROWS);
   }

   private static boolean canShootBow(BoryaEntity var0, ServerLevel var1) {
      return !findBowStack(var0).isEmpty() && !findArrowStack(var0).isEmpty();
   }

   private static ItemStack findBowStack(BoryaEntity var0) {
      if (isBowStack(var0.getMainHandItem())) {
         return var0.getMainHandItem();
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         ItemStack var2 = ItemStack.EMPTY;

         for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (isBowStack(var4) && (var2.isEmpty() || var4.isEnchanted())) {
               var2 = var4;
            }
         }

         if (!var2.isEmpty()) {
            return var2;
         }
      }

      return isBowStack(var0.getOffhandItem()) ? var0.getOffhandItem() : ItemStack.EMPTY;
   }

   private static ItemStack findArrowStack(BoryaEntity var0) {
      if (isArrowStack(var0.getOffhandItem())) {
         return var0.getOffhandItem();
      }

      if (isArrowStack(var0.getMainHandItem())) {
         return var0.getMainHandItem();
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            ItemStack var3 = var1.getItem(var2);
            if (isArrowStack(var3)) {
               return var3;
            }
         }
      }

      return ItemStack.EMPTY;
   }

   private static ItemStack consumeOneArrow(BoryaEntity var0, ServerLevel var1, ItemStack var2) {
      boolean var3 = hasInfinity(var1, var2);
      ItemStack var4 = var0.getOffhandItem();
      if (isArrowStack(var4)) {
         return var3 && var4.is(Items.ARROW) ? new ItemStack(Items.ARROW, 1) : var4.split(1);
      }

      Container var5 = var0.bag();
      if (var5 != null) {
         for (int var6 = 0; var6 < var5.getContainerSize(); var6++) {
            ItemStack var7 = var5.getItem(var6);
            if (isArrowStack(var7)) {
               if (var3 && var7.is(Items.ARROW)) {
                  return new ItemStack(Items.ARROW, 1);
               }

               ItemStack var8 = var7.split(1);
               if (var7.isEmpty()) {
                  var5.setItem(var6, ItemStack.EMPTY);
               }

               var5.setChanged();
               return var8;
            }
         }
      }

      ItemStack var9 = var0.getMainHandItem();
      if (isArrowStack(var9)) {
         return var3 && var9.is(Items.ARROW) ? new ItemStack(Items.ARROW, 1) : var9.split(1);
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static boolean equipBestBow(BoryaEntity var0) {
      if (isBowStack(var0.getMainHandItem())) {
         return true;
      }

      Container var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      int var2 = -1;

      for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (isBowStack(var4) && (var2 < 0 || var4.isEnchanted())) {
            var2 = var3;
         }
      }

      if (var2 >= 0) {
         swapMainWithBagSlot(var0, var1, var2);
         return true;
      } else if (isBowStack(var0.getOffhandItem())) {
         ItemStack var5 = var0.getMainHandItem().copy();
         ItemStack var6 = var0.getOffhandItem().copy();
         var0.setItemInHand(InteractionHand.MAIN_HAND, var6);
         var0.setItemInHand(InteractionHand.OFF_HAND, var5);
         return true;
      } else {
         return false;
      }
   }

   private static void equipBestMeleeWeapon(BoryaEntity var0) {
      ItemStack var1 = var0.getMainHandItem();
      Container var2 = var0.bag();
      if (var2 != null) {
         float var3 = meleeWeaponPreference(var1);
         int var4 = -1;

         for (int var5 = 0; var5 < var2.getContainerSize(); var5++) {
            ItemStack var6 = var2.getItem(var5);
            float var7 = meleeWeaponPreference(var6);
            if (var7 > var3) {
               var3 = var7;
               var4 = var5;
            }
         }

         if (var4 >= 0) {
            swapMainWithBagSlot(var0, var2, var4);
         }
      }
   }

   private static float meleeWeaponPreference(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && CoreBugFixHooks.canBoryaUseMeleeWeapon(var0)) {
         Item var1 = var0.getItem();
         if (var1 instanceof SwordItem) {
            return 100.0F + Снаряжение.силаМеча(var0);
         } else {
            return var1 instanceof AxeItem var2 ? 50.0F + axeBaseDamage(var2) : 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private static float axeBaseDamage(AxeItem var0) {
      Tier var1 = var0.getTier();
      if (var1 == Tiers.NETHERITE) {
         return 10.0F;
      } else {
         return var1 != Tiers.DIAMOND && var1 != Tiers.IRON && var1 != Tiers.STONE ? 7.0F : 9.0F;
      }
   }

   private static float computeMeleeDamage(ServerLevel var0, ItemStack var1, EnderDragon var2) {
      if (var1 != null && !var1.isEmpty()) {
         Item var3 = var1.getItem();
         if (var3 instanceof SwordItem) {
            return Math.max(5.0F, Снаряжение.урон(var1, var2));
         } else if (var3 instanceof AxeItem var4) {
            int var5 = getEnchantLevel(var0, var1, Enchantments.SHARPNESS);
            float var6 = var5 > 0 ? 0.5F * var5 + 0.5F : 0.0F;
            return axeBaseDamage(var4) + var6;
         } else {
            return 3.0F;
         }
      } else {
         return 2.0F;
      }
   }

   private static ItemStack findPickaxe(BoryaEntity var0) {
      if (CoreBugFixHooks.canBoryaUsePickaxe(var0.getMainHandItem())) {
         return var0.getMainHandItem();
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            ItemStack var3 = var1.getItem(var2);
            if (!var3.isEmpty() && CoreBugFixHooks.canBoryaUsePickaxe(var3)) {
               return var3;
            }
         }
      }

      return ItemStack.EMPTY;
   }

   private static void equipPickaxe(BoryaEntity var0) {
      if (!CoreBugFixHooks.canBoryaUsePickaxe(var0.getMainHandItem())) {
         Container var1 = var0.bag();
         if (var1 != null) {
            int var2 = -1;
            float var3 = 0.0F;
            BlockState var4 = Blocks.IRON_BARS.defaultBlockState();

            for (int var5 = 0; var5 < var1.getContainerSize(); var5++) {
               ItemStack var6 = var1.getItem(var5);
               if (!var6.isEmpty() && CoreBugFixHooks.canBoryaUsePickaxe(var6)) {
                  float var7 = var6.getDestroySpeed(var4);
                  if (var7 > var3) {
                     var3 = var7;
                     var2 = var5;
                  }
               }
            }

            if (var2 >= 0) {
               swapMainWithBagSlot(var0, var1, var2);
            }
         }
      }
   }

   private static boolean isCheapBuildingBlock(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.getItem() instanceof BlockItem var1) {
         Block var3 = var1.getBlock();
         return var3 == Blocks.END_STONE
            || var3 == Blocks.COBBLESTONE
            || var3 == Blocks.COBBLED_DEEPSLATE
            || var3 == Blocks.DIRT
            || var3 == Blocks.COARSE_DIRT
            || var3 == Blocks.NETHERRACK
            || var3 == Blocks.STONE
            || var3 == Blocks.ANDESITE
            || var3 == Blocks.DIORITE
            || var3 == Blocks.GRANITE
            || var3 == Blocks.SANDSTONE
            || var3 == Blocks.OAK_PLANKS
            || var3 == Blocks.SPRUCE_PLANKS
            || var3 == Blocks.BIRCH_PLANKS
            || var3 == Blocks.JUNGLE_PLANKS
            || var3 == Blocks.ACACIA_PLANKS
            || var3 == Blocks.DARK_OAK_PLANKS
            || var3 == Blocks.BLACKSTONE
            || var3 == Blocks.BASALT;
      } else {
         return false;
      }
   }

   private static int countBuildingBlocks(BoryaEntity var0) {
      int var1 = 0;
      if (isCheapBuildingBlock(var0.getMainHandItem())) {
         var1 += var0.getMainHandItem().getCount();
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
            ItemStack var4 = var2.getItem(var3);
            if (isCheapBuildingBlock(var4)) {
               var1 += var4.getCount();
            }
         }
      }

      return var1;
   }

   private static void equipBuildingBlock(BoryaEntity var0) {
      if (!isCheapBuildingBlock(var0.getMainHandItem())) {
         Container var1 = var0.bag();
         if (var1 != null) {
            for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
               if (isCheapBuildingBlock(var1.getItem(var2))) {
                  swapMainWithBagSlot(var0, var1, var2);
                  return;
               }
            }
         }
      }
   }

   private static BlockState consumeOneBuildingBlock(BoryaEntity var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (isCheapBuildingBlock(var1) && var1.getItem() instanceof BlockItem var7) {
         BlockState var9 = var7.getBlock().defaultBlockState();
         var1.shrink(1);
         if (var1.isEmpty()) {
            var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         }

         return var9;
      } else {
         Container var2 = var0.bag();
         if (var2 != null) {
            for (int var8 = 0; var8 < var2.getContainerSize(); var8++) {
               ItemStack var4 = var2.getItem(var8);
               if (isCheapBuildingBlock(var4) && var4.getItem() instanceof BlockItem var5) {
                  BlockState var10 = var5.getBlock().defaultBlockState();
                  var4.shrink(1);
                  if (var4.isEmpty()) {
                     var2.setItem(var8, ItemStack.EMPTY);
                  }

                  var2.setChanged();
                  return var10;
               }
            }
         }

         return null;
      }
   }

   private static void swapMainWithBagSlot(BoryaEntity var0, Container var1, int var2) {
      ItemStack var3 = var0.getMainHandItem().copy();
      ItemStack var4 = var1.getItem(var2).copy();
      int var5 = AddonBoryaState.mainBagLimit(var1);
      if (var2 >= var5 && !var3.isEmpty() && !var1.canPlaceItem(var2, var3)) {
         var1.setItem(var2, ItemStack.EMPTY);
         AddonBoryaState.stowOrDrop(var0, var3);
      } else {
         var1.setItem(var2, var3.isEmpty() ? ItemStack.EMPTY : var3);
      }

      var1.setChanged();
      var0.setItemInHand(InteractionHand.MAIN_HAND, var4);
   }

   private static void aimBodyAndHeadAt(BoryaEntity var0, Vec3 var1) {
      PortalAndDimensionHelper.facePointSmoothly(var0, var1);
      Vec3 var2 = var0.getEyePosition();
      double var3 = var1.x - var2.x;
      double var5 = var1.y - var2.y;
      double var7 = var1.z - var2.z;
      double var9 = Math.hypot(var3, var7);
      float var11 = Mth.clamp((float)(-(Mth.atan2(var5, Math.max(0.05, var9)) * (180.0 / Math.PI))), -82.0F, 82.0F);
      var0.setXRot(var11);
      var0.xRotO = var11;
      var0.getLookControl().setLookAt(var1.x, var1.y, var1.z, 70.0F, 70.0F);
      var0.eyes().смотреть(var1, false);
      if (var0.eyes() instanceof EyesPitchAccessor var13) {
         var13.boryaaddon$forceHeadPitch(var11);
      }
   }

   private static Vec3 predictDragonPosition(BoryaEntity var0, EnderDragon var1) {
      Vec3 var2 = var1.position().add(0.0, 1.8, 0.0);
      double var3 = var0.position().distanceTo(var2);
      double var5 = Mth.clamp(var3 / 3.0, 1.0, 14.0);
      return var2.add(var1.getDeltaMovement().scale(var5 * 0.75));
   }

   private static boolean hasClearBowShot(ServerLevel var0, BoryaEntity var1, Vec3 var2) {
      Vec3 var3 = var1.getEyePosition();
      BlockHitResult var4 = var0.clip(new ClipContext(var3, var2, Block.COLLIDER, Fluid.NONE, var1));
      if (var4.getType() != Type.MISS) {
         BlockState var5 = var0.getBlockState(var4.getBlockPos());
         if (var5.is(Blocks.IRON_BARS)) {
            return false;
         }

         if (!var5.is(Blocks.OBSIDIAN) && !var5.is(Blocks.BEDROCK)) {
            if (var4.getLocation().distanceToSqr(var2) > 0.64) {
               return false;
            }
         } else if (var4.getLocation().distanceToSqr(var2) > 0.85) {
            return false;
         }
      }

      if (var2.y <= var3.y + 3.5) {
         Vec3 var9 = var3.add(0.0, -0.2, 0.0);
         Vec3 var6 = var2.add(0.0, -0.3, 0.0);
         BlockHitResult var7 = var0.clip(new ClipContext(var9, var6, Block.COLLIDER, Fluid.NONE, var1));
         if (var7.getType() != Type.MISS) {
            BlockState var8 = var0.getBlockState(var7.getBlockPos());
            if ((var8.is(Blocks.OBSIDIAN) || var8.is(Blocks.BEDROCK) || var8.is(Blocks.IRON_BARS))
               && var7.getLocation().distanceToSqr(var6) > 0.64) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean isCrystalCaged(ServerLevel var0, EndCrystal var1) {
      return findNearestIronBar(var0, var1.blockPosition()) != null;
   }

   private static BlockPos findNearestIronBar(ServerLevel var0, BlockPos var1) {
      BlockPos var2 = null;
      double var3 = Double.MAX_VALUE;

      for (BlockPos var6 : BlockPos.betweenClosed(var1.offset(-2, -1, -2), var1.offset(2, 3, 2))) {
         if (var0.getBlockState(var6).is(Blocks.IRON_BARS)) {
            double var7 = var6.distSqr(var1);
            if (var7 < var3) {
               var3 = var7;
               var2 = var6.immutable();
            }
         }
      }

      return var2;
   }

   private static BlockPos findSingleCageBarToBreak(ServerLevel var0, BoryaEntity var1, EndCrystal var2) {
      BlockPos var3 = var2.blockPosition();
      Vec3 var4 = var1.position();
      int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      BlockPos var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int[] var12 : var5) {
         for (int var13 = 1; var13 <= 2; var13++) {
            for (int var17 : new int[]{0, 1}) {
               BlockPos var18 = var3.offset(var12[0] * var13, var17, var12[1] * var13);
               if (var0.getBlockState(var18).is(Blocks.IRON_BARS)) {
                  double var19 = var4.distanceToSqr(var18.getX() + 0.5, var18.getY() + 0.5, var18.getZ() + 0.5);
                  double var21 = var19 + (var17 == 1 ? 0.6 : 0.0);
                  if (var21 < var7) {
                     var7 = var21;
                     var6 = var18.immutable();
                  }
               }
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      BlockPos var23 = findRayBlockingIronBar(var0, var1, var2.position().add(0.0, 0.75, 0.0));
      return var23 != null ? var23 : findNearestIronBar(var0, var3);
   }

   private static BlockPos findRayBlockingIronBar(ServerLevel var0, BoryaEntity var1, Vec3 var2) {
      BlockHitResult var3 = var0.clip(new ClipContext(var1.getEyePosition(), var2, Block.COLLIDER, Fluid.NONE, var1));
      return var3.getType() == Type.BLOCK && var0.getBlockState(var3.getBlockPos()).is(Blocks.IRON_BARS)
         ? var3.getBlockPos().immutable()
         : null;
   }

   private static BlockPos findTouchingIronBar(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         for (int var2 = 0; var2 <= 1; var2++) {
            for (int var3 = -1; var3 <= 1; var3++) {
               for (int var4 = -1; var4 <= 1; var4++) {
                  if (var3 != 0 || var4 != 0 || var2 != 0) {
                     BlockPos var5 = var1.offset(var3, var2, var4);
                     if (var0.getBlockState(var5).is(Blocks.IRON_BARS)) {
                        return var5.immutable();
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static Vec3 computeFixedTowerLandingSpot(ServerLevel var0, BoryaEntity var1, EndCrystal var2) {
      BlockPos var3 = var2.blockPosition();
      Vec3 var4 = var2.position();
      int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      Vec3 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int[] var12 : var5) {
         for (int var16 : new int[]{2, 3}) {
            BlockPos var17 = new BlockPos(var3.getX() + var12[0] * var16, var3.getY(), var3.getZ() + var12[1] * var16);
            BlockState var18 = var0.getBlockState(var17.below());
            BlockState var19 = var0.getBlockState(var17);
            BlockState var20 = var0.getBlockState(var17.above());
            if (!var18.getCollisionShape(var0, var17.below()).isEmpty()
               && var19.getCollisionShape(var0, var17).isEmpty()
               && var20.getCollisionShape(var0, var17.above()).isEmpty()) {
               double var21 = var1.position().distanceToSqr(var17.getX() + 0.5, var17.getY(), var17.getZ() + 0.5);
               if (var21 < var7) {
                  var7 = var21;
                  var6 = new Vec3(var17.getX() + 0.5, var17.getY() + 0.4, var17.getZ() + 0.5);
               }
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      double var23 = var1.getX() - var4.x;
      double var24 = var1.getZ() - var4.z;
      return Math.abs(var23) >= Math.abs(var24)
         ? new Vec3(var4.x + (var23 >= 0.0 ? 2.2 : -2.2), var4.y + 0.6, var4.z)
         : new Vec3(var4.x, var4.y + 0.6, var4.z + (var24 >= 0.0 ? 2.2 : -2.2));
   }

   private static boolean hasSolidSupportWithin(ServerLevel var0, int var1, int var2, int var3, int var4) {
      for (int var5 = 0; var5 <= var4; var5++) {
         BlockPos var6 = new BlockPos(var1, var2 - 1 - var5, var3);
         BlockState var7 = var0.getBlockState(var6);
         if (!var7.isAir() && !var7.getCollisionShape(var0, var6).isEmpty() && var7.getFluidState().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos findGoodBowVantagePos(ServerLevel var0, BoryaEntity var1, EndCrystal var2) {
      Vec3 var3 = var2.position().add(0.0, 1.15, 0.0);
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;
      double var7 = Math.atan2(var1.getZ() - var3.z, var1.getX() - var3.x);

      for (int var12 : new int[]{22, 30, 16, 38}) {
         for (int var13 = 0; var13 < 12; var13++) {
            double var14 = var7 + var13 * (Math.PI / 6);
            int var16 = Mth.floor(var3.x + Math.cos(var14) * var12);
            int var17 = Mth.floor(var3.z + Math.sin(var14) * var12);
            BlockPos var18 = findSurfaceStandPos(var0, var16, var17, var1.blockPosition().getY());
            if (var18 != null) {
               Vec3 var19 = new Vec3(var18.getX() + 0.5, var18.getY() + 1.5, var18.getZ() + 0.5);
               BlockHitResult var20 = var0.clip(new ClipContext(var19, var3, Block.COLLIDER, Fluid.NONE, var1));
               boolean var21 = var20.getType() == Type.MISS
                  || !var0.getBlockState(var20.getBlockPos()).is(Blocks.IRON_BARS) && var20.getLocation().distanceToSqr(var3) <= 0.64;
               if (var21) {
                  double var22 = var18.distSqr(var1.blockPosition());
                  if (var22 < var5) {
                     var5 = var22;
                     var4 = var18;
                  }
               }
            }
         }

         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   private static BlockPos findPillarClimbBase(ServerLevel var0, BoryaEntity var1, EndCrystal var2) {
      BlockPos var3 = var2.blockPosition();
      double var4 = Math.atan2(var1.getZ() - var3.getZ(), var1.getX() - var3.getX());
      BlockPos var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int var9 = 2; var9 <= 5; var9++) {
         for (int var10 = 0; var10 < 12; var10++) {
            double var11 = var4 + var10 * (Math.PI / 6);
            int var13 = var3.getX() + Mth.floor((float)Math.round(Math.cos(var11) * var9));
            int var14 = var3.getZ() + Mth.floor((float)Math.round(Math.sin(var11) * var9));
            if (!var0.getBlockState(new BlockPos(var13, var3.getY() - 2, var14)).is(Blocks.OBSIDIAN)) {
               BlockPos var15 = findSurfaceStandPos(var0, var13, var14, var1.blockPosition().getY());
               if (var15 != null) {
                  double var16 = var15.distSqr(var1.blockPosition());
                  if (var16 < var7) {
                     var7 = var16;
                     var6 = var15;
                  }
               }
            }
         }

         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   private static BlockPos findNearbyEndStoneToHarvest(ServerLevel var0, BlockPos var1) {
      BlockPos var2 = null;
      double var3 = Double.MAX_VALUE;

      for (BlockPos var6 : BlockPos.betweenClosed(var1.offset(-5, -1, -5), var1.offset(5, 1, 5))) {
         if ((var6.getX() != var1.getX() || var6.getZ() != var1.getZ())
            && var0.getBlockState(var6).is(Blocks.END_STONE)
            && var0.getBlockState(var6.above()).isAir()) {
            double var7 = var6.distSqr(var1);
            if (var7 < var3) {
               var3 = var7;
               var2 = var6.immutable();
            }
         }
      }

      return var2;
   }

   private static BlockPos getEndPortalCenter(ServerLevel var0, DragonFightHelper.DragonState var1) {
      if (var1.portalCenterCache != null) {
         return var1.portalCenterCache;
      }

      for (int var2 = 85; var2 >= 45; var2--) {
         BlockPos var3 = new BlockPos(0, var2, 0);
         if (var0.getBlockState(var3).is(Blocks.BEDROCK)) {
            int var4 = Math.max(55, var2 - 3);
            int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

            for (int var6 = var2 - 1; var6 >= Math.max(45, var2 - 6); var6--) {
               boolean var7 = false;

               for (int[] var11 : var5) {
                  BlockPos var12 = new BlockPos(var11[0], var6, var11[1]);
                  if (var0.getBlockState(var12).is(Blocks.BEDROCK)
                     && var0.getBlockState(var12.above()).getCollisionShape(var0, var12.above()).isEmpty()) {
                     var4 = var6 + 1;
                     var7 = true;
                     break;
                  }
               }

               if (var7) {
                  break;
               }
            }

            var1.portalCenterCache = new BlockPos(0, var4, 0);
            return var1.portalCenterCache;
         }
      }

      BlockPos var13 = findSurfaceStandPos(var0, 0, 0, 64);
      var1.portalCenterCache = var13 != null ? var13 : new BlockPos(0, 64, 0);
      return var1.portalCenterCache;
   }

   private static Vec3 computePortalBasinCritSpot(ServerLevel var0, BoryaEntity var1, EnderDragon var2, BlockPos var3, double var4) {
      double var6 = var3.getX() + 0.5;
      double var8 = var3.getZ() + 0.5;
      int var10 = var3.getY();
      double var11;
      if (var2 != null) {
         Vec3 var13 = var2.head.position();
         double var14 = var6 - var13.x;
         double var16 = var8 - var13.z;
         if (var14 * var14 + var16 * var16 > 0.25) {
            var11 = Math.atan2(var16, var14);
         } else {
            var11 = Math.atan2(var1.getZ() - var8, var1.getX() - var6);
         }
      } else {
         var11 = Math.atan2(var1.getZ() - var8, var1.getX() - var6);
      }

      double[] var32 = new double[]{0.0, 0.55, -0.55, 1.15, -1.15, 1.85, -1.85, Math.PI};
      Vec3 var33 = null;

      for (double var18 : var32) {
         double var20 = var11 + var18;
         double var22 = var6 + Math.cos(var20) * var4;
         double var24 = var8 + Math.sin(var20) * var4;
         int var26 = Mth.floor(var22);
         int var27 = Mth.floor(var24);
         if (var26 != var3.getX() || var27 != var3.getZ()) {
            BlockPos var28 = findBasinFloorPos(var0, var26, var27, var10);
            if (var28 != null) {
               Vec3 var29 = new Vec3(var22, var28.getY(), var24);
               boolean var30 = !var0.getEntitiesOfClass(
                     AreaEffectCloud.class, var1.getBoundingBox().move(var29.subtract(var1.position())).inflate(1.9), Entity::isAlive
                  )
                  .isEmpty();
               boolean var31 = var2 != null && var2.head.position().distanceToSqr(var29.x, var29.y + 1.0, var29.z) < 4.4;
               if (!var30 && !var31) {
                  return var29;
               }

               if (!var30 && var33 == null) {
                  var33 = var29;
               }
            }
         }
      }

      return var33 != null ? var33 : new Vec3(var6 + Math.cos(var11) * var4, var10, var8 + Math.sin(var11) * var4);
   }

   private static BlockPos findBasinFloorPos(ServerLevel var0, int var1, int var2, int var3) {
      for (int var4 = var3 + 2; var4 >= var3 - 2; var4--) {
         BlockPos var5 = new BlockPos(var1, var4, var2);
         BlockState var6 = var0.getBlockState(var5.below());
         if (!var6.isAir() && !var6.getCollisionShape(var0, var5.below()).isEmpty() && var6.getFluidState().isEmpty()) {
            BlockState var7 = var0.getBlockState(var5);
            BlockState var8 = var0.getBlockState(var5.above());
            if (var7.getCollisionShape(var0, var5).isEmpty()
               && var8.getCollisionShape(var0, var5.above()).isEmpty()
               && var7.getFluidState().isEmpty()
               && var8.getFluidState().isEmpty()) {
               return var5;
            }
         }
      }

      return null;
   }

   private static BlockPos findSurfaceStandPos(ServerLevel var0, int var1, int var2, int var3) {
      int var4 = Mth.clamp(var3 + 6, var0.getMinY() + 4, var0.getMaxY() - 3);
      int var5 = Math.max(var0.getMinY() + 2, var3 - 12);

      for (int var6 = var4; var6 >= var5; var6--) {
         BlockPos var7 = new BlockPos(var1, var6, var2);
         BlockState var8 = var0.getBlockState(var7.below());
         if (!var8.isAir() && !var8.getCollisionShape(var0, var7.below()).isEmpty() && var8.getFluidState().isEmpty()) {
            BlockState var9 = var0.getBlockState(var7);
            BlockState var10 = var0.getBlockState(var7.above());
            if (var9.getCollisionShape(var0, var7).isEmpty()
               && var10.getCollisionShape(var0, var7.above()).isEmpty()
               && var9.getFluidState().isEmpty()
               && var10.getFluidState().isEmpty()) {
               return var7;
            }
         }
      }

      return null;
   }

   private static EndCrystal findCrystalById(List<EndCrystal> var0, UUID var1) {
      if (var1 == null) {
         return null;
      }

      for (EndCrystal var3 : var0) {
         if (var3.getUUID().equals(var1) && var3.isAlive()) {
            return var3;
         }
      }

      return null;
   }

   private static boolean hasInfinity(ServerLevel var0, ItemStack var1) {
      return getEnchantLevel(var0, var1, Enchantments.INFINITY) > 0;
   }

   private static int getEnchantLevel(ServerLevel var0, ItemStack var1, ResourceKey<Enchantment> var2) {
      if (var1 != null && !var1.isEmpty()) {
         Optional var3 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(var2);
         return var3.<Integer>map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var1)).orElse(0);
      } else {
         return 0;
      }
   }

   private enum CrystalPlan {
      NONE,
      BOW,
      ELYTRA,
      PILLAR;
   }

   private static final class DragonState {
      boolean sawDragonAlive;
      boolean hadCrystalsAlive;
      boolean announcedAllCrystalsGone;
      boolean manualFocusRequested;
      long manualFocusUntilTick;
      boolean pausedByPlayer;
      boolean controllingActive;
      boolean holdingPortalCritStance;
      UUID currentCrystalId;
      DragonFightHelper.CrystalPlan crystalPlan = DragonFightHelper.CrystalPlan.NONE;
      long planChosenTick;
      long planTimeoutTick;
      int bowBlockedTicks;
      UUID bowMissCrystalId;
      int consecutiveCrystalShots;
      int bowHeldTicks;
      boolean drawingBow;
      boolean bowDrawStarted;
      int bowDrawTicks;
      long lastStopUseTick;
      UUID bowTargetId;
      Vec3 bowAimPos;
      boolean bowTargetIsDragon;
      UUID cageBreachedCrystalId;
      int cageBarsBrokenForCrystal;
      BlockPos cageBreachedBarPos;
      boolean cageRetreatPhase;
      long cageRetreatStartTick;
      boolean placedShieldBlockForCrystal;
      int towerTopTicks;
      BlockPos pillarBasePos;
      int pillarBlocksPlaced;
      int pillarStuckTicks;
      boolean pillarWaitingToPlace;
      long pillarJumpStartTick;
      long nextPillarPlaceTick;
      long nextCageMineTick;
      boolean elytraAssaultActive;
      long elytraAssaultStartTick;
      Vec3 elytraTargetPos;
      boolean elytraLandedOnTower;
      long crystalBlastSafeUntilTick;
      BlockPos portalCenterCache;
      boolean critJumpPending;
      long critJumpStartTick;
      long nextBowShotTick;
      long nextMeleeHitTick;
      long nextDragonLineTick;
      long nextDodgeLineTick;
      long nextNoAmmoWarnTick;
      long nextNavTick;
   }
}
