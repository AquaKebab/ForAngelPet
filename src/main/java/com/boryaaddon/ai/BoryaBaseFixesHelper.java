package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Fight;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.MaceItem;

public final class BoryaBaseFixesHelper {
   private static final Random RNG = new Random();
   private static final long JUKEBOX_COOLDOWN_TICKS = 6000L;
   private static final long JUKEBOX_SCAN_INTERVAL = 100L;
   private static final Map<UUID, List<BoryaBaseFixesHelper.TrapdoorTrack>> OPENED_TRAPDOORS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBaseFixesHelper.JukeboxJob> JUKEBOX_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_JUKEBOX_ALLOWED_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_JUKEBOX_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_IDLE_STOW_TICK = new ConcurrentHashMap<>();
   private static final String[] JUKEBOX_PLAY_LINES = new String[]{
      "Нашёл пластинку, врубаю музыку! Давай попляшем!", "Поставил пластинку, щас будет музон!", "На базе скучновато, включаю пластинку!"
   };
   public static final double MANUAL_HOME_MARK = 2.0;

   private BoryaBaseFixesHelper() {
   }

   public static void clearAll() {
      OPENED_TRAPDOORS.clear();
      JUKEBOX_JOBS.clear();
      NEXT_JUKEBOX_ALLOWED_TICK.clear();
      NEXT_JUKEBOX_SCAN_TICK.clear();
      NEXT_IDLE_STOW_TICK.clear();
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaBaseFixesHelper.JukeboxJob var1 = JUKEBOX_JOBS.remove(var0.getUUID());
         if (var1 != null && !var1.carriedDisc.isEmpty()) {
            AddonBoryaState.stowOrDrop(var0, var1.carriedDisc);
            var1.carriedDisc = ItemStack.EMPTY;
         }
      }
   }

   public static boolean isJukeboxJobActive(BoryaEntity var0) {
      return var0 != null && JUKEBOX_JOBS.containsKey(var0.getUUID());
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.isPassenger()) {
         tickTrapdoorPass(var0, var1);
         tickHomeJukebox(var0, var1);
      }
   }

   private static void tickTrapdoorPass(BoryaEntity var0, ServerLevel var1) {
      long var2 = var1.getGameTime();
      UUID var4 = var0.getUUID();
      List var5 = OPENED_TRAPDOORS.computeIfAbsent(var4, var0x -> new ArrayList<>(2));
      if (!var5.isEmpty()) {
         Iterator var6 = var5.iterator();

         while (var6.hasNext()) {
            BoryaBaseFixesHelper.TrapdoorTrack var7 = (BoryaBaseFixesHelper.TrapdoorTrack)var6.next();
            if (var7 != null && var7.pos != null && var1.isLoaded(var7.pos)) {
               BlockState var8 = var1.getBlockState(var7.pos);
               if (!isSafeWoodenTrapdoor(var8)) {
                  var6.remove();
               } else if ((Boolean)var8.getValue(TrapDoorBlock.OPEN) == var7.wasOpen) {
                  var6.remove();
               } else {
                  AABB var9 = new AABB(var7.pos).inflate(0.2, 0.15, 0.2);
                  if (var0.getBoundingBox().intersects(var9)) {
                     if (var2 + 20L > var7.expiresTick) {
                        var7.expiresTick = var2 + 35L;
                     }
                  } else {
                     double var10 = Math.hypot(var0.getX() - (var7.pos.getX() + 0.5), var0.getZ() - (var7.pos.getZ() + 0.5));
                     boolean var12 = var2 >= var7.openedTick + 20L && var10 >= 1.45 || var2 >= var7.expiresTick;
                     if (var12 && !isAnyPlayerInBlock(var1, var7.pos)) {
                        setTrapdoorOpen(var1, var7.pos, var8, var7.wasOpen, var0);
                        var6.remove();
                     }
                  }
               }
            } else {
               var6.remove();
            }
         }
      }

      boolean var28 = isMovingHorizontally(var0);
      if (!var5.isEmpty() || var0.horizontalCollision || var0.onClimbable() || (var28 ? var2 % 6L == 0L : var2 % 20L == 0L)) {
         BlockPos var29 = var0.blockPosition();
         BlockPos var30 = var29.above();
         BlockPos var31 = var0.цельХода();
         boolean var32 = var31 != null && var31.getY() > var29.getY() + 0.6;
         boolean var11 = var31 != null && var31.getY() < var29.getY() - 0.6;
         BlockPos var33 = null;
         BlockState var13 = var1.getBlockState(var30);
         if (isSafeWoodenTrapdoor(var13) && !(Boolean)var13.getValue(TrapDoorBlock.OPEN) && (var0.horizontalCollision || var32 || var0.onClimbable() || var28)) {
            var33 = var30;
         }

         if (var33 == null && var11) {
            BlockState var14 = var1.getBlockState(var29);
            BlockState var15 = var1.getBlockState(var29.below());
            if (isSafeWoodenTrapdoor(var14)
               && !(Boolean)var14.getValue(TrapDoorBlock.OPEN)
               && var1.getBlockState(var29.below()).is(BlockTags.CLIMBABLE)) {
               var33 = var29;
            } else if (isSafeWoodenTrapdoor(var15)
               && !(Boolean)var15.getValue(TrapDoorBlock.OPEN)
               && var1.getBlockState(var29.below(2)).is(BlockTags.CLIMBABLE)) {
               var33 = var29.below();
            }
         }

         if (var33 == null && (var0.horizontalCollision || var28)) {
            Vec3 var34 = var0.getLookAngle();
            Vec3 var36 = var0.getDeltaMovement();
            double var16 = Math.hypot(var36.x, var36.z) > 0.02 ? var36.x : var34.x;
            double var18 = Math.hypot(var36.x, var36.z) > 0.02 ? var36.z : var34.z;
            double var20 = Math.hypot(var16, var18);
            if (var20 > 0.01) {
               int var22 = (int)Math.round(var16 / var20);
               int var23 = (int)Math.round(var18 / var20);
               if (var22 != 0 || var23 != 0) {
                  BlockPos var24 = var29.offset(var22, 0, var23);
                  BlockPos var25 = var24.above();
                  BlockState var26 = var1.getBlockState(var25);
                  BlockState var27 = var1.getBlockState(var24);
                  if (isSafeWoodenTrapdoor(var26)
                     && !(Boolean)var26.getValue(TrapDoorBlock.OPEN)
                     && var26.getValue(TrapDoorBlock.HALF) == Half.BOTTOM) {
                     var33 = var25;
                  } else if (var0.horizontalCollision
                     && isSafeWoodenTrapdoor(var27)
                     && (Boolean)var27.getValue(TrapDoorBlock.OPEN)
                     && var27.getValue(TrapDoorBlock.HALF) == Half.BOTTOM) {
                     var33 = var24;
                  }
               }
            }
         }

         if (var33 != null && !alreadyTracked(var5, var33) && var1.isLoaded(var33)) {
            BlockState var35 = var1.getBlockState(var33);
            if (isSafeWoodenTrapdoor(var35)) {
               boolean var37 = (Boolean)var35.getValue(TrapDoorBlock.OPEN);
               setTrapdoorOpen(var1, var33, var35, !var37, var0);
               BoryaBaseFixesHelper.TrapdoorTrack var38 = new BoryaBaseFixesHelper.TrapdoorTrack();
               var38.pos = var33.immutable();
               var38.wasOpen = var37;
               var38.openedTick = var2;
               var38.expiresTick = var2 + 80L;
               var5.add(var38);
            }
         }
      }
   }

   private static boolean alreadyTracked(List<BoryaBaseFixesHelper.TrapdoorTrack> var0, BlockPos var1) {
      for (BoryaBaseFixesHelper.TrapdoorTrack var3 : var0) {
         if (var3 != null && var1.equals(var3.pos)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isMovingHorizontally(BoryaEntity var0) {
      Vec3 var1 = var0.getDeltaMovement();
      return var1.x * var1.x + var1.z * var1.z > 0.002 || !var0.getNavigation().isDone();
   }

   private static boolean isSafeWoodenTrapdoor(BlockState var0) {
      return var0 != null
         && var0.is(BlockTags.WOODEN_TRAPDOORS)
         && var0.hasProperty(TrapDoorBlock.OPEN)
         && !var0.getFluidState().is(FluidTags.LAVA);
   }

   private static boolean isAnyPlayerInBlock(ServerLevel var0, BlockPos var1) {
      AABB var2 = new AABB(var1).inflate(0.12);

      for (ServerPlayer var4 : var0.players()) {
         if (var4 != null && var4.isAlive() && !var4.isSpectator() && var4.getBoundingBox().intersects(var2)) {
            return true;
         }
      }

      return false;
   }

   private static void setTrapdoorOpen(ServerLevel var0, BlockPos var1, BlockState var2, boolean var3, BoryaEntity var4) {
      if (isSafeWoodenTrapdoor(var2)) {
         var0.setBlock(var1, (BlockState)var2.setValue(TrapDoorBlock.OPEN, var3), 10);
         var0.playSound(null, var1, var3 ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.85F, 0.95F + RNG.nextFloat() * 0.1F);
         var0.gameEvent(var4, var3 ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, var1);
      }
   }

   public static boolean isTemporaryCampLocation(ServerLevel var0, BlockPos var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (BoryaCampHelper.isNearTemporaryCamp(var0, var1, 24.0)) {
         return true;
      }

      boolean[] var2 = new boolean[3];
      CoreBugFixHooks.hasBlockEntityNearby(var0, var1, 6, 2, 3, var1x -> {
         if (var1x instanceof CampfireBlockEntity) {
            var2[0] = true;
         } else if (var1x instanceof ChestBlockEntity || var1x instanceof BarrelBlockEntity) {
            var2[1] = true;
         } else if (var1x instanceof AbstractFurnaceBlockEntity) {
            var2[2] = true;
         }

         return var2[1] || var2[2];
      });
      return var2[0] && !var2[1] && !var2[2];
   }

   public static boolean shouldBlockHomeOverwrite(ServerPlayer var0, HomeMemory.Дом var1, HomeMemory.Дом var2) {
      if (var0 != null && var1 != null && var2 != null) {
         ServerLevel var3 = var0.level();
         if (var3 == null) {
            return false;
         }

         BlockPos var4 = BlockPos.containing(var2.x(), var2.низ(), var2.z());
         if (BoryaCampHelper.isNearTemporaryCamp(var3, var4, 24.0)) {
            return true;
         }

         if (var1.ступень() != null && var1.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()) {
            int[] var5 = new int[3];
            CoreBugFixHooks.hasBlockEntityNearby(var3, var4, 8, 3, 4, var1x -> {
               if (var1x instanceof ChestBlockEntity || var1x instanceof BarrelBlockEntity) {
                  var5[0]++;
               } else if (var1x instanceof AbstractFurnaceBlockEntity) {
                  var5[1]++;
               } else if (var1x instanceof CampfireBlockEntity) {
                  var5[2]++;
               }

               return false;
            });
            int var6 = var5[0];
            int var7 = var5[1];
            boolean var8 = var5[2] > 0;
            if (var8 && (var6 == 0 || var7 == 0)) {
               return true;
            }

            boolean var9 = var0.getRespawnDimension() == var3.dimension()
               && var0.getRespawnPosition() != null
               && Math.hypot(var0.getRespawnPosition().getX() + 0.5 - var2.x(), var0.getRespawnPosition().getZ() + 0.5 - var2.z()) <= 10.0;
            if (!var9 && (var6 < 1 || var7 < 1)) {
               return true;
            }

            if (var9 && var6 < 1 && var7 < 1) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean tryTakeCraftingTableFromNearbyChest(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.bag() != null) {
         ArrayList var2 = new ArrayList(2);
         var2.add(var0.blockPosition());
         if (var0.дом() != null && var0.дом().дом() != null) {
            HomeMemory.Дом var3 = var0.дом().дом();
            var2.add(BlockPos.containing(var3.x(), var3.низ(), var3.z()));
         }

         BlockPos var9 = null;

         for (BlockPos var5 : var2) {
            var9 = findUnprotectedChestContaining(var1, var5, 16, 6, var0x -> !var0x.isEmpty() && var0x.is(Items.CRAFTING_TABLE));
            if (var9 != null) {
               break;
            }
         }

         if (var9 == null) {
            return false;
         }

         Container var10 = resolveSafeContainer(var1, var9);
         if (var10 == null) {
            return false;
         }

         for (int var11 = 0; var11 < var10.getContainerSize(); var11++) {
            ItemStack var6 = var10.getItem(var11);
            if (!var6.isEmpty() && var6.is(Items.CRAFTING_TABLE)) {
               ItemStack var7 = var6.split(1);
               if (var6.isEmpty()) {
                  var10.setItem(var11, ItemStack.EMPTY);
               }

               var10.setChanged();
               ItemStack var8 = var0.stow(var7);
               if (!var8.isEmpty()) {
                  AddonBoryaState.insertInto(var10, var8);
                  var10.setChanged();
                  return false;
               }

               var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.1F);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static BlockPos findUnprotectedChestContaining(ServerLevel var0, BlockPos var1, int var2, int var3, Predicate<ItemStack> var4) {
      if (var0 != null && var1 != null && var4 != null) {
         BlockPos var5 = null;
         double var6 = Double.MAX_VALUE;
         int var8 = var1.getX() - var2 >> 4;
         int var9 = var1.getX() + var2 >> 4;
         int var10 = var1.getZ() - var2 >> 4;
         int var11 = var1.getZ() + var2 >> 4;

         for (int var12 = var8; var12 <= var9; var12++) {
            for (int var13 = var10; var13 <= var11; var13++) {
               LevelChunk var14 = var0.getChunkSource().getChunkNow(var12, var13);
               if (var14 != null) {
                  for (BlockEntity var16 : var14.getBlockEntities().values()) {
                     if (var16 instanceof Container) {
                        BlockPos var17 = var16.getBlockPos();
                        if (Math.abs(var17.getX() - var1.getX()) <= var2
                           && Math.abs(var17.getZ() - var1.getZ()) <= var2
                           && Math.abs(var17.getY() - var1.getY()) <= var3
                           && !BoryaSmartChestHelper.isChestProtected(var0, var17)
                           && !Box.trapped(var0, var17)) {
                           Container var18 = resolveSafeContainer(var0, var17);
                           if (var18 != null) {
                              for (int var19 = 0; var19 < var18.getContainerSize(); var19++) {
                                 ItemStack var20 = var18.getItem(var19);
                                 if (!var20.isEmpty() && var4.test(var20)) {
                                    double var21 = var17.distSqr(var1);
                                    if (var21 < var6) {
                                       var6 = var21;
                                       var5 = var17.immutable();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var5;
      } else {
         return null;
      }
   }

   private static Container resolveSafeContainer(ServerLevel var0, BlockPos var1) {
      Container var2 = BoryaSmartChestHelper.resolveContainer(var0, var1);
      return var2 != null ? var2 : Box.at(var0, var1);
   }

   public static void guardMainHandFromJunk(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.isUsingItem()) {
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if (!var1.holdingVisualProp
            && !CoreBugFixHooks.isHoldingEatingProp(var0)
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !BoryaFriendAnimHelper.isPlayingScene(var0)
            && !BoryaSocialPlayHelper.isFetchActive(var0)
            && !BoryaCampHelper.isActive(var0)
            && !isJukeboxJobActive(var0)) {
            ItemStack var2 = var0.getMainHandItem();
            if (!var2.isEmpty()) {
               if (!var0.isUsingItem()
                  && !var2.has(DataComponents.FOOD)
                  && !BoryaTaczCompatHelper.isGun(var2)
                  && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)) {
                  boolean var3 = CoreBugFixHooks.canBoryaFight() && CoreBugFixHooks.hasCloseActiveCombat(var0);
                  if (!var3) {
                     long var10 = var0.level() != null ? var0.level().getGameTime() : 0L;
                     UUID var11 = var0.getUUID();
                     if (var10 >= NEXT_IDLE_STOW_TICK.getOrDefault(var11, 0L)) {
                        NEXT_IDLE_STOW_TICK.put(var11, var10 + 20L);
                        if (var0.tasks() == null || var0.tasks().current() == null) {
                           if (!isAllowedIdleHandItem(var2)) {
                              ItemStack var14 = var0.stow(var2.copy());
                              if (var14.getCount() < var2.getCount()) {
                                 var0.setItemInHand(InteractionHand.MAIN_HAND, var14);
                              }
                           }
                        }
                     }
                  } else if (isCombatWeapon(var2) && CoreBugFixHooks.canBoryaUseMeleeWeapon(var2)) {
                     CoreBugFixHooks.touchNativeEquipCombatTimestamp(var0);
                  } else {
                     Container var4 = var0.bag();
                     int var5 = -1;
                     float var6 = -1.0F;

                     for (int var7 = 0; var7 < var4.getContainerSize(); var7++) {
                        ItemStack var8 = var4.getItem(var7);
                        if (!var8.isEmpty() && BoryaCombatHelper.isMeleeWeapon(var8) && CoreBugFixHooks.canBoryaUseMeleeWeapon(var8)) {
                           float var9 = scoreWeapon(var8);
                           if (var9 > var6) {
                              var6 = var9;
                              var5 = var7;
                           }
                        }
                     }

                     if (var5 < 0) {
                        ItemStack var13 = var0.stow(var2.copy());
                        if (var13.getCount() < var2.getCount()) {
                           var0.setItemInHand(InteractionHand.MAIN_HAND, var13);
                        }
                     } else {
                        ItemStack var12 = var4.getItem(var5);
                        int var15 = AddonBoryaState.mainBagLimit(var4);
                        if (var5 >= var15 && !var4.canPlaceItem(var5, var2)) {
                           var4.setItem(var5, ItemStack.EMPTY);
                           AddonBoryaState.stowOrDrop(var0, var2);
                        } else {
                           var4.setItem(var5, var2);
                        }

                        var0.setItemInHand(InteractionHand.MAIN_HAND, var12);
                        var4.setChanged();
                        CoreBugFixHooks.touchNativeEquipCombatTimestamp(var0);
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isCombatWeapon(ItemStack var0) {
      return var0 != null && !var0.isEmpty()
         ? BoryaCombatHelper.isMeleeWeapon(var0)
            || BoryaTaczCompatHelper.isGun(var0)
            || var0.getItem() instanceof SwordItem
            || var0.getItem() instanceof AxeItem
            || var0.getItem() instanceof TridentItem
            || var0.getItem() instanceof BowItem
            || var0.getItem() instanceof CrossbowItem
            || var0.getItem() instanceof MaceItem
         : false;
   }

   private static float scoreWeapon(ItemStack var0) {
      if (var0.getItem() instanceof SwordItem var1) {
         return 20.0F + var1.getTier().getAttackDamageBonus();
      } else if (var0.getItem() instanceof MaceItem) {
         return 24.0F;
      } else if (var0.getItem() instanceof TridentItem) {
         return 19.0F;
      } else {
         return var0.getItem() instanceof AxeItem ? 10.0F + BoryaCombatHelper.estimateAxeDamage(var0) : 1.0F;
      }
   }

   private static boolean isAllowedIdleHandItem(ItemStack var0) {
      if (BoryaTaczCompatHelper.isGun(var0)) {
         return true;
      } else if (!CoreBugFixHooks.canBoryaUseToolOrWeapon(var0)) {
         return false;
      } else if (isCombatWeapon(var0)) {
         return true;
      } else if (var0.getItem() instanceof TieredItem || var0.getItem() instanceof ShieldItem) {
         return true;
      } else if (var0.getItem() instanceof FishingRodItem
         || var0.getItem() instanceof ShearsItem
         || var0.getItem() instanceof FlintAndSteelItem
         || var0.getItem() instanceof PotionItem) {
         return true;
      } else {
         return !var0.has(DataComponents.FOOD) && !var0.has(DataComponents.JUKEBOX_PLAYABLE)
            ? var0.is(Items.TORCH)
               || var0.is(Items.SOUL_TORCH)
               || var0.is(Items.LANTERN)
               || var0.is(Items.SOUL_LANTERN)
               || var0.is(Items.CAMPFIRE)
               || var0.is(Items.SOUL_CAMPFIRE)
               || var0.is(Items.SPYGLASS)
               || var0.is(Items.ELYTRA)
            : true;
      }
   }

   private static void tickHomeJukebox(BoryaEntity var0, ServerLevel var1) {
      long var2 = var1.getGameTime();
      UUID var4 = var0.getUUID();
      BoryaBaseFixesHelper.JukeboxJob var5 = JUKEBOX_JOBS.get(var4);
      if (var5 != null) {
         if (var2 >= var5.untilTick
            || var2 % 10L == 0L && !var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(12.0)).isEmpty()
            || var0.tasks() != null && var0.tasks().current() instanceof Fight
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || CreeperRepairHelper.isRepairing(var0)
            || BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmartChestHelper.isActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaSocialPlayHelper.isFetchActive(var0)
            || BoryaVehicleHelper.isPendingMinecart(var0)
            || BoryaCoopSocialHelper.isCoopActivityActive(var0)
            || BoryaPortalAndSleepHelper.isSleepActive(var0)
            || PortalAndDimensionHelper.isEnteringPortal(var0)) {
            cancel(var0);
         } else if (var5.phase == BoryaBaseFixesHelper.JukeboxPhase.WALK_CHEST) {
            if (var5.chestPos == null || !var1.isLoaded(var5.chestPos) || BoryaSmartChestHelper.isChestProtected(var1, var5.chestPos)) {
               cancel(var0);
            } else if (var0.distanceToSqr(Vec3.atCenterOf(var5.chestPos)) > 9.0) {
               if (var2 % 6L == 0L) {
                  CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.chestPos, 1.08);
               }
            } else {
               Container var16 = resolveSafeContainer(var1, var5.chestPos);
               if (var16 == null) {
                  cancel(var0);
               } else {
                  ItemStack var18 = takeMusicDisc(var16);
                  if (var18.isEmpty()) {
                     cancel(var0);
                  } else {
                     var5.carriedDisc = var18;
                     var5.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_JUKEBOX;
                     var1.playSound(null, var5.chestPos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 1.05F);
                  }
               }
            }
         } else if (var5.jukeboxPos == null
            || !var1.isLoaded(var5.jukeboxPos)
            || !(var1.getBlockEntity(var5.jukeboxPos) instanceof JukeboxBlockEntity var15 && var15.getTheItem().isEmpty())) {
            cancel(var0);
         } else if (var0.distanceToSqr(Vec3.atCenterOf(var5.jukeboxPos)) > 9.0) {
            if (var2 % 6L == 0L) {
               CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.jukeboxPos, 1.08);
            }
         } else {
            ItemStack var17 = var5.carriedDisc.split(1);
            if (!var5.carriedDisc.isEmpty()) {
               AddonBoryaState.stowOrDrop(var0, var5.carriedDisc);
               var5.carriedDisc = ItemStack.EMPTY;
            }

            JUKEBOX_JOBS.remove(var4);
            var0.stop();
            var0.getNavigation().stop();
            insertDiscAndCelebrate(var0, var1, var15, var5.jukeboxPos, var17, var2);
         }
      } else {
         long var6 = NEXT_JUKEBOX_ALLOWED_TICK.computeIfAbsent(var4, var2x -> var2 + 400L);
         if (var2 >= var6) {
            long var8 = NEXT_JUKEBOX_SCAN_TICK.getOrDefault(var4, 0L);
            if (var2 >= var8) {
               NEXT_JUKEBOX_SCAN_TICK.put(var4, var2 + 100L);
               if ((var0.tasks() == null || var0.tasks().current() == null)
                  && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
                  && !BoryaFollowHelper.isStayMode(var0)
                  && !AddonBoryaState.hasAnyOrder(var0)
                  && !BoryaOrderController.hasActivePlayerOrder(var0)
                  && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
                  && !BoryaFriendAnimHelper.isPlayingScene(var0)
                  && !BoryaSocialPlayHelper.isActive(var0)) {
                  if (var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(14.0)).isEmpty()) {
                     ServerPlayer var10 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 18.0);
                     if (var10 != null) {
                        BlockPos var11 = findEmptyJukeboxNearby(var1, var0.blockPosition(), 10);
                        if (var11 != null) {
                           if (var0.дом() != null && var0.дом().дом() != null) {
                              HomeMemory.Дом var12 = var0.дом().дом();
                              if (Math.hypot(var0.getX() - var12.x(), var0.getZ() - var12.z()) > 26.0) {
                                 return;
                              }
                           }

                           ItemStack var19 = takeMusicDisc(var0.bag());
                           if (!var19.isEmpty()) {
                              BoryaBaseFixesHelper.JukeboxJob var20 = new BoryaBaseFixesHelper.JukeboxJob();
                              var20.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_JUKEBOX;
                              var20.jukeboxPos = var11;
                              var20.carriedDisc = var19;
                              var20.untilTick = var2 + 260L;
                              JUKEBOX_JOBS.put(var4, var20);
                              NEXT_JUKEBOX_ALLOWED_TICK.put(var4, var2 + 6000L);
                           } else {
                              BlockPos var13 = findUnprotectedChestContaining(
                                 var1, var0.blockPosition(), 10, 4, var0x -> !var0x.isEmpty() && var0x.has(DataComponents.JUKEBOX_PLAYABLE)
                              );
                              if (var13 != null) {
                                 BoryaBaseFixesHelper.JukeboxJob var14 = new BoryaBaseFixesHelper.JukeboxJob();
                                 var14.phase = BoryaBaseFixesHelper.JukeboxPhase.WALK_CHEST;
                                 var14.chestPos = var13;
                                 var14.jukeboxPos = var11;
                                 var14.untilTick = var2 + 320L;
                                 JUKEBOX_JOBS.put(var4, var14);
                                 NEXT_JUKEBOX_ALLOWED_TICK.put(var4, var2 + 6000L);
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

   private static BlockPos findEmptyJukeboxNearby(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;
      int var6 = var1.getX() - var2 >> 4;
      int var7 = var1.getX() + var2 >> 4;
      int var8 = var1.getZ() - var2 >> 4;
      int var9 = var1.getZ() + var2 >> 4;

      for (int var10 = var6; var10 <= var7; var10++) {
         for (int var11 = var8; var11 <= var9; var11++) {
            LevelChunk var12 = var0.getChunkSource().getChunkNow(var10, var11);
            if (var12 != null) {
               for (BlockEntity var14 : var12.getBlockEntities().values()) {
                  if (var14 instanceof JukeboxBlockEntity var15) {
                     BlockPos var16 = var14.getBlockPos();
                     if (Math.abs(var16.getX() - var1.getX()) <= var2
                        && Math.abs(var16.getZ() - var1.getZ()) <= var2
                        && Math.abs(var16.getY() - var1.getY()) <= 4) {
                        BlockState var17 = var15.getBlockState();
                        if (var17.is(Blocks.JUKEBOX)
                           && var15.getTheItem().isEmpty()
                           && (!var17.hasProperty(JukeboxBlock.HAS_RECORD) || !(Boolean)var17.getValue(JukeboxBlock.HAS_RECORD))) {
                           double var18 = var16.distSqr(var1);
                           if (var18 < var4) {
                              var4 = var18;
                              var3 = var16.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static ItemStack takeMusicDisc(Container var0) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && var2.has(DataComponents.JUKEBOX_PLAYABLE)) {
            ItemStack var3 = var2.split(1);
            if (var2.isEmpty()) {
               var0.setItem(var1, ItemStack.EMPTY);
            }

            var0.setChanged();
            return var3;
         }
      }

      return ItemStack.EMPTY;
   }

   private static void insertDiscAndCelebrate(BoryaEntity var0, ServerLevel var1, JukeboxBlockEntity var2, BlockPos var3, ItemStack var4, long var5) {
      var2.setTheItem(var4);
      if (!var2.getSongPlayer().isPlaying()) {
         var2.tryForcePlaySong();
      }

      var2.setChanged();
      var1.sendParticles(ParticleTypes.NOTE, var3.getX() + 0.5, var3.getY() + 1.15, var3.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.5);
      BoryaReactionAnimHelper.playEmote(var0, var1, 12, 110);
      BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.0F);
      var0.swing(InteractionHand.MAIN_HAND);
      NEXT_JUKEBOX_ALLOWED_TICK.put(var0.getUUID(), var5 + 6000L);
      if (!var0.неДоРазговоров()) {
         String var7 = JUKEBOX_PLAY_LINES[RNG.nextInt(JUKEBOX_PLAY_LINES.length)];
         AddonSpeech.speakExact(var0, var7, "радость", 9, null, Vec3.atCenterOf(var3));
      }
   }

   public static boolean isManualHome(HomeMemory.Дом var0) {
      return var0 != null && var0.вероятность() >= 1.5;
   }

   public static boolean hasManualHome(BoryaEntity var0) {
      return var0 != null && var0.дом() != null ? isManualHome(var0.дом().дом()) : false;
   }

   public static void markManualHomeHere(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null && var0.дом() != null) {
         if (!Level.OVERWORLD.equals(var1.dimension())) {
            AddonSpeech.speakExact(var0, "Дом лучше пометить в Обычном мире, здесь для базы слишком опасно!", "вопрос", 8, null, var2.getEyePosition());
         } else {
            BlockPos var3 = var2.blockPosition();
            double var4 = var3.getX() + 0.5;
            double var6 = var3.getZ() + 0.5;
            int var8 = var3.getY() - 1;
            int var9 = var3.getY() + 6;
            float var10 = 7.0F;
            float[] var11 = new float[]{(float)(var4 - var10), (float)(var4 + var10), (float)(var4 + var10), (float)(var4 - var10)};
            float[] var12 = new float[]{(float)(var6 - var10), (float)(var6 - var10), (float)(var6 + var10), (float)(var6 + var10)};
            HomeMemory.Дом var13 = new HomeMemory.Дом(
               var4, var6, var8, var9, var11, var12, HomeGuess.Ступень.ДОМ, 2.0, true, var1.getGameTime(), var2.getUUID()
            );
            var0.дом().поставить(var13);
            BoryaDiaryData.onHomeMarked(var1, var2);

            for (int var14 = 0; var14 < 12; var14++) {
               double var15 = (Math.PI * 2) * var14 / 12.0;
               var1.sendParticles(
                  ParticleTypes.END_ROD, var4 + Math.cos(var15) * 1.4, var3.getY() + 1.0, var6 + Math.sin(var15) * 1.4, 1, 0.0, 0.05, 0.0, 0.01
               );
            }

            var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.8, var0.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
            var1.playSound(null, var3, SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.75F, 1.12F);
            var1.playSound(null, var3, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.55F, 1.15F);
            String[] var17 = new String[]{
               "Запомнил! Теперь это наш дом, сюда буду возвращаться и вещи носить!",
               "Всё, дом отметил! Больше не перепутаю с чужими пещерами!",
               "Хорошее место для базы! Записал, теперь знаю где наш дом!"
            };
            AddonSpeech.speakExact(var0, var17[RNG.nextInt(var17.length)], "радость", 9, null, var2.getEyePosition());
            var2.sendSystemMessage(
               Component.literal(
                  "§6✦ §eБоря §8» §fДом отмечен здесь (§eX="
                     + var3.getX()
                     + " Y="
                     + var3.getY()
                     + " Z="
                     + var3.getZ()
                     + "§f)! Автосистема дома больше не собьёт его. Перенести: §eR → Перенести дом сюда §7или «это наш дом»."
               )
            );
         }
      }
   }

   public static void clearManualHome(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null && var0.дом() != null) {
         var0.дом().забыть();
         AddonSpeech.speakExact(var0, "Хорошо, забыл старую точку дома! Покажешь новое место — сразу запомню!", "спокойно", 3, null, var2.getEyePosition());
         var2.sendSystemMessage(
            Component.literal("§6✦ §eБоря §8» §7Точка дома сброшена. Пометить новый дом: §fR → Пометить дом здесь §7или напиши «это наш дом».")
         );
      }
   }

   public static boolean tryHandleManualHomeChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || var3.isBlank()) {
         return false;
      }

      if (var3.contains("забудь дом") || var3.contains("сбрось дом") || var3.contains("удали дом") || var3.contains("убери метку дома")) {
         clearManualHome(var0, var1, var2);
         return true;
      }

      if (!var3.contains("пометь дом")
         && !var3.contains("пометить дом")
         && !var3.contains("отметь дом")
         && !var3.contains("отметить дом")
         && !var3.contains("это наш дом")
         && !var3.contains("тут наш дом")
         && !var3.contains("здесь наш дом")
         && !var3.contains("наш дом тут")
         && !var3.contains("наш дом здесь")
         && !var3.contains("мой дом тут")
         && !var3.contains("мой дом здесь")
         && !var3.contains("запомни дом")
         && !var3.contains("запомни наш дом")
         && !var3.contains("установи дом")
         && !var3.contains("поставь дом")
         && !var3.contains("живем тут")
         && !var3.contains("живем здесь")
         && !var3.contains("новая база")
         && !var3.contains("сделай домом")) {
         return false;
      }

      markManualHomeHere(var0, var1, var2);
      return true;
   }

   private static final class JukeboxJob {
      BoryaBaseFixesHelper.JukeboxPhase phase;
      BlockPos chestPos;
      BlockPos jukeboxPos;
      ItemStack carriedDisc = ItemStack.EMPTY;
      long untilTick;
   }

   private enum JukeboxPhase {
      WALK_CHEST,
      WALK_JUKEBOX;
   }

   private static final class TrapdoorTrack {
      BlockPos pos;
      boolean wasOpen;
      long openedTick;
      long expiresTick;
   }
}
