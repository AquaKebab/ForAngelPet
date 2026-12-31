package com.boryaaddon.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;

public final class TargetedMineLogic {
   private BlockPos currentTarget = null;
   private int breakTicks = 0;
   private int breakTicksNeeded = 20;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private int minedCount = 0;
   private boolean delivering = false;
   private int deliverTicks = 0;
   private ItemStack savedMain = ItemStack.EMPTY;
   private int swappedBagSlot = -1;
   private boolean swappedFromEmptyHand = false;
   private boolean warnedWeakTool = false;
   private final Map<Long, Long> skippedUntil = new HashMap<>();
   private final Set<UUID> spawnedDropIds = new HashSet<>();
   private ItemEntity pickupTarget = null;
   private int pickupTicks = 0;
   private boolean collectingDrops = false;
   private double bestApproachDistSq = Double.MAX_VALUE;
   private int noProgressTicks = 0;
   private final Set<Item> minedItemTypes = new HashSet<>();
   private int expectedDroppedCount = 0;
   private static final Map<UUID, Boolean> RESTORE_FOLLOW_AFTER_MINE = new ConcurrentHashMap<>();

   public static void clearAll() {
      RESTORE_FOLLOW_AFTER_MINE.clear();
   }

   public static void rememberFollowBeforeMine(BoryaEntity var0, boolean var1) {
      if (var0 != null) {
         if (var1) {
            RESTORE_FOLLOW_AFTER_MINE.put(var0.getUUID(), Boolean.TRUE);
         } else {
            RESTORE_FOLLOW_AFTER_MINE.remove(var0.getUUID());
         }
      }
   }

   private static void maybeRestoreFollowAfterMine(BoryaEntity var0) {
      if (var0 != null) {
         Boolean var1 = RESTORE_FOLLOW_AFTER_MINE.remove(var0.getUUID());
         if (Boolean.TRUE.equals(var1) && !BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой() && !var0.погиб() && !var0.вОбмороке()) {
            BoryaFollowHelper.onFollowStarted(var0);
         }
      }
   }

