package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Leashable;

public final class CoopHuntHelper {
   private static final Random RNG = new Random();
   private static final Set<String> FOOD_ANIMALS = Set.of("cow", "pig", "sheep", "chicken", "rabbit", "mooshroom", "goat", "cod", "salmon");
   private static final Map<UUID, CoopHuntHelper.HuntState> STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PLAYER_CLAIMED_MOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POST_HUNT_COOLDOWNS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> SPEECH_COOLDOWNS = new ConcurrentHashMap<>();
   private static final String[] DELIVER_FOOD_LINES = new String[]{
      "Вот, держи добычу — на ужин точно хватит!", "Поймал и принёс! Забирай, напарник!", "Готово, держи свежее мясо!"
   };

   private CoopHuntHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      PLAYER_CLAIMED_MOBS.clear();
      POST_HUNT_COOLDOWNS.clear();
      SPEECH_COOLDOWNS.clear();
   }

   public static boolean isCoopHunting(BoryaEntity var0) {
      return BoryaCombatHelper.isIncapacitated(var0) ? false : STATES.containsKey(var0.getUUID());
   }

   public static boolean isActivelyHunting(BoryaEntity var0) {
      if (BoryaCombatHelper.isUnavailable(var0)) {
         return false;
      }

      CoopHuntHelper.HuntState var1 = STATES.get(var0.getUUID());
      return var1 != null && !var1.delivering;
   }

   public static boolean isCalmlyPausingOrInMelee(BoryaEntity var0, ServerLevel var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.getUUID());
         if (var2 == null) {
            return false;
         } else if (var2.reactionWaitTicks > 0 || var2.lootWaitTicks > 0) {
            return true;
         } else if (!var2.delivering && var2.currentTargetUuid != null) {
            Entity var3 = var1.getEntity(var2.currentTargetUuid);
            return var3 != null && var3.isAlive() && var0.distanceToSqr(var3) <= 12.25;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isHuntingEntity(BoryaEntity var0, Entity var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.getUUID());
         return var2 != null && !var2.delivering && var2.currentTargetUuid != null && var2.currentTargetUuid.equals(var1.getUUID());
      } else {
         return false;
      }
   }

   public static void cancelHunt(BoryaEntity var0) {
      if (var0 != null) {
         CoopHuntHelper.HuntState var1 = STATES.remove(var0.getUUID());
         if (var1 != null) {
            if (var0.level() instanceof ServerLevel var2) {
               finishAndDropLeftovers(var0, var2, var1);
            }

            var0.setSprinting(false);
         }
      }
   }

   public static boolean isPeacefulAssistTarget(LivingEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof Player || var0 instanceof BoryaEntity || var0 instanceof ArmorStand) {
         return false;
      } else {
         return !(var0 instanceof Monster) && !(var0 instanceof Enemy) ? !(var0 instanceof TamableAnimal var1 && var1.isTame()) : false;
      }
   }

   public static Vec3 getActiveHuntTargetVec(BoryaEntity var0, ServerLevel var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.getUUID());
         if (var2 == null || var2.reactionWaitTicks > 0 || var2.lootWaitTicks > 0) {
            return null;
         }

         if (var2.delivering && var2.playerUuid != null) {
            Entity var4 = var1.getEntity(var2.playerUuid);
            return var4 != null && var4.isAlive() ? var4.position() : null;
         }

         if (var2.currentTargetUuid == null) {
            return null;
         }

         Entity var3 = var1.getEntity(var2.currentTargetUuid);
         return var3 != null && var3.isAlive() ? var3.position() : null;
      } else {
         return null;
      }
   }

   public static void onPlayerKilledAnimal(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      onPlayerDamagedPeacefulMob(var0, var1, var2);
   }

   public static void onPlayerDamagedAnimal(ServerLevel var0, ServerPlayer var1, Animal var2) {
      onPlayerDamagedPeacefulMob(var0, var1, var2);
   }

   public static void onPlayerDamagedHostileMob(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      CombatArbiter.playerAssist(var0, var1, var2);
   }

   public static void onPlayerDamagedPeacefulMob(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      if (CoreBugFixHooks.shouldAllowPeacefulHuntNow(var0, var1, var2)) {
         if (var0 != null && var1 != null && var2 != null && !var1.isSpectator()) {
            if (isPeacefulAssistTarget(var2)) {
               if (!isHoldingFarmToolOrFeed(var1)) {
                  long var3 = var0.getGameTime();
                  if (PLAYER_CLAIMED_MOBS.size() > 64) {
                     PLAYER_CLAIMED_MOBS.entrySet().removeIf(var2x -> var2x.getValue() < var3);
                  }

                  PLAYER_CLAIMED_MOBS.put(var2.getUUID(), var3 + 180L);
                  String var5 = entityPath(var2);
                  if (!var5.isEmpty()) {
                     List var6 = var0.getEntitiesOfClass(BoryaEntity.class, var1.getBoundingBox().inflate(26.0), var0x -> !BoryaCombatHelper.isUnavailable(var0x));
                     if (!var6.isEmpty()) {
                        BoryaEntity var7 = (BoryaEntity)var6.get(0);
                        UUID var8 = var7.getUUID();
                        CoopHuntHelper.HuntState var9 = STATES.get(var8);
                        if (var9 == null) {
                           if (var3 >= POST_HUNT_COOLDOWNS.getOrDefault(var8, 0L)) {
                              if (!hasActiveNearbyHostileTarget(var7)
                                 && !var7.isPassenger()
                                 && !BoryaSmartBrain.isExplicitStayMode(var7)
                                 && !BoryaPingHelper.hasActivePingOrder(var7)
                                 && !BoryaSmeltHelper.isSmeltingActive(var7)
                                 && !PortalAndDimensionHelper.isGuidingToPortal(var7)
                                 && !PortalAndDimensionHelper.isEnteringPortal(var7)
                                 && !PiglinBarterHelper.isBarteringActive(var7)
                                 && !DragonFightHelper.isControllingBorya(var7)
                                 && !ElytraFlightHelper.isFlying(var7)) {
                                 LivingEntity var13 = findNextAssistTarget(var0, var7, var1, var5, var2, var3, false);
                                 boolean var11 = var13 != null;
                                 if (var13 == null && var2.isAlive() && var2.getHealth() > 0.05F) {
                                    var13 = var2;
                                    var11 = false;
                                 }

                                 if (var13 != null) {
                                    var7.stop();
                                    PortalAndDimensionHelper.interruptCompetingTasks(var7);
                                    CoopHuntHelper.HuntState var12 = new CoopHuntHelper.HuntState();
                                    var12.playerUuid = var1.getUUID();
                                    var12.currentTargetUuid = var13.getUUID();
                                    var12.speciesPath = var5;
                                    var12.targetedSibling = var11;
                                    var12.reactionWaitTicks = 11 + RNG.nextInt(7);
                                    var12.spokeStart = false;
                                    var12.remainingKills = 4;
                                    var12.attackCd = 8;
                                    var12.untilTick = var3 + 600L;
                                    STATES.put(var8, var12);
                                 }
                              }
                           }
                        } else {
                           var9.playerUuid = var1.getUUID();
                           var9.speciesPath = var5;
                           var9.untilTick = Math.max(var9.untilTick, var3 + 480L);
                           if (var9.delivering || var9.lootWaitTicks > 0 || var2.getUUID().equals(var9.currentTargetUuid)) {
                              LivingEntity var10 = findNextAssistTarget(var0, var7, var1, var5, var2, var3, false);
                              if (var10 != null) {
                                 var9.delivering = false;
                                 var9.lootWaitTicks = 0;
                                 var9.currentTargetUuid = var10.getUUID();
                                 var9.targetedSibling = true;
                                 var9.remainingKills = Math.max(var9.remainingKills, 3);
                                 var9.enteredMelee = false;
                                 var9.attackCd = 8;
                                 var9.lastRepathTick = var3;
                                 var9.lastPathX = var10.getX();
                                 var9.lastPathZ = var10.getZ();
                                 BoryaCombatHelper.ensureMeleeWeaponEquipped(var7);
                                 var7.getNavigation().moveTo(var10, 1.02);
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

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!CoreBugFixHooks.canBoryaFight()) {
         cancelHunt(var0);
      } else if (var0 != null && var1 != null) {
         UUID var4 = var0.getUUID();
         CoopHuntHelper.HuntState var5 = STATES.get(var4);
         if (var5 != null) {
            if (!BoryaCombatHelper.isUnavailable(var0)
               && !(var0.getHealth() <= 8.0F)
               && !hasActiveNearbyHostileTarget(var0)
               && !BoryaPingHelper.hasActivePingOrder(var0)
               && !GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
               && var2 <= var5.untilTick) {
               var0.setSprinting(false);
               ServerPlayer var6 = var5.playerUuid != null && var1.getEntity(var5.playerUuid) instanceof ServerPlayer var7 ? var7 : null;
               if (var5.reactionWaitTicks > 0) {
                  var5.reactionWaitTicks--;
                  Object var29 = var5.currentTargetUuid != null ? var1.getEntity(var5.currentTargetUuid) : var6;
                  if (var29 != null && var29.isAlive()) {
                     BoryaCombatHelper.turnSmoothlyToward(var0, var29.getEyePosition(), 12.0F);
                  }

                  if (var5.reactionWaitTicks == 7 && !var5.spokeStart) {
                     var5.spokeStart = true;
                     BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                     if (var2 >= SPEECH_COOLDOWNS.getOrDefault(var4, 0L)) {
                        SPEECH_COOLDOWNS.put(var4, var2 + 220L);
                        String var31 = pickStartHuntLine(var5.speciesPath, var5.targetedSibling);
                        Vec3 var35 = var29 != null && var29.isAlive() ? var29.getEyePosition() : (var6 != null ? var6.getEyePosition() : null);
                        AddonSpeech.speakExact(var0, var31, "радость", 17, null, var35);
                     }
                  }

                  if (var5.reactionWaitTicks == 0) {
                     BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                     Entity var32 = var5.currentTargetUuid != null ? var1.getEntity(var5.currentTargetUuid) : null;
                     if (var32 != null && var32.isAlive()) {
                        var5.lastRepathTick = var2;
                        var5.lastPathX = var32.getX();
                        var5.lastPathZ = var32.getZ();
                        var0.getNavigation().moveTo(var32, 1.02);
                     }
                  }
               } else if (var5.delivering) {
                  if (var6 != null && var6.isAlive() && !(var0.distanceToSqr(var6) > 1296.0)) {
                     double var28 = var0.distanceToSqr(var6);
                     if (var28 <= 16.0) {
                        BoryaCombatHelper.turnSmoothlyToward(var0, var6.getEyePosition(), 12.0F);
                     }

                     if (var28 <= 9.0) {
                        var0.stop();
                        var0.getNavigation().stop();
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);

                        for (ItemStack var36 : var5.collectedFood) {
                           if (!var36.isEmpty()) {
                              tossStackToPlayer(var0, var1, var6, var36.copy());
                           }
                        }

                        var5.collectedFood.clear();
                        var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
                        AddonSpeech.speakExact(var0, DELIVER_FOOD_LINES[RNG.nextInt(DELIVER_FOOD_LINES.length)], "радость", 9, null, var6.getEyePosition());
                        STATES.remove(var4);
                        POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                     } else {
                        if (var0.getNavigation().isDone() || var2 - var5.lastRepathTick >= 16L) {
                           var5.lastRepathTick = var2;
                           var0.getNavigation().moveTo(var6, 1.0);
                        }
                     }
                  } else {
                     finishAndDropLeftovers(var0, var1, var5);
                     STATES.remove(var4);
                     POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                  }
               } else if (var5.lootWaitTicks > 0) {
                  var5.lootWaitTicks--;
                  collectNearbyFoodDrops(var0, var1, var5);
                  if (var5.lootWaitTicks <= 0) {
                     var5.remainingKills--;
                     if (var5.remainingKills > 0 && var5.speciesPath != null && !var5.speciesPath.isEmpty()) {
                        LivingEntity var27 = findNextAssistTarget(var1, var0, var6, var5.speciesPath, null, var2, false);
                        if (var27 != null) {
                           var5.currentTargetUuid = var27.getUUID();
                           var5.targetedSibling = true;
                           var5.enteredMelee = false;
                           var5.attackCd = 8;
                           var5.untilTick = var2 + 380L;
                           var5.lastRepathTick = var2;
                           var5.lastPathX = var27.getX();
                           var5.lastPathZ = var27.getZ();
                           BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                           var0.getNavigation().moveTo(var27, 1.02);
                           return;
                        }
                     }

                     if (!var5.collectedFood.isEmpty()) {
                        var5.delivering = true;
                        var5.untilTick = var2 + 260L;
                        var5.lastRepathTick = 0L;
                     } else {
                        STATES.remove(var4);
                        POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                     }
                  }
               } else {
                  BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                  Entity var26 = var5.currentTargetUuid != null ? var1.getEntity(var5.currentTargetUuid) : null;
                  boolean var30 = var26 instanceof LivingEntity var9 && var9.isAlive() && isPeacefulAssistTarget(var9);
                  if (!var30) {
                     var0.getNavigation().stop();
                     collectNearbyFoodDrops(var0, var1, var5);
                     var5.lootWaitTicks = 12 + RNG.nextInt(7);
                  } else {
                     LivingEntity var33 = (LivingEntity)var26;
                     double var10 = var0.distanceToSqr(var33);
                     double var12 = 2.45 + var33.getBbWidth() * 0.45;
                     double var14 = Math.max(1.9, var12 - 0.35);
                     double var16 = var12 + 0.45;
                     double var18 = Math.abs(var0.getY() - var33.getY());
                     double var20 = Math.max(2.4, var33.getBbHeight() + 1.0);
                     if (var10 <= 25.0) {
                        BoryaCombatHelper.turnSmoothlyToward(var0, var33.getEyePosition(), 15.0F);
                     }

                     if (var5.attackCd > 0) {
                        var5.attackCd--;
                     }

                     if (var10 <= var12 * var12 && var18 <= var20) {
                        if (!var5.enteredMelee) {
                           var5.enteredMelee = true;
                           var5.attackCd = Math.max(var5.attackCd, 6 + RNG.nextInt(4));
                        }

                        if (var10 <= var14 * var14) {
                           var0.getNavigation().stop();
                        }

                        if (var5.attackCd <= 0 && BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var33, 44.0F)) {
                           var5.attackCd = BoryaCombatHelper.getMeleeCooldownTicks(var0);
                           var5.untilTick = Math.max(var5.untilTick, var2 + 260L);
                        }
                     } else {
                        if (var10 > var16 * var16) {
                           var5.enteredMelee = false;
                        }

                        double var22 = (var33.getX() - var5.lastPathX) * (var33.getX() - var5.lastPathX)
                           + (var33.getZ() - var5.lastPathZ) * (var33.getZ() - var5.lastPathZ);
                        if (var0.getNavigation().isDone() || var22 >= 3.24 || var2 - var5.lastRepathTick >= 14L) {
                           var5.lastRepathTick = var2;
                           var5.lastPathX = var33.getX();
                           var5.lastPathZ = var33.getZ();
                           double var24 = var10 > 20.25 ? 1.08 : 1.0;
                           var0.getNavigation().moveTo(var33, var24);
                        }
                     }
                  }
               }
            } else {
               finishAndDropLeftovers(var0, var1, var5);
               STATES.remove(var4);
               POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
               var0.setSprinting(false);
               var0.getNavigation().stop();
            }
         }
      }
   }

   private static LivingEntity findNextAssistTarget(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, String var3, LivingEntity var4, long var5, boolean var7) {
      Object var8 = var2 != null && var2.isAlive() ? var2 : var1;
      LivingEntity var9 = findClosestMatch(
         var0,
         var1,
         (Entity)var8,
         26.0,
         var4x -> var4x != var4
            && var4x.isAlive()
            && !isClaimedByPlayer(var4x.getUUID(), var5)
            && var3.equals(entityPath(var4x))
            && isPeacefulAssistTarget(var4x)
            && isSafeSecondaryPrey(var4x)
      );
      if (var9 != null) {
         return var9;
      } else {
         var9 = findClosestMatch(
            var0,
            var1,
            (Entity)var8,
            26.0,
            var2x -> var2x != var4 && var2x.isAlive() && var3.equals(entityPath(var2x)) && isPeacefulAssistTarget(var2x) && isSafeSecondaryPrey(var2x)
         );
         if (var9 != null || var7) {
            return var9;
         } else {
            return FOOD_ANIMALS.contains(var3)
               ? findClosestMatch(
                  var0,
                  var1,
                  (Entity)var8,
                  20.0,
                  var3x -> var3x != var4
                     && var3x.isAlive()
                     && !isClaimedByPlayer(var3x.getUUID(), var5)
                     && FOOD_ANIMALS.contains(entityPath(var3x))
                     && isPeacefulAssistTarget(var3x)
                     && isSafeSecondaryPrey(var3x)
               )
               : null;
         }
      }
   }

   private static LivingEntity findClosestMatch(ServerLevel var0, BoryaEntity var1, Entity var2, double var3, Predicate<LivingEntity> var5) {
      List var6 = var0.getEntitiesOfClass(LivingEntity.class, var2.getBoundingBox().inflate(var3), var5);
      LivingEntity var7 = null;
      double var8 = Double.MAX_VALUE;

      for (LivingEntity var11 : var6) {
         double var12 = var1.distanceToSqr(var11);
         if (var12 < var8) {
            var8 = var12;
            var7 = var11;
         }
      }

      return var7;
   }

   private static boolean isClaimedByPlayer(UUID var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = PLAYER_CLAIMED_MOBS.get(var0);
      return var3 != null && var3 >= var1;
   }

   private static String pickStartHuntLine(String var0, boolean var1) {
      if (!var1) {
         return "Вижу цель! Сейчас помогу добить!";
      } else if ("pig".equals(var0)) {
         return "О, свинок на еду добываем? Ты бей эту, а я помогу с остальными!";
      } else if ("cow".equals(var0) || "mooshroom".equals(var0)) {
         return "Вижу, на коров охотишься! Займусь соседними — вдвоём быстрее!";
      } else if ("sheep".equals(var0)) {
         return "Овечек добываем? Я помогу с остальными рядом!";
      } else if ("chicken".equals(var0)) {
         return "О, курочек ловим? Помогу тебе с остальными!";
      } else if ("rabbit".equals(var0)) {
         return "Шустрые кролики! Я возьму на себя соседних!";
      } else {
         return FOOD_ANIMALS.contains(var0)
            ? "О, добываем еду? Я помогу разобраться с остальными такими же!"
            : "Понял, я помогу тебе разобраться с остальными такими же!";
      }
   }

   private static boolean hasActiveNearbyHostileTarget(BoryaEntity var0) {
      LivingEntity var1 = var0.getTarget();
      return (var1 instanceof Monster || var1 instanceof Enemy) && var1.isAlive() && var0.distanceToSqr(var1) <= 100.0;
   }

   public static void tossStackToPlayer(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, ItemStack var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.isEmpty()) {
         Vec3 var4 = var0.getEyePosition().add(0.0, -0.25, 0.0);
         Vec3 var5 = var2.position().add(0.0, 0.9, 0.0);
         Vec3 var6 = var5.subtract(var4);
         double var7 = Math.max(0.2, var6.length());
         double var9 = Math.min(0.32, 0.14 + var7 * 0.06);
         Vec3 var11 = new Vec3(var6.x / var7 * var9, 0.18, var6.z / var7 * var9);
         ItemEntity var12 = new ItemEntity(var1, var4.x, var4.y, var4.z, var3);
         var12.setDeltaMovement(var11);
         var12.setPickUpDelay(4);
         var1.addFreshEntity(var12);
      }
   }

   private static void collectNearbyFoodDrops(BoryaEntity var0, ServerLevel var1, CoopHuntHelper.HuntState var2) {
      for (ItemEntity var5 : var1.getEntitiesOfClass(
         ItemEntity.class, var0.getBoundingBox().inflate(5.0), var0x -> var0x.isAlive() && !var0x.getItem().isEmpty()
      )) {
         ItemStack var6 = var5.getItem();
         String var7 = BuiltInRegistries.ITEM.getKey(var6.getItem()).getPath().toLowerCase(Locale.ROOT);
         boolean var8 = var6.get(DataComponents.FOOD) != null
            || var7.contains("beef")
            || var7.contains("porkchop")
            || var7.contains("mutton")
            || var7.contains("chicken")
            || var7.contains("rabbit")
            || var7.equals("leather")
            || var7.contains("wool")
            || var7.equals("feather")
            || var7.equals("ink_sac");
         if (var8) {
            var2.collectedFood.add(var6.copy());
            var5.discard();
         }
      }
   }

   private static void finishAndDropLeftovers(BoryaEntity var0, ServerLevel var1, CoopHuntHelper.HuntState var2) {
      for (ItemStack var4 : var2.collectedFood) {
         if (!var4.isEmpty()) {
            AddonBoryaState.stowOrDrop(var0, var4);
         }
      }

      var2.collectedFood.clear();
   }

   private static boolean isSafeSecondaryPrey(LivingEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof AgeableMob var1 && var1.isBaby()) {
         return false;
      } else if (var0 instanceof TamableAnimal var2 && var2.isTame()) {
         return false;
      } else {
         return var0.hasCustomName() ? false : !(var0 instanceof Leashable var3 && var3.isLeashed());
      }
   }

   private static boolean isHoldingFarmToolOrFeed(ServerPlayer var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (var1.isEmpty()) {
         return false;
      } else if (!var1.is(Items.SHEARS) && !var1.is(Items.BUCKET)) {
         String var2 = BuiltInRegistries.ITEM.getKey(var1.getItem()).getPath().toLowerCase(Locale.ROOT);
         return var2.equals("lead")
            || var2.equals("wheat")
            || var2.equals("carrot")
            || var2.equals("potato")
            || var2.equals("beetroot")
            || var2.contains("seeds");
      } else {
         return true;
      }
   }

   private static String entityPath(Entity var0) {
      try {
         return BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType()).getPath().toLowerCase(Locale.ROOT);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static final class HuntState {
      UUID playerUuid;
      UUID currentTargetUuid;
      String speciesPath;
      boolean targetedSibling;
      int reactionWaitTicks;
      boolean spokeStart;
      int remainingKills;
      int attackCd;
      boolean enteredMelee;
      int lootWaitTicks;
      boolean delivering;
      long lastRepathTick;
      double lastPathX;
      double lastPathZ;
      final List<ItemStack> collectedFood = new ArrayList<>();
      long untilTick;
   }
}
