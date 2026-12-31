package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Leashable;
import net.minecraft.core.BlockPos.MutableBlockPos;

public final class BoryaFoodForageHelper {
   private static final Map<UUID, BoryaFoodForageHelper.ForageJob> JOBS = new ConcurrentHashMap<>();
   private static final long MAX_JOB_TICKS = 1800L;

   private BoryaFoodForageHelper() {
   }

   private static void stopMovement(BoryaEntity var0) {
      if (var0 != null) {
         try {
            var0.stop();
         } catch (Throwable var2) {
         }

         var0.getNavigation().stop();
      }
   }

   private static void gather$move(BoryaEntity var0, BlockPos var1, Entity var2, double var3) {
      if (var0 != null) {
         BlockPos var5 = var1 != null ? var1 : (var2 != null ? var2.blockPosition() : null);
         if (var5 != null) {
            boolean var6 = var2 != null && var0.distanceToSqr(var2) <= 20.25;
            boolean var7 = !var6 && var0.sendTo(var5);
            if (!var7) {
               if (var2 != null) {
                  var0.getNavigation().moveTo(var2, var3);
               } else {
                  var0.getNavigation().moveTo(var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5, var3);
               }
            }
         }
      }
   }

   public static void clearAll() {
      JOBS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && JOBS.containsKey(var0.getUUID());
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null && JOBS.remove(var0.getUUID()) != null) {
         stopMovement(var0);
      }
   }

   public static boolean startFoodForage(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null && !BoryaCombatHelper.isUnavailable(var0)) {
         if (var3 && var0.bag() != null) {
            ItemStack var4 = takeBestFoodFromBag(var0.bag(), 3, true);
            if (!var4.isEmpty()) {
               tossFoodToPlayer(var1, var0, var2, var4);
               AddonSpeech.speakExact(var0, "Вот, у меня как раз есть вкусняшка! Держи, подкрепись!", "радость", 9, null, var2.getEyePosition());
               return true;
            }
         }

         ItemEntity var12 = findNearestFoodDrop(var1, var0, 24.0);
         BlockPos var5 = var12 != null ? null : findNearestRipeBerryBush(var1, var0, 22);
         Animal var6 = var12 == null && var5 == null ? findNearestWildFoodAnimal(var1, var0, 36.0) : null;
         if (var12 == null && var5 == null && var6 == null) {
            if (var0.bag() != null) {
               ItemStack var13 = takeBestFoodFromBag(var0.bag(), 3, false);
               if (!var13.isEmpty()) {
                  tossFoodToPlayer(var1, var0, var2, var13);
                  AddonSpeech.speakExact(var0, "Вокруг живности не видно, но держи то, что у меня в мешке было!", "спокойно", 9, null, var2.getEyePosition());
                  return true;
               }
            }

            AddonSpeech.speakExact(
               var0,
               "Осмотрелся вокруг — ни животных, ни ягод рядом не видно! Пройдёмся подальше, и я сразу добуду еды!",
               "вопрос",
               8,
               null,
               var2.getEyePosition()
            );
            return true;
         } else {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            AddonBoryaState.stopOrder(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            var0.flip("ходить за мной", false);

            try {
               if (var0.tasks() != null && var0.tasks().current() != null) {
                  var0.tasks().прервать(var0, "добыть еды");
               }
            } catch (Throwable var11) {
            }

            long var7 = var1.getGameTime();
            BoryaFoodForageHelper.ForageJob var9 = new BoryaFoodForageHelper.ForageJob(var2.getUUID(), var7);
            var9.targetBerryPos = var5;
            if (var6 != null) {
               var9.targetAnimalUuid = var6.getUUID();
            }

            var9.lastMoveTick = var7;
            JOBS.put(var0.getUUID(), var9);
            String var10;
            if (var5 != null) {
               var10 = "Понял! Вижу рядом спелые ягоды — сейчас наберу и принесу тебе!";
               moveToward(var0, var5, null, 1.24);
            } else if (var6 != null) {
               var10 = "Есть! Вижу дичь неподалёку — сбегаю добуду свежей еды и принесу!";
               moveToward(var0, var6.blockPosition(), var6, 1.28);
            } else {
               var10 = "Уже бегу! Соберу еду рядом и сразу принесу тебе!";
               moveToward(var0, var12.blockPosition(), var12, 1.25);
            }

            AddonSpeech.speakExact(var0, var10, "радость", 17, null, var2.getEyePosition());
            return true;
         }
      } else {
         return false;
      }
   }

   private static void gather$step(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaFoodForageHelper.ForageJob var2 = JOBS.get(var0.getUUID());
         if (var2 != null) {
            long var3 = var1.getGameTime();
            if (BoryaCombatHelper.isUnavailable(var0) || var0.isPassenger() || var0.isSleeping() || var3 - var2.startTick > 1800L) {
               JOBS.remove(var0.getUUID());
            } else if (var3 % 4L == 0L || var2.phase == BoryaFoodForageHelper.Phase.FORAGE) {
               ServerPlayer var5 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var2.playerUuid) : null;
               if (var5 == null || !var5.isAlive() || var5.level() != var1) {
                  JOBS.remove(var0.getUUID());
               } else if (var0.getTarget() == null || !var0.getTarget().isAlive() || var0.getTarget() instanceof Animal) {
                  if (var2.phase == BoryaFoodForageHelper.Phase.DELIVER) {
                     tickDeliver(var0, var1, var5, var2, var3);
                  } else if (var0.distanceToSqr(var5) > 1936.0) {
                     if (var2.gatheredItems > 0) {
                        var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                        tickDeliver(var0, var1, var5, var2, var3);
                     } else {
                        moveToward(var0, var5.blockPosition(), var5, 1.26);
                        cancel(var0);
                     }
                  } else if (var2.phase == BoryaFoodForageHelper.Phase.COLLECT_LOOT) {
                     ItemEntity var14 = findNearestFoodDrop(var1, var0, 14.0);
                     if (var14 != null) {
                        double var16 = var0.distanceToSqr(var14);
                        if (var16 <= 4.5) {
                           ItemStack var19 = var14.getItem().copy();
                           int var20 = var19.getCount();
                           ItemStack var21 = gather$stow(var0, var19);
                           int var22 = var20 - var21.getCount();
                           if (var22 <= 0) {
                              var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                              return;
                           }

                           var2.gatheredItems += var22;
                           if (var21.isEmpty()) {
                              var14.discard();
                           } else {
                              var14.setItem(var21);
                           }

                           var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
                        } else if (var3 - var2.lastMoveTick >= 12L) {
                           var2.lastMoveTick = var3;
                           moveToward(var0, var14.blockPosition(), var14, 1.25);
                        }
                     } else {
                        if (var3 >= var2.collectUntilTick || var2.gatheredItems >= var2.targetCount) {
                           var2.phase = var2.gatheredItems > 0 ? BoryaFoodForageHelper.Phase.DELIVER : BoryaFoodForageHelper.Phase.FORAGE;
                        }
                     }
                  } else if (var2.gatheredItems >= var2.targetCount) {
                     var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                  } else {
                     ItemEntity var6 = findNearestFoodDrop(var1, var0, 14.0);
                     if (var6 != null) {
                        var2.phase = BoryaFoodForageHelper.Phase.COLLECT_LOOT;
                        var2.collectUntilTick = var3 + 50L;
                        var2.lastMoveTick = var3;
                        moveToward(var0, var6.blockPosition(), var6, 1.25);
                     } else {
                        if (var2.targetBerryPos != null) {
                           if (GatherBoundary.ready(var1, var2.targetBerryPos) && isRipeBerryBush(var1.getBlockState(var2.targetBerryPos))) {
                              double var15 = var0.distanceToSqr(Vec3.atCenterOf(var2.targetBerryPos));
                              if (var15 <= 7.5) {
                                 BlockState var18 = var1.getBlockState(var2.targetBerryPos);
                                 int var10 = (Integer)var18.getValue(SweetBerryBushBlock.AGE);
                                 int var11 = (var10 >= 3 ? 2 : 1) + var1.getRandom().nextInt(2);
                                 if (!var1.setBlock(var2.targetBerryPos, (BlockState)var18.setValue(SweetBerryBushBlock.AGE, 1), 2)) {
                                    gather$return(var0, var2, var3);
                                    return;
                                 }

                                 var1.playSound(null, var2.targetBerryPos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9F, 1.0F);
                                 var0.swing(InteractionHand.MAIN_HAND);
                                 ItemStack var12 = new ItemStack(Items.SWEET_BERRIES, var11);
                                 ItemStack var13 = gather$stow(var0, var12);
                                 var2.gatheredItems = var2.gatheredItems + (var11 - var13.getCount());
                                 var2.targetBerryPos = null;
                                 var2.lastProgressDistSq = Double.MAX_VALUE;
                                 var2.lastProgressTick = var3;
                                 if (var2.gatheredItems >= var2.targetCount) {
                                    var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                                 } else {
                                    var2.targetBerryPos = findNearestRipeBerryBush(var1, var0, 18);
                                 }

                                 return;
                              }

                              if (var15 + 0.5 < var2.lastProgressDistSq) {
                                 var2.lastProgressDistSq = var15;
                                 var2.lastProgressTick = var3;
                              } else if (var3 - var2.lastProgressTick >= 120L) {
                                 var2.targetBerryPos = null;
                                 var2.lastProgressDistSq = Double.MAX_VALUE;
                                 var2.lastProgressTick = var3;
                                 stopMovement(var0);
                                 return;
                              }

                              if (var3 - var2.lastMoveTick >= 12L) {
                                 var2.lastMoveTick = var3;
                                 moveToward(var0, var2.targetBerryPos, null, 1.24);
                              }

                              return;
                           }

                           var2.targetBerryPos = null;
                           var2.lastProgressDistSq = Double.MAX_VALUE;
                           var2.lastProgressTick = var3;
                        }

                        Animal var7 = null;
                        if (var2.targetAnimalUuid != null
                           && var1.getEntity(var2.targetAnimalUuid) instanceof Animal var8
                           && isValidWildPrey(var1, var0, var8)) {
                           var7 = var8;
                        }

                        if (var7 == null) {
                           if (var3 % 16L != 0L) {
                              return;
                           }

                           var2.targetBerryPos = findNearestRipeBerryBush(var1, var0, 18);
                           var2.lastProgressDistSq = Double.MAX_VALUE;
                           var2.lastProgressTick = var3;
                           if (var2.targetBerryPos != null) {
                              return;
                           }

                           var7 = findNearestWildFoodAnimal(var1, var0, 34.0);
                           if (var7 == null) {
                              if (var2.gatheredItems > 0) {
                                 var2.phase = BoryaFoodForageHelper.Phase.DELIVER;
                              } else {
                                 stopMovement(var0);
                                 AddonSpeech.speakExact(var0, "Дальше еды поблизости не нашёл — возвращаюсь к тебе!", "спокойно", 12, null, var5.getEyePosition());
                                 var0.getUUID();
                                 gather$return(var0, var2, var3);
                              }

                              return;
                           }

                           var2.targetAnimalUuid = var7.getUUID();
                        }

                        double var17 = var0.distanceToSqr(var7);
                        BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                        BoryaCombatHelper.turnSmoothlyToward(var0, var7.getEyePosition(), 30.0F);
                        if (var17 > 6.25) {
                           if (var17 + 0.5 < var2.lastProgressDistSq) {
                              var2.lastProgressDistSq = var17;
                              var2.lastProgressTick = var3;
                           } else if (var3 - var2.lastProgressTick >= 120L) {
                              var2.targetAnimalUuid = null;
                              var2.lastProgressDistSq = Double.MAX_VALUE;
                              var2.lastProgressTick = var3;
                              stopMovement(var0);
                              return;
                           }

                           if (var3 - var2.lastMoveTick >= 12L) {
                              var2.lastMoveTick = var3;
                              moveToward(var0, var7.blockPosition(), var7, 1.28);
                           }
                        } else if (var3 >= var2.nextActionTick) {
                           var2.lastProgressDistSq = var17;
                           var2.lastProgressTick = var3;
                           var2.nextActionTick = var3 + Math.max(10L, BoryaCombatHelper.getMeleeCooldownTicks(var0));
                           BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var7, 35.0F);
                           if (!var7.isAlive() || var7.isRemoved()) {
                              var2.targetAnimalUuid = null;
                              var2.lastProgressDistSq = Double.MAX_VALUE;
                              var2.lastProgressTick = var3;
                              var2.phase = BoryaFoodForageHelper.Phase.COLLECT_LOOT;
                              var2.collectUntilTick = var3 + 55L;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isFoodDrop(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return BoryaCookingHelper.isDangerousRawOrBadFood(var0) ? false : var0.has(DataComponents.FOOD);
      }
   }

   private static ItemEntity findNearestFoodDrop(ServerLevel var0, BoryaEntity var1, double var2) {
      List var4 = var0.getEntitiesOfClass(
         ItemEntity.class,
         var1.getBoundingBox().inflate(var2, 6.0, var2),
         var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved() && isFoodDrop(var0x.getItem())
      );
      ItemEntity var5 = null;
      double var6 = Double.MAX_VALUE;

      for (ItemEntity var9 : var4) {
         if (GatherBoundary.ready(var0, var9.blockPosition())) {
            double var10 = var1.distanceToSqr(var9);
            if (var10 < var6 && var10 <= 1600.0) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static boolean isRipeBerryBush(BlockState var0) {
      return var0 != null
         && var0.is(Blocks.SWEET_BERRY_BUSH)
         && var0.hasProperty(SweetBerryBushBlock.AGE)
         && (Integer)var0.getValue(SweetBerryBushBlock.AGE) >= 2;
   }

   private static BlockPos findNearestRipeBerryBush(ServerLevel var0, BoryaEntity var1, int var2) {
      BlockPos var3 = var1.blockPosition();
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;
      MutableBlockPos var7 = new MutableBlockPos();

      for (int var8 = -var2; var8 <= var2; var8 += 2) {
         for (int var9 = -var2; var9 <= var2; var9 += 2) {
            for (int var10 = -2; var10 <= 3; var10++) {
               var7.set(var3.getX() + var8, var3.getY() + var10, var3.getZ() + var9);
               if (GatherBoundary.ready(var0, var7) && isRipeBerryBush(var0.getBlockState(var7))) {
                  double var11 = var3.distSqr(var7);
                  if (var11 < var5) {
                     var5 = var11;
                     var4 = var7.immutable();
                  }
               }
            }
         }
      }

      return var4;
   }

   private static boolean isValidWildPrey(ServerLevel var0, BoryaEntity var1, Animal var2) {
      if (var2 != null && var2.isAlive() && !var2.isRemoved() && !var2.isBaby() && !var2.hasCustomName()) {
         if (var2 instanceof Leashable) {
            Animal var3 = var2;
            if (var3.isLeashed()) {
               return false;
            }
         }

         if (!(var2 instanceof Sheep)
            && !(var2 instanceof Pig)
            && !(var2 instanceof AbstractCow)
            && !(var2 instanceof Chicken)
            && !(var2 instanceof Rabbit)) {
            return false;
         }

         BlockPos var8 = var2.blockPosition();
         if (TargetedMineLogic.isNearHome(var1, var8)) {
            return false;
         }

         MutableBlockPos var4 = new MutableBlockPos();
         int var5 = 0;

         for (byte var6 = -3; var6 <= 3; var6 += 3) {
            for (byte var7 = -3; var7 <= 3; var7 += 3) {
               var4.set(var8.getX() + var6, var8.getY(), var8.getZ() + var7);
               if (GatherBoundary.ready(var0, var4) && var0.getBlockState(var4).is(BlockTags.FENCES)) {
                  if (++var5 >= 2) {
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static Animal findNearestWildFoodAnimal(ServerLevel var0, BoryaEntity var1, double var2) {
      List var4 = var0.getEntitiesOfClass(Animal.class, var1.getBoundingBox().inflate(var2, 8.0, var2), var2x -> isValidWildPrey(var0, var1, var2x));
      Animal var5 = null;
      double var6 = Double.MAX_VALUE;

      for (Animal var9 : var4) {
         if (GatherBoundary.ready(var0, var9.blockPosition())) {
            double var10 = var1.distanceToSqr(var9);
            if (var10 < var6 && var10 <= 1600.0) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static ItemStack takeBestFoodFromBag(Container var0, int var1, boolean var2) {
      int var3 = -1;
      int var4 = -1;

      for (int var5 = 0; var5 < var0.getContainerSize(); var5++) {
         ItemStack var6 = var0.getItem(var5);
         if (!var6.isEmpty() && isFoodDrop(var6)) {
            boolean var7 = BoryaCookingHelper.isReadyToEatFood(var6);
            if (!var2 || var7) {
               int var8 = (var7 ? 100 : 10) + (BoryaCookingHelper.isCookedOutput(var6) ? 50 : 0);
               if (var8 > var4) {
                  var4 = var8;
                  var3 = var5;
               }
            }
         }
      }

      if (var3 < 0) {
         return ItemStack.EMPTY;
      }

      ItemStack var9 = var0.getItem(var3);
      ItemStack var10 = var9.split(Math.min(var1, var9.getCount()));
      if (var9.isEmpty()) {
         var0.setItem(var3, ItemStack.EMPTY);
      }

      var0.setChanged();
      return var10;
   }

   private static void tossFoodToPlayer(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, ItemStack var3) {
      Vec3 var4 = var1.getEyePosition().add(0.0, -0.15, 0.0);
      Vec3 var5 = var2.getEyePosition().subtract(var4);
      double var6 = Math.max(0.25, Math.hypot(var5.x, var5.z));
      ItemEntity var8 = new ItemEntity(var0, var4.x, var4.y, var4.z, var3);
      var8.setPickUpDelay(6);
      var8.setThrower(var1);
      double var9 = Math.min(0.42, var6 * 0.08 + 0.16);
      var8.setDeltaMovement(var5.x / var6 * var9, 0.22, var5.z / var6 * var9);
      GatherBoundary.spawnOrKeep(var0, var8, var1);
      var1.swing(InteractionHand.MAIN_HAND);
      var0.playSound(null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.15F);
   }

   private static void gather$return(BoryaEntity b, BoryaFoodForageHelper.ForageJob f, long now) {
      if (f.phase != BoryaFoodForageHelper.Phase.DELIVER) {
         stopMovement(b);
      }

      f.phase = BoryaFoodForageHelper.Phase.DELIVER;
      f.lastMoveTick = now - 12L;
      f.targetBerryPos = null;
      f.targetAnimalUuid = null;
   }

   private static void moveToward(BoryaEntity b, BlockPos pos, Entity target, double speed) {
      Level var6;
      if (b != null && (var6 = b.level()) instanceof ServerLevel) {
         ServerLevel w = (ServerLevel)var6;
         BoryaFoodForageHelper.ForageJob f = JOBS.get(b.getUUID());
         if (f != null && f.phase != BoryaFoodForageHelper.Phase.DELIVER && !(target instanceof ServerPlayer)) {
            ServerPlayer owner = GatherBoundary.client(w, f.playerUuid);
            if (owner == null || !GatherBoundary.inRange(w, owner.blockPosition(), pos)) {
               gather$return(b, f, w.getGameTime());
               return;
            }
         }

         gather$move(b, pos, target, speed);
      }
   }

   public static void tick(BoryaEntity b, ServerLevel w) {
      if (b != null && w != null) {
         BoryaFoodForageHelper.ForageJob f = JOBS.get(b.getUUID());
         if (f != null) {
            long now = w.getGameTime();
            ServerPlayer p = GatherBoundary.client(w, f.playerUuid);
            if (p != null
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(b, p)
               && now >= f.startTick
               && now - f.startTick <= 1600L
               && !BoryaCombatHelper.isUnavailable(b)
               && !b.isPassenger()
               && !b.isSleeping()) {
               if (f.phase != BoryaFoodForageHelper.Phase.DELIVER) {
                  BlockPos root = p.blockPosition();
                  if (now - f.startTick >= 900L
                     || b.distanceToSqr(p) > 1600.0
                     || !GatherBoundary.inRange(w, root, b.blockPosition())
                     || f.targetBerryPos != null && !GatherBoundary.inRange(w, root, f.targetBerryPos)) {
                     gather$return(b, f, now);
                  }
               }

               gather$step(b, w);
               if (!JOBS.containsKey(b.getUUID())) {
                  GatherBoundary.resume(b);
               }
            } else {
               if (JOBS.remove(b.getUUID(), f)) {
                  stopMovement(b);
                  GatherBoundary.resume(b);
               }
            }
         }
      }
   }

   private static ItemStack gather$stow(BoryaEntity b, ItemStack stack) {
      ItemStack receipt = stack.copy();
      ItemStack left = b.stow(stack);
      BoryaFoodForageHelper.ForageJob f = JOBS.get(b.getUUID());
      int kept = receipt.getCount() - left.getCount();
      if (f != null && kept > 0) {
         if (f.gather$receipts == null) {
            f.gather$receipts = new ArrayList<>();
         }

         f.gather$receipts.add(receipt.copyWithCount(kept));
      }

      return left;
   }

   private static void tickDeliver(BoryaEntity b, ServerLevel w, ServerPlayer p, BoryaFoodForageHelper.ForageJob f, long now) {
      double d = b.distanceToSqr(p);
      if (d > 10.5) {
         if (f.gather$returnTick == 0L || d + 0.5 < f.gather$best) {
            if (f.gather$returnTick == 0L) {
               f.gather$returnTick = now;
            }

            f.gather$lastProgress = now;
            f.gather$best = d;
         }

         if (now - f.gather$lastProgress < 160L && now - f.gather$returnTick <= 440L) {
            if (now - f.lastMoveTick >= 12L) {
               f.lastMoveTick = now;
               moveToward(b, p.blockPosition(), p, 1.26);
            }
         } else {
            stopMovement(b);
            JOBS.remove(b.getUUID(), f);
         }
      } else {
         stopMovement(b);
         JOBS.remove(b.getUUID(), f);
         Container bag = b.bag();
         int delivered = 0;
         if (bag != null && f.gather$receipts != null) {
            for (ItemStack receipt : f.gather$receipts) {
               int needed = receipt.getCount();

               for (int i = 0; i < bag.getContainerSize() && needed > 0; i++) {
                  ItemStack slot = bag.getItem(i);
                  if (!slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, receipt)) {
                     ItemStack send = slot.split(Math.min(needed, slot.getCount()));
                     if (slot.isEmpty()) {
                        bag.setItem(i, ItemStack.EMPTY);
                     }

                     bag.setChanged();
                     needed -= send.getCount();
                     delivered += send.getCount();
                     tossFoodToPlayer(w, b, p, send);
                  }
               }
            }
         }

         AddonSpeech.speakExact(
            b,
            delivered > 0 ? "Вот что нашёл! Лови, подкрепись!" : "Я вернулся. Поблизости больше еды не нашёл.",
            delivered > 0 ? "радость" : "спокойно",
            9,
            null,
            p.getEyePosition()
         );
      }
   }

   private static final class ForageJob {
      final UUID playerUuid;
      final long startTick;
      BoryaFoodForageHelper.Phase phase = BoryaFoodForageHelper.Phase.FORAGE;
      UUID targetAnimalUuid;
      BlockPos targetBerryPos;
      int gatheredItems = 0;
      int targetCount = 3;
      long nextActionTick = 0L;
      long collectUntilTick = 0L;
      long lastMoveTick = 0L;
      double lastProgressDistSq = Double.MAX_VALUE;
      long lastProgressTick = 0L;
      List<ItemStack> gather$receipts;
      long gather$lastProgress;
      long gather$returnTick;
      double gather$best;

      ForageJob(UUID var1, long var2) {
         this.playerUuid = var1;
         this.startTick = var2;
         this.lastProgressTick = var2;
      }
   }

   private enum Phase {
      FORAGE,
      COLLECT_LOOT,
      DELIVER;
   }
}