   public boolean canRun(BoryaEntity var1) {
      if (!(var1.level() instanceof ServerLevel)) {
         return false;
      } else if (var1.isAlive()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.isSleeping()
         && !var1.isPassenger()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
         return AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)
            && (!var2.targetedMineQueue.isEmpty() || !var2.targetedMineCollected.isEmpty());
      } else {
         return false;
      }
   }

   public void begin(BoryaEntity var1) {
      this.currentTarget = null;
      this.breakTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.minedCount = 0;
      this.delivering = false;
      this.deliverTicks = 0;
      this.savedMain = ItemStack.EMPTY;
      this.swappedBagSlot = -1;
      this.swappedFromEmptyHand = false;
      this.warnedWeakTool = false;
      this.skippedUntil.clear();
      this.spawnedDropIds.clear();
      this.pickupTarget = null;
      this.pickupTicks = 0;
      this.collectingDrops = false;
      this.bestApproachDistSq = Double.MAX_VALUE;
      this.noProgressTicks = 0;
      this.minedItemTypes.clear();
      this.expectedDroppedCount = 0;
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      String var3 = var2.targetedMineLabel;
      AddonBoryaState.setStatus(var1, var3 != null ? "Добывает: " + var3 : "Добывает блоки", Items.IRON_PICKAXE);
   }

   public void end(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3 && this.currentTarget != null) {
         var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
      }

      this.restoreSwappedTool(var1);
      var1.stop();
      var1.getNavigation().stop();
      BoryaSmartMineHelper.clearAutoAssist(var1);
      AddonBoryaState.Data var6 = AddonBoryaState.of(var1);

      for (ItemStack var5 : var6.targetedMineCollected) {
         if (!var5.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, var5.copy());
         }
      }

      var6.targetedMineCollected.clear();
      var6.targetedMineDeliverTo = null;
      var6.targetedMineQueue.clear();
      var6.targetedMineLabel = null;
      var6.statusText = null;
      if (AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)) {
         AddonBoryaState.stopOrder(var1);
      }

      RESTORE_FOLLOW_AFTER_MINE.remove(var1.getUUID());
      this.currentTarget = null;
      this.delivering = false;
      this.collectingDrops = false;
      this.pickupTarget = null;
      this.pickupTicks = 0;
      this.spawnedDropIds.clear();
      this.skippedUntil.clear();
      this.bestApproachDistSq = Double.MAX_VALUE;
      this.noProgressTicks = 0;
      this.minedItemTypes.clear();
      this.expectedDroppedCount = 0;
   }

   public boolean isDone(BoryaEntity var1) {
      if (!var1.isAlive()
         || var1.погиб()
         || var1.вОбмороке()
         || var1.isSleeping()
         || var1.isPassenger()
         || ElytraFlightHelper.isFlying(var1)
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         || PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         return true;
      } else if (!AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)) {
         return true;
      } else {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
         if (this.delivering || this.collectingDrops) {
            return false;
         } else {
            return var2.targetedMineDeliverTo != null && !var2.targetedMineCollected.isEmpty()
               ? false
               : this.currentTarget == null && var2.targetedMineQueue.isEmpty();
         }
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (this.delivering) {
            this.tickDelivery(var1, var3, var4);
         } else if (this.collectingDrops) {
            this.tickCollectDrops(var1, var3, var4);
         } else {
            long var5 = var3.getGameTime();

            while (true) {
               if (this.currentTarget == null && !var4.targetedMineQueue.isEmpty()) {
                  BlockPos var7 = this.pickNextClosestTarget(var3, var1, var4, var5);
                  if (var7 != null) {
                     BlockState var30 = var3.getBlockState(var7);
                     if (isSafeToMineBlock(var3, var1, var7, var30)) {
                        if (!isAnyOre(var30) || CoreBugFixHooks.canBoryaMineOre()) {
                           this.swapBestToolFor(var1, var30);
                           ItemStack var32 = var1.getMainHandItem();
                           boolean var33 = CoreBugFixHooks.canBoryaUseToolOrWeapon(var32);
                           if (var30.requiresCorrectToolForDrops() && (!var33 || !var32.isCorrectToolForDrops(var30))) {
                              if (!this.warnedWeakTool) {
                                 this.warnedWeakTool = true;
                                 AddonSpeech.speakExact(
                                    var1,
                                    "у меня нет подходящего инструмента (или я им ещё не умею пользоваться — проверь навыки K)!",
                                    "вопрос",
                                    8,
                                    (String)null,
                                    Vec3.atCenterOf(var7)
                                 );
                              }
                           } else {
                              this.currentTarget = var7;
                              this.breakTicks = 0;
                              this.approachTicks = 0;
                              this.repathCooldown = 0;
                              this.bestApproachDistSq = Double.MAX_VALUE;
                              this.noProgressTicks = 0;
                              float var11 = Math.max(0.4F, var30.getDestroySpeed(var3, var7));
                              float var34 = var32.isEmpty() ? 1.0F : Math.max(1.5F, var32.getDestroySpeed(var30));
                              this.breakTicksNeeded = Mth.clamp(Math.round(var11 * 28.0F / var34), 10, 75);
                           }
                        } else if (!this.warnedWeakTool) {
                           this.warnedWeakTool = true;
                           String var31 = !OpenSkills.шахта()
                              ? "я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                              : "я ещё не научился пользоваться киркой — сходим в шахту!";
                           AddonSpeech.speakExact(var1, var31, "вопрос", 8, (String)null, Vec3.atCenterOf(var7));
                        }
                     }
                     continue;
                  }
               }

               if (this.currentTarget == null) {
                  if (!this.spawnedDropIds.isEmpty()) {
                     this.collectingDrops = true;
                     this.pickupTarget = null;
                     this.pickupTicks = 0;
                  } else {
                     this.finishOrDeliver(var1, var4);
                  }
               } else {
                  if (var4.targetedMineDeliverTo != null && var3.getServer() != null) {
                     ServerPlayer var28 = var3.getServer().getPlayerList().getPlayer(var4.targetedMineDeliverTo);
                     if (var28 != null && var28.level() == var3 && (!var3.isLoaded(this.currentTarget) || var1.distanceToSqr(var28) > 2304.0)) {
                        var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                        this.currentTarget = null;
                        var4.targetedMineQueue.clear();
                        this.finishOrDeliver(var1, var4);
                        return;
                     }
                  }

                  BlockState var29 = var3.getBlockState(this.currentTarget);
                  if (isSafeToMineBlock(var3, var1, this.currentTarget, var29)) {
                     Vec3 var8 = var1.getEyePosition();
                     Vec3 var9 = Vec3.atCenterOf(this.currentTarget);
                     double var10 = var9.x - var1.getX();
                     double var12 = var9.z - var1.getZ();
                     double var14 = var10 * var10 + var12 * var12;
                     double var16 = var8.distanceToSqr(var9);
                     boolean var18 = var29.is(BlockTags.LOGS);
                     if (var18 && var14 <= 20.25 && Math.abs(this.currentTarget.getY() - var1.getBlockY()) <= 5) {
                        clearObstructingLeavesToward(var1, var3, this.currentTarget, var5);
                     }

                     if (var18 && this.currentTarget.getY() - var1.getBlockY() > 5 && var14 <= 9.0) {
                        var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                        this.skippedUntil.put(this.currentTarget.asLong(), var5 + 600L);
                        this.currentTarget = null;
                        return;
                     }

                     boolean var19 = var18
                        ? var14 <= 6.25
                           && Math.abs(this.currentTarget.getY() - var1.getBlockY()) <= 4
                           && var16 <= 14.5
                           && CoreBugFixHooks.hasLineOfSightToBlock(var1, var3, this.currentTarget)
                        : var14 <= 12.96
                           && Math.abs(this.currentTarget.getY() - var1.getBlockY()) <= 4
                           && var16 <= 18.5
                           && CoreBugFixHooks.hasLineOfSightToBlock(var1, var3, this.currentTarget);
                     if (!var19) {
                        if (var16 < this.bestApproachDistSq - 0.35) {
                           this.bestApproachDistSq = var16;
                           this.noProgressTicks = 0;
                        } else {
                           this.noProgressTicks++;
                        }

                        int var20 = var18 ? 55 : 35;
                        int var21 = Math.min(240, Math.max(70, (int)(Math.sqrt(var16) * 12.0) + 50));
                        if (this.noProgressTicks <= var20 && ++this.approachTicks <= var21) {
                           if (this.noProgressTicks == 16 || this.noProgressTicks == 28) {
                              BlockPos var37 = findStandPosNearBlock(var3, var1, this.currentTarget);
                              clearObstructingLeavesToward(var1, var3, this.currentTarget, 0L);
                              var1.getNavigation().moveTo(var37.getX() + 0.5, var37.getY(), var37.getZ() + 0.5, 1.24);
                           } else if (this.repathCooldown <= 0) {
                              BlockPos var22 = findStandPosNearBlock(var3, var1, this.currentTarget);
                              CoreBugFixHooks.navigateToWorkTarget(var1, var3, var22, 1.2);
                              this.repathCooldown = 6;
                           }

                           var1.getLookControl().setLookAt(var9.x, var9.y, var9.z, 20.0F, 20.0F);
                           registerAimTarget(var1, var3, this.currentTarget, var29);
                        } else {
                           var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                           this.skippedUntil.put(this.currentTarget.asLong(), var5 + 300L);
                           this.currentTarget = null;
                        }
                     } else {
                        this.noProgressTicks = 0;
                        var1.stop();
                        var1.getNavigation().stop();
                        var1.getLookControl().setLookAt(var9.x, var9.y, var9.z, 20.0F, 20.0F);
                        registerAimTarget(var1, var3, this.currentTarget, var29);
                        if (++this.breakTicks > this.breakTicksNeeded + 40) {
                           var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                           this.skippedUntil.put(this.currentTarget.asLong(), var5 + 240L);
                           this.currentTarget = null;
                           return;
                        }

                        if (this.breakTicks % 5 == 1) {
                           var1.swing(InteractionHand.MAIN_HAND);
                           var3.playSound((Player)null, this.currentTarget, var29.getSoundType().getHitSound(), SoundSource.BLOCKS, 0.5F, 1.0F);
                           var3.sendParticles(
                              new BlockParticleOption(ParticleTypes.BLOCK, var29), var9.x, var9.y, var9.z, 4, 0.25, 0.25, 0.25, 0.04
                           );
                        }

                        int var35 = Mth.clamp(this.breakTicks * 10 / Math.max(1, this.breakTicksNeeded), 0, 9);
                        var3.destroyBlockProgress(var1.getId(), this.currentTarget, var35);
                        if (this.breakTicks >= this.breakTicksNeeded) {
                           ItemStack var36 = var1.getMainHandItem();
                           if (var29.requiresCorrectToolForDrops() && !var36.isCorrectToolForDrops(var29)) {
                              var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                              this.currentTarget = null;
                              return;
                           }

                           if (CoreBugFixHooks.isNearProtectedVillager(var3, this.currentTarget)) {
                              var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                              this.skippedUntil.put(this.currentTarget.asLong(), var5 + 1200L);
                              this.currentTarget = null;
                              return;
                           }

                           boolean var38 = isAnyOre(var29);
                           List var23 = Block.getDrops(var29, var3, this.currentTarget, var3.getBlockEntity(this.currentTarget), var1, var36);
                           var3.destroyBlock(this.currentTarget, false, var1);
                           var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);

                           try {
                              BoryaXpShareHelper.onBoryaMinedBlock(var1, var3, this.currentTarget, var29);
                           } catch (Throwable var27) {
                           }

                           this.minedCount++;
                           if (var36.isDamageableItem() && var3.getRandom().nextFloat() < 0.85F) {
                              int var24 = 0;

                              try {
                                 Optional var25 = var3.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.UNBREAKING);
                                 var24 = var25.<Integer>map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var36)).orElse(0);
                              } catch (Throwable var26) {
                              }

                              if (var24 <= 0 || var3.getRandom().nextInt(var24 + 1) == 0) {
                                 var36.setDamageValue(var36.getDamageValue() + 1);
                                 if (var36.getDamageValue() >= var36.getMaxDamage()) {
                                    var36.shrink(1);
                                    var3.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.8F, 1.0F);
                                    if (var36.isEmpty()) {
                                       var1.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                                    }
                                 }

                                 var1.bag().setChanged();
                              }
                           }

                           for (ItemStack var41 : var23) {
                              if (var41 != null && !var41.isEmpty()) {
                                 this.minedItemTypes.add(var41.getItem());
                                 this.expectedDroppedCount = this.expectedDroppedCount + var41.getCount();
                              }
                           }

                           for (ItemEntity var42 : spawnPhysicalDrops(var3, this.currentTarget, var23)) {
                              this.spawnedDropIds.add(var42.getUUID());
                           }

                           if (var38) {
                              MineProgress.добавитьОпыт(2);
                           }

                           this.currentTarget = null;
                           if (var4.targetedMineQueue.isEmpty() || this.spawnedDropIds.size() >= 6) {
                              if (!this.spawnedDropIds.isEmpty()) {
                                 this.collectingDrops = true;
                                 this.pickupTarget = null;
                                 this.pickupTicks = 0;
                              } else if (var4.targetedMineQueue.isEmpty()) {
                                 this.finishOrDeliver(var1, var4);
                              }
                           }
                        }
                     }
                  } else {
                     var3.destroyBlockProgress(var1.getId(), this.currentTarget, -1);
                     this.currentTarget = null;
                  }
               }
               break;
            }
         }
      }
   }

   private static void clearObstructingLeavesToward(BoryaEntity var0, ServerLevel var1, BlockPos var2, long var3) {
      if (var3 % 6L == 0L) {
         Vec3 var5 = var0.getEyePosition();
         Vec3 var6 = Vec3.atCenterOf(var2);
         BlockHitResult var7 = var1.clip(new ClipContext(var5, var6, Block.COLLIDER, Fluid.NONE, var0));
         if (var7.getType() == Type.BLOCK) {
            BlockPos var8 = var7.getBlockPos();
            if (tryBreakTreeLeaf(var0, var1, var8)) {
               return;
            }
         }

         int var12 = Integer.signum(var2.getX() - var0.getBlockX());
         int var9 = Integer.signum(var2.getZ() - var0.getBlockZ());
         BlockPos var10 = var0.blockPosition();
         if (var12 != 0 || var9 != 0) {
            for (int var11 = 1; var11 >= 0; var11--) {
               if (tryBreakTreeLeaf(var0, var1, var10.offset(var12, var11, var9))) {
                  return;
               }
            }

            if (tryBreakTreeLeaf(var0, var1, var10.offset(var12, 2, var9))) {
               return;
            }
         }
      }
   }

   private static boolean tryBreakTreeLeaf(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var2 != null && var1.isLoaded(var2)) {
         BlockState var3 = var1.getBlockState(var2);
         if (!var3.is(BlockTags.LEAVES)) {
            return false;
         } else if (!isProtectedHouseBlock(var1, var0, var2, false) && !CoreBugFixHooks.isNearProtectedVillager(var1, var2)) {
            var0.swing(InteractionHand.MAIN_HAND);
            var1.destroyBlock(var2, true, var0);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasExposedFace(ServerLevel var0, BlockPos var1) {
      for (Direction var5 : Direction.values()) {
         BlockPos var6 = var1.relative(var5);
         if (var0.isLoaded(var6) && var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private BlockPos pickNextClosestTarget(ServerLevel var1, BoryaEntity var2, AddonBoryaState.Data var3, long var4) {
      this.skippedUntil.entrySet().removeIf(var2x -> var2x.getValue() <= var4);
      BlockPos var6 = null;
      int var7 = -1;
      double var8 = Double.MAX_VALUE;
      Iterator var10 = var3.targetedMineQueue.iterator();
      int var11 = 0;

      while (var10.hasNext()) {
         BlockPos var12 = (BlockPos)var10.next();
         if (var12 == null) {
            var10.remove();
         } else {
            BlockState var13 = var1.getBlockState(var12);
            if (!isSafeToMineBlock(var1, var2, var12, var13)) {
               if (var13.getBlock() instanceof FallingBlock && var3.targetedMineQueue.contains(var12.above())) {
                  var11++;
               } else {
                  var10.remove();
               }
            } else if (var4 < this.skippedUntil.getOrDefault(var12.asLong(), 0L)) {
               var11++;
            } else {
               double var14 = var2.distanceToSqr(var12.getX() + 0.5, var12.getY() + 0.5, var12.getZ() + 0.5);
               boolean var16 = hasExposedFace(var1, var12);
               boolean var17 = var16 && var14 <= 20.25 && CoreBugFixHooks.hasLineOfSightToBlock(var2, var1, var12);
               double var18 = var14 + (var16 ? 0.0 : 1000.0) + (var17 ? -250.0 : 0.0);
               if (var18 < var8) {
                  var8 = var18;
                  var6 = var12;
                  var7 = var11;
               }

               var11++;
            }
         }
      }

      if (var7 >= 0) {
         var3.targetedMineQueue.remove(var7);
         return var6;
      } else {
         return !var3.targetedMineQueue.isEmpty() ? var3.targetedMineQueue.remove(0) : null;
      }
   }

   public static List<ItemEntity> spawnPhysicalDrops(ServerLevel var0, BlockPos var1, List<ItemStack> var2) {
      ArrayList var3 = new ArrayList();
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         double var4 = var1.getX() + 0.5;
         double var6 = var1.getY() + 0.35;
         double var8 = var1.getZ() + 0.5;

         for (ItemStack var11 : var2) {
            if (var11 != null && !var11.isEmpty()) {
               double var12 = (var0.getRandom().nextDouble() - 0.5) * 0.14;
               double var14 = 0.15 + var0.getRandom().nextDouble() * 0.08;
               double var16 = (var0.getRandom().nextDouble() - 0.5) * 0.14;
               ItemEntity var18 = new ItemEntity(var0, var4, var6, var8, var11.copy(), var12, var14, var16);
               var18.setPickUpDelay(10);
               var0.addFreshEntity(var18);
               var3.add(var18);
            }
         }

         return var3;
      } else {
         return var3;
      }
   }

   private void tickCollectDrops(BoryaEntity var1, ServerLevel var2, AddonBoryaState.Data var3) {
      Iterator var4 = this.spawnedDropIds.iterator();

      while (var4.hasNext()) {
         UUID var5 = (UUID)var4.next();
         if (!(
            var2.getEntity(var5) instanceof ItemEntity var7 && var7.isAlive() && !var7.getItem().isEmpty() && !(var1.distanceToSqr(var7) > 256.0)
         )) {
            var4.remove();
         }
      }

      if (this.pickupTarget == null
         || !this.pickupTarget.isAlive()
         || this.pickupTarget.getItem().isEmpty()
         || !this.spawnedDropIds.contains(this.pickupTarget.getUUID())) {
         this.pickupTarget = null;
         this.pickupTicks = 0;
         double var12 = Double.MAX_VALUE;

         for (UUID var8 : this.spawnedDropIds) {
            if (var2.getEntity(var8) instanceof ItemEntity var9 && var9.isAlive() && !var9.getItem().isEmpty()) {
               double var16 = var1.distanceToSqr(var9);
               if (var16 < var12) {
                  var12 = var16;
                  this.pickupTarget = var9;
               }
            }
         }

         if (this.pickupTarget == null) {
            this.collectingDrops = false;
            if (var3.targetedMineQueue.isEmpty()) {
               this.finishOrDeliver(var1, var3);
            }

            return;
         }
      }

      double var13 = var1.distanceToSqr(this.pickupTarget);
      if (var13 <= 3.24) {
         if (this.pickupTarget.hasPickUpDelay() && this.pickupTicks < 14) {
            this.pickupTicks++;
            var1.getNavigation().stop();
            var1.getLookControl().setLookAt(this.pickupTarget, 20.0F, 20.0F);
         } else {
            ItemStack var15 = this.pickupTarget.getItem().copy();
            var1.take(this.pickupTarget, var15.getCount());
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.55F, 1.25F);
            this.spawnedDropIds.remove(this.pickupTarget.getUUID());
            this.pickupTarget.discard();
            this.pickupTarget = null;
            this.pickupTicks = 0;
            if (!var15.isEmpty()) {
               if (var3.targetedMineDeliverTo != null) {
                  var3.targetedMineCollected.add(var15);
               } else {
                  AddonBoryaState.stowOrDrop(var1, var15);
               }
            }
         }
      } else if (++this.pickupTicks > 70) {
         this.spawnedDropIds.remove(this.pickupTarget.getUUID());
         this.pickupTarget = null;
         this.pickupTicks = 0;
      } else {
         if (this.repathCooldown <= 0) {
            var1.getNavigation().moveTo(this.pickupTarget, 1.18);
            this.repathCooldown = 8;
         }

         var1.getLookControl().setLookAt(this.pickupTarget, 20.0F, 20.0F);
      }
   }

   private void finishOrDeliver(BoryaEntity var1, AddonBoryaState.Data var2) {
      this.restoreSwappedTool(var1);
      if (var2.targetedMineDeliverTo != null && this.expectedDroppedCount > 0 && !this.minedItemTypes.isEmpty() && var1.bag() != null) {
         int var3 = 0;

         for (ItemStack var5 : var2.targetedMineCollected) {
            if (var5 != null && !var5.isEmpty()) {
               var3 += var5.getCount();
            }
         }

         int var11 = this.expectedDroppedCount - var3;
         if (var11 > 0) {
            Container var13 = var1.bag();
            int var6 = var13.getContainerSize();

            for (int var7 = 0; var7 < var6 && var11 > 0; var7++) {
               ItemStack var8 = var13.getItem(var7);
               if (!var8.isEmpty() && this.minedItemTypes.contains(var8.getItem())) {
                  int var9 = Math.min(var11, var8.getCount());
                  var2.targetedMineCollected.add(var8.split(var9));
                  if (var8.isEmpty()) {
                     var13.setItem(var7, ItemStack.EMPTY);
                  }

                  var11 -= var9;
               }
            }

            var13.setChanged();
         }
      }

      if (var2.targetedMineDeliverTo != null && !var2.targetedMineCollected.isEmpty()) {
         this.delivering = true;
         this.deliverTicks = 0;
         this.repathCooldown = 0;
         AddonBoryaState.setStatus(var1, "Несёт добычу тебе", Items.COAL);
      } else {
         boolean var10 = BoryaSmartMineHelper.isAutoAssistActive(var1);
         BoryaSmartMineHelper.clearAutoAssist(var1);
         if (this.minedCount > 0) {
            String var12 = var10 ? "Вот, помог докопать!" : "Готово, добыл все что просил!";
            AddonSpeech.speakExact(var1, var12, "радость", 9, (String)null, (Vec3)null);
            if (var1.level() instanceof ServerLevel var14) {
               BoryaReactionAnimHelper.playEmote(var1, var14, 15, 40);
            }
         }

         var2.targetedMineQueue.clear();
         AddonBoryaState.stopOrder(var1);
         maybeRestoreFollowAfterMine(var1);
      }
   }

   private static BlockPos findStandPosNearBlock(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      BlockPos var3 = var2;

      for (int var4 = 0; var4 <= 5; var4++) {
         BlockPos var5 = var2.below(var4);
         BlockState var6 = var0.getBlockState(var5.below());
         if (!var6.isAir()
            && var6.isSolidRender(var0, var5.below())
            && !var6.is(BlockTags.LOGS)
            && !var6.is(BlockTags.LEAVES)) {
            var3 = var5;
            break;
         }
      }

      BlockPos var14 = null;
      double var15 = Double.MAX_VALUE;

      for (Direction var8 : Plane.HORIZONTAL) {
         for (int var9 = -1; var9 <= 1; var9++) {
            BlockPos var10 = var3.relative(var8).above(var9);
            BlockState var11 = var0.getBlockState(var10.below());
            if (var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty()
               && var0.getBlockState(var10.above()).getCollisionShape(var0, var10.above()).isEmpty()
               && !var11.getCollisionShape(var0, var10.below()).isEmpty()
               && !var11.is(BlockTags.FENCES)
               && !var11.is(BlockTags.WALLS)
               && !var11.is(BlockTags.FENCE_GATES)) {
               double var12 = var1.distanceToSqr(var10.getX() + 0.5, var10.getY(), var10.getZ() + 0.5);
               if (var12 < var15) {
                  var15 = var12;
                  var14 = var10;
               }
            }
         }
      }

      return var14 != null ? var14 : var3;
   }

   private void tickDelivery(BoryaEntity var1, ServerLevel var2, AddonBoryaState.Data var3) {
      ServerPlayer var4 = var3.targetedMineDeliverTo != null ? var2.getServer().getPlayerList().getPlayer(var3.targetedMineDeliverTo) : null;
      if (var4 != null && var4.isAlive() && !var4.isSpectator() && var4.level() == var2 && ++this.deliverTicks <= 600) {
         double var17 = var1.distanceToSqr(var4);
         if (var17 <= 6.25) {
            var1.stop();
            var1.getNavigation().stop();
            var1.getLookControl().setLookAt(var4, 20.0F, 20.0F);
            var1.eyes().смотреть(var4.getEyePosition(), true);
            ArrayList var7 = new ArrayList();
            int var8 = 0;

            for (ItemStack var10 : var3.targetedMineCollected) {
               if (var10 != null && !var10.isEmpty()) {
                  var8 += var10.getCount();
                  ItemStack var11 = var10.copy();

                  for (ItemStack var13 : var7) {
                     if (ItemStack.isSameItemSameComponents(var13, var11) && var13.getCount() < var13.getMaxStackSize()) {
                        int var14 = Math.min(var11.getCount(), var13.getMaxStackSize() - var13.getCount());
                        var13.grow(var14);
                        var11.shrink(var14);
                        if (var11.isEmpty()) {
                           break;
                        }
                     }
                  }

                  if (!var11.isEmpty()) {
                     var7.add(var11);
                  }
               }
            }

            var1.swing(InteractionHand.MAIN_HAND);
            Vec3 var18 = var1.getEyePosition().add(0.0, -0.25, 0.0);
            Vec3 var19 = var4.position().add(0.0, 0.9, 0.0).subtract(var18);
            double var20 = Math.max(0.01, var19.length());
            Vec3 var21 = var19.scale(1.0 / var20);

            for (ItemStack var15 : var7) {
               ItemEntity var16 = new ItemEntity(
                  var2, var18.x + var21.x * 0.45, var18.y, var18.z + var21.z * 0.45, var15
               );
               var16.setDeltaMovement(var21.x * 0.16, 0.12, var21.z * 0.16);
               var16.setPickUpDelay(6);
               var2.addFreshEntity(var16);
            }

            var3.targetedMineCollected.clear();
            var3.targetedMineDeliverTo = null;
            this.delivering = false;
            boolean var23 = BoryaSmartMineHelper.isAutoAssistActive(var1);
            BoryaSmartMineHelper.clearAutoAssist(var1);
            String var24 = var3.targetedMineLabel != null ? var3.targetedMineLabel : "добычу";
            BoryaReactionAnimHelper.playEmote(var1, var2, 15, 45);
            String var25 = var23 ? "Держи, помог добыть: " + var8 + "!" : "Держи, принес " + var24 + ", всего " + var8 + "!";
            AddonSpeech.speakExact(var1, var25, "радость", 9, (String)null, var4.getEyePosition());
            AddonBoryaState.stopOrder(var1);
            maybeRestoreFollowAfterMine(var1);
         } else {
            if (this.repathCooldown <= 0) {
               CoreBugFixHooks.navigateToWorkTarget(var1, var2, var4.blockPosition(), 1.22);
               this.repathCooldown = 8;
            }

            var1.getLookControl().setLookAt(var4, 20.0F, 20.0F);
         }
      } else {
         for (ItemStack var6 : var3.targetedMineCollected) {
            if (!var6.isEmpty()) {
               AddonBoryaState.stowOrDrop(var1, var6.copy());
            }
         }

         var3.targetedMineCollected.clear();
         var3.targetedMineDeliverTo = null;
         this.delivering = false;
         AddonBoryaState.stopOrder(var1);
         maybeRestoreFollowAfterMine(var1);
      }
   }

   private static void registerAimTarget(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockState var3) {
      AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
      var4.activeMineAimPos = var2.immutable();
      var4.activeMineAimState = var3;
      var4.activeMineAimUntilTick = var1.getGameTime() + 8L;
      var0.eyes().смотреть(Vec3.atCenterOf(var2), false);
   }

   private void restoreSwappedTool(BoryaEntity var1) {
      if (this.swappedBagSlot >= 0) {
         ItemStack var2 = var1.getMainHandItem().copy();
         Container var3 = var1.bag();
         ItemStack var4 = this.savedMain;
         boolean var5 = !this.swappedFromEmptyHand && var4.isEmpty() && var3 != null && this.swappedBagSlot < var3.getContainerSize();
         if (var5) {
            var4 = var3.getItem(this.swappedBagSlot).copy();
         }

         if (var1.getTarget() != null
            && (var2.getItem() instanceof SwordItem || var2.getItem() instanceof AxeItem)
            && (var4.getItem() instanceof PickaxeItem || var4.getItem() instanceof ShovelItem || var4.getItem() instanceof HoeItem)) {
            this.savedMain = ItemStack.EMPTY;
            this.swappedBagSlot = -1;
            this.swappedFromEmptyHand = false;
            return;
         }

         if (var5) {
            var3.setItem(this.swappedBagSlot, ItemStack.EMPTY);
            var3.setChanged();
         }

         if (!var2.isEmpty()) {
            if (var3 != null
               && this.swappedBagSlot < var3.getContainerSize()
               && var3.getItem(this.swappedBagSlot).isEmpty()
               && var3.canPlaceItem(this.swappedBagSlot, var2)) {
               var3.setItem(this.swappedBagSlot, var2);
               var3.setChanged();
            } else {
               AddonBoryaState.stowOrDrop(var1, var2);
            }
         }

         var1.setItemInHand(InteractionHand.MAIN_HAND, var4);
         this.savedMain = ItemStack.EMPTY;
         this.swappedBagSlot = -1;
         this.swappedFromEmptyHand = false;
      }
   }

   private static float toolScoreForBlock(ItemStack var0, BlockState var1, boolean var2, boolean var3, boolean var4) {
      if (!var0.isEmpty() && CoreBugFixHooks.canBoryaUseToolOrWeapon(var0)) {
         boolean var5 = var2 && var0.getItem() instanceof AxeItem
            || var3 && var0.getItem() instanceof ShovelItem
            || var4 && var0.getItem() instanceof HoeItem
            || !var2 && !var3 && !var4 && var0.getItem() instanceof PickaxeItem;
         boolean var6 = !var1.requiresCorrectToolForDrops() || var0.isCorrectToolForDrops(var1);
         if (!var5 && !var0.isCorrectToolForDrops(var1)) {
            return 0.0F;
         }

         float var7 = var0.getDestroySpeed(var1);
         return (var6 ? 100.0F : 0.0F) + var7;
      } else {
         return 0.0F;
      }
   }

   private void swapBestToolFor(BoryaEntity var1, BlockState var2) {
      this.restoreSwappedTool(var1);
      boolean var3 = var2.is(BlockTags.MINEABLE_WITH_AXE);
      boolean var4 = var2.is(BlockTags.MINEABLE_WITH_SHOVEL);
      boolean var5 = var2.is(BlockTags.MINEABLE_WITH_HOE);
      ItemStack var6 = var1.getMainHandItem();
      float var7 = toolScoreForBlock(var6, var2, var3, var4, var5);
      Container var8 = var1.bag();
      int var9 = -1;

      for (int var10 = 0; var10 < var8.getContainerSize(); var10++) {
         ItemStack var11 = var8.getItem(var10);
         float var12 = toolScoreForBlock(var11, var2, var3, var4, var5);
         if (var12 > var7) {
            var7 = var12;
            var9 = var10;
         }
      }

      if (var9 >= 0) {
         ItemStack var15 = var8.getItem(var9).copy();
         ItemStack var16 = var6.copy();
         if (var16.isEmpty()) {
            var8.setItem(var9, ItemStack.EMPTY);
            var8.setChanged();
            var1.setItemInHand(InteractionHand.MAIN_HAND, var15);
            this.savedMain = ItemStack.EMPTY;
            this.swappedBagSlot = var9;
            this.swappedFromEmptyHand = true;
         } else if (var9 < AddonBoryaState.mainBagLimit(var8) && var8.canPlaceItem(var9, var16)) {
            var8.setItem(var9, var16);
            var8.setChanged();
            var1.setItemInHand(InteractionHand.MAIN_HAND, var15);
            this.savedMain = ItemStack.EMPTY;
            this.swappedBagSlot = var9;
            this.swappedFromEmptyHand = false;
         } else {
            int var17 = AddonBoryaState.mainBagLimit(var8);
            int var13 = -1;

            for (int var14 = 0; var14 < var17; var14++) {
               if (var8.getItem(var14).isEmpty() && var8.canPlaceItem(var14, var16)) {
                  var13 = var14;
                  break;
               }
            }

            if (var13 >= 0) {
               var8.setItem(var9, ItemStack.EMPTY);
               var8.setItem(var13, var16);
               var8.setChanged();
               var1.setItemInHand(InteractionHand.MAIN_HAND, var15);
               this.savedMain = ItemStack.EMPTY;
               this.swappedBagSlot = var13;
               this.swappedFromEmptyHand = false;
            } else {
               this.savedMain = var16;
               var8.setItem(var9, ItemStack.EMPTY);
               var8.setChanged();
               var1.setItemInHand(InteractionHand.MAIN_HAND, var15);
               this.swappedBagSlot = var9;
               this.swappedFromEmptyHand = false;
            }
         }
      }
   }

   public static boolean isSafeToMineBlock(ServerLevel var0, BoryaEntity var1, BlockPos var2, BlockState var3) {
      if (var2 == null
         || !var0.isLoaded(var2)
         || var3 == null
         || var3.isAir()
         || var3.getDestroySpeed(var0, var2) < 0.0F
         || !var0.getFluidState(var2).isEmpty()) {
         return false;
      }

      if (isAlwaysProtectedBlock(var0, var2, var3)) {
         return false;
      }

      BlockState var4 = var0.getBlockState(var2.above());
      if (isAlwaysProtectedBlock(var0, var2.above(), var4)) {
         return false;
      }

      if (var4.getBlock() instanceof FallingBlock) {
         return false;
      }

      if (!var0.getFluidState(var2.above()).isEmpty()) {
         return false;
      }

      for (Direction var8 : Direction.values()) {
         BlockPos var9 = var2.relative(var8);
         if (var0.getFluidState(var9).is(FluidTags.LAVA)) {
            return false;
         }

         if (var3.is(Blocks.OBSIDIAN) && var0.getBlockState(var9).is(Blocks.NETHER_PORTAL)) {
            return false;
         }
      }

      if (var1 != null && var2.equals(var1.blockPosition().below())) {
         boolean var10 = false;

         for (int var11 = 1; var11 <= 3; var11++) {
            BlockPos var12 = var2.below(var11);
            if (var0.getFluidState(var12).is(FluidTags.LAVA)) {
               return false;
            }

            if (!var0.getBlockState(var12).getCollisionShape(var0, var12).isEmpty()) {
               var10 = true;
               break;
            }
         }

         if (!var10) {
            return false;
         }
      }

      return true;
   }

   public static boolean isAlwaysProtectedBlock(ServerLevel var0, BlockPos var1, BlockState var2) {
      if (var2 == null || var2.isAir()) {
         return false;
      } else if (var0.getBlockEntity(var1) != null) {
         return true;
      } else {
         Block var3 = var2.getBlock();
         if (var2.is(BlockTags.BEDS)
            || var2.is(BlockTags.DOORS)
            || var2.is(BlockTags.TRAPDOORS)
            || var2.is(BlockTags.FENCES)
            || var2.is(BlockTags.FENCE_GATES)
            || var2.is(BlockTags.WALLS)
            || var2.is(BlockTags.SIGNS)
            || var2.is(BlockTags.BANNERS)
            || var2.is(BlockTags.CAMPFIRES)
            || var2.is(BlockTags.ANVIL)
            || var2.is(BlockTags.RAILS)
            || var2.is(BlockTags.BUTTONS)
            || var2.is(BlockTags.PRESSURE_PLATES)
            || var2.is(BlockTags.SHULKER_BOXES)
            || var2.is(BlockTags.WOOL_CARPETS)
            || var2.is(BlockTags.CANDLES)
            || var2.is(BlockTags.FLOWER_POTS)) {
            return true;
         } else if (var3 != Blocks.CRAFTING_TABLE
            && var3 != Blocks.SMITHING_TABLE
            && var3 != Blocks.GRINDSTONE
            && var3 != Blocks.STONECUTTER
            && var3 != Blocks.LOOM
            && var3 != Blocks.CARTOGRAPHY_TABLE
            && var3 != Blocks.FLETCHING_TABLE
            && var3 != Blocks.ENCHANTING_TABLE
            && var3 != Blocks.BREWING_STAND
            && var3 != Blocks.CAULDRON
            && var3 != Blocks.WATER_CAULDRON
            && var3 != Blocks.LAVA_CAULDRON
            && var3 != Blocks.COMPOSTER
            && var3 != Blocks.NOTE_BLOCK
            && var3 != Blocks.JUKEBOX
            && var3 != Blocks.TORCH
            && var3 != Blocks.WALL_TORCH
            && var3 != Blocks.SOUL_TORCH
            && var3 != Blocks.SOUL_WALL_TORCH
            && var3 != Blocks.LANTERN
            && var3 != Blocks.SOUL_LANTERN
            && var3 != Blocks.LADDER
            && var3 != Blocks.SCAFFOLDING
            && var3 != Blocks.BOOKSHELF
            && var3 != Blocks.CHISELED_BOOKSHELF
            && var3 != Blocks.BELL
            && var3 != Blocks.LEVER
            && var3 != Blocks.REDSTONE_TORCH
            && var3 != Blocks.REDSTONE_WALL_TORCH
            && var3 != Blocks.REDSTONE_LAMP
            && var3 != Blocks.PISTON
            && var3 != Blocks.STICKY_PISTON
            && var3 != Blocks.OBSERVER
            && var3 != Blocks.REPEATER
            && var3 != Blocks.COMPARATOR
            && var3 != Blocks.NETHER_PORTAL
            && var3 != Blocks.END_PORTAL
            && var3 != Blocks.END_PORTAL_FRAME
            && var3 != Blocks.FARMLAND
            && var3 != Blocks.LODESTONE
            && var3 != Blocks.RESPAWN_ANCHOR
            && var3 != Blocks.DRAGON_EGG
            && var3 != Blocks.CAKE
            && var3 != Blocks.TNT
            && var3 != Blocks.SPAWNER
            && var3 != Blocks.BEACON
            && var3 != Blocks.CONDUIT
            && var3 != Blocks.END_GATEWAY
            && var3 != Blocks.REINFORCED_DEEPSLATE) {
            String var4 = BuiltInRegistries.BLOCK.getKey(var3).getPath();
            return var4.contains("glass")
               || var4.contains("furnace")
               || var4.contains("chest")
               || var4.contains("barrel")
               || var4.contains("hopper")
               || var4.contains("dispenser")
               || var4.contains("dropper")
               || var4.contains("smoker")
               || var4.contains("bed")
               || var4.contains("door")
               || var4.contains("lantern")
               || var4.contains("sign");
         } else {
            return true;
         }
      }
   }

   public static boolean isProtectedHouseBlock(ServerLevel var0, BoryaEntity var1, BlockPos var2, boolean var3) {
      BlockState var4 = var0.getBlockState(var2);
      if (isAlwaysProtectedBlock(var0, var2, var4)) {
         return true;
      } else if (!var3) {
         return isNearHome(var1, var2) ? true : isBuiltMaterial(var4);
      } else {
         return isNearHome(var1, var2) && isBuiltMaterial(var4);
      }
   }

   public static boolean isBuiltMaterial(BlockState var0) {
      if (!var0.is(BlockTags.PLANKS)
         && !var0.is(BlockTags.STAIRS)
         && !var0.is(BlockTags.SLABS)
         && !var0.is(BlockTags.WOOL)
         && !var0.is(BlockTags.TERRACOTTA)) {
         String var1 = BuiltInRegistries.BLOCK.getKey(var0.getBlock()).getPath();
         return var1.contains("bricks")
            || var1.contains("concrete")
            || var1.contains("polished_")
            || var1.contains("smooth_")
            || var1.contains("chiseled_")
            || var1.contains("stripped_")
            || var1.endsWith("_wood")
            || var1.endsWith("_hyphae");
      } else {
         return true;
      }
   }

   public static boolean isNearHome(BoryaEntity var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         HomeMemory.Дом var2 = var0.дом().дом();
         if (var2 == null) {
            return false;
         }

         if (BoryaBed.вДоме(var2, var1)) {
            return true;
         }

         double var3 = Math.abs(var1.getX() + 0.5 - var2.x());
         double var5 = Math.abs(var1.getZ() + 0.5 - var2.z());
         if (var1.getY() >= var2.низ() - 1 && var1.getY() <= var2.верх() + 3 && var3 <= 10.0 && var5 <= 10.0) {
            for (byte var7 = -2; var7 <= 2; var7 += 2) {
               for (byte var8 = -2; var8 <= 2; var8 += 2) {
                  if (BoryaBed.вДоме(var2, var1.offset(var7, 0, var8))) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isNaturalTreeLog(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      BlockState var3 = var0.getBlockState(var2);
      if (!var3.is(BlockTags.LOGS)) {
         return false;
      }

      if (isProtectedHouseBlock(var0, var1, var2, false)) {
         return false;
      }

      for (int var4 = -2; var4 <= 2; var4++) {
         for (int var5 = -1; var5 <= 2; var5++) {
            for (int var6 = -2; var6 <= 2; var6++) {
               if (var4 != 0 || var5 != 0 || var6 != 0) {
                  BlockPos var7 = var2.offset(var4, var5, var6);
                  BlockState var8 = var0.getBlockState(var7);
                  if (!var8.isAir()
                     && !var8.is(BlockTags.LOGS)
                     && !var8.is(BlockTags.LEAVES)
                     && (isAlwaysProtectedBlock(var0, var7, var8) || isBuiltMaterial(var8))) {
                     return false;
                  }
               }
            }
         }
      }

      BlockPos var11 = var2;

      for (int var12 = 1; var12 <= 24; var12++) {
         BlockPos var14 = var11.above();
         if (var0.getBlockState(var14).is(BlockTags.LOGS)) {
            var11 = var14;
         } else {
            BlockPos var16 = null;

            for (int var18 = -1; var18 <= 1 && var16 == null; var18++) {
               for (int var9 = -1; var9 <= 1 && var16 == null; var9++) {
                  if (var18 != 0 || var9 != 0) {
                     BlockPos var10 = var11.offset(var18, 1, var9);
                     if (var0.getBlockState(var10).is(BlockTags.LOGS)) {
                        var16 = var10;
                     }
                  }
               }
            }

            if (var16 == null) {
               break;
            }

            var11 = var16;
         }
      }

      for (int var13 = 0; var13 <= 6; var13++) {
         for (int var15 = -3; var15 <= 3; var15++) {
            for (int var17 = -3; var17 <= 3; var17++) {
               if (var0.getBlockState(var11.offset(var15, var13, var17)).is(BlockTags.LEAVES)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static List<BlockPos> findSafeResourceBlocks(
      ServerLevel var0, BoryaEntity var1, BlockPos var2, int var3, Predicate<BlockState> var4, int var5, boolean var6
   ) {
      int var7 = var6 ? 4 : 16;
      int var8 = var6 ? 7 : 12;
      ArrayList var9 = new ArrayList();

      for (BlockPos var11 : BlockPos.betweenClosed(var2.offset(-var3, -var7, -var3), var2.offset(var3, var8, var3))) {
         if (var0.isLoaded(var11)) {
            BlockState var12 = var0.getBlockState(var11);
            if (var4.test(var12) && (var6 ? isNaturalTreeLog(var0, var1, var11) : !isProtectedHouseBlock(var0, var1, var11, false))) {
               var9.add(var11.immutable());
            }
         }
      }

      if (var9.isEmpty()) {
         return List.of();
      }

      var9.sort(Comparator.comparingDouble(var3x -> {
         if (!var6) {
            double var11x = var3x.distSqr(var2);
            BlockPos var12x = var3x.above();
            boolean var7x = !var0.getFluidState(var12x).isEmpty();
            boolean var13 = !var0.getBlockState(var12x).isAir() && !var7x;
            return var11x + (var7x ? 180.0 : (var13 ? 60.0 : 0.0));
         } else {
            double var4x = var3x.getX() - var2.getX();
            double var6x = var3x.getZ() - var2.getZ();
            double var8x = Math.abs(var3x.getY() - var2.getY()) * 24.0;
            boolean var10 = !var0.getBlockState(var3x.below()).is(BlockTags.LOGS);
            return var4x * var4x + var6x * var6x + var8x + (var10 ? 0.0 : 18.0);
         }
      }));
      ArrayList var21 = new ArrayList();
      HashSet var22 = new HashSet();
      Predicate var23 = var4x -> {
         BlockState var5x = var0.getBlockState(var4x);
         if (!var4.test(var5x)) {
            return false;
         } else {
            return var6 ? isNaturalTreeLog(var0, var1, var4x) : !isProtectedHouseBlock(var0, var1, var4x, false);
         }
      };

      for (BlockPos var14 : var9) {
         if (var21.size() >= var5) {
            break;
         }

         if (!var22.contains(var14)) {
            int var15 = var5 - var21.size();
            int var16 = var14.getY() + 4;
            Predicate var17 = var6 ? var2x -> var2x.getY() <= var16 && var23.test(var2x) : var23;
            List var18 = expandSafeVein(var0, var14, var17, var15);
            if (var6) {
               var18.sort(Comparator.comparingInt(Vec3i::getY));
            }

            for (BlockPos var20 : var18) {
               if (var22.add(var20)) {
                  var21.add(var20);
                  if (var21.size() >= var5) {
                     break;
                  }
               }
            }
         }
      }

      return var21;
   }

   public static List<BlockPos> expandSafeVein(ServerLevel var0, BlockPos var1, Predicate<BlockPos> var2, int var3) {
      ArrayList var4 = new ArrayList();
      HashSet var5 = new HashSet();
      ArrayDeque var6 = new ArrayDeque();
      BlockPos var7 = var1.immutable();
      var6.add(var7);
      var5.add(var7);

      while (!var6.isEmpty() && var4.size() < var3) {
         BlockPos var8 = (BlockPos)var6.poll();
         if (var2.test(var8)) {
            var4.add(var8);

            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var10 = -1; var10 <= 1; var10++) {
                  for (int var11 = -1; var11 <= 1; var11++) {
                     if (var9 != 0 || var10 != 0 || var11 != 0) {
                        BlockPos var12 = var8.offset(var9, var10, var11).immutable();
                        if (var5.add(var12) && var2.test(var12)) {
                           var6.add(var12);
                        }
                     }
                  }
               }
            }
         }
      }

      return var4;
   }

   public static List<BlockPos> expandVein(ServerLevel var0, BlockPos var1, Predicate<BlockState> var2, int var3) {
      return expandSafeVein(var0, var1, var2x -> var2.test(var0.getBlockState(var2x)) && !isAlwaysProtectedBlock(var0, var2x, var0.getBlockState(var2x)), var3);
   }

   public static BlockPos findNearestMatchingBlock(ServerLevel var0, BlockPos var1, int var2, Predicate<BlockState> var3) {
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (BlockPos var8 : BlockPos.betweenClosed(var1.offset(-var2, -6, -var2), var1.offset(var2, 8, var2))) {
         if (var0.isLoaded(var8)) {
            BlockState var9 = var0.getBlockState(var8);
            if (var3.test(var9) && !isAlwaysProtectedBlock(var0, var8, var9)) {
               double var10 = var8.distSqr(var1);
               if (var10 < var5) {
                  var5 = var10;
                  var4 = var8.immutable();
               }
            }
         }
      }

      return var4;
   }

   public static boolean isAnyOre(BlockState var0) {
      Block var1 = var0.getBlock();
      return var0.is(BlockTags.COAL_ORES)
         || var0.is(BlockTags.IRON_ORES)
         || var0.is(BlockTags.COPPER_ORES)
         || var0.is(BlockTags.GOLD_ORES)
         || var0.is(BlockTags.REDSTONE_ORES)
         || var0.is(BlockTags.LAPIS_ORES)
         || var0.is(BlockTags.DIAMOND_ORES)
         || var0.is(BlockTags.EMERALD_ORES)
         || var1 == Blocks.NETHER_QUARTZ_ORE
         || var1 == Blocks.ANCIENT_DEBRIS;
   }
}
