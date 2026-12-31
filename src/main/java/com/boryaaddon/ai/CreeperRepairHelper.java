package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.server.MinecraftServer;

public final class CreeperRepairHelper {
   private static final int MAX_TRACKED_PER_DIM = 4096;
   private static final Random RNG = new Random();
   private static final Map<ResourceKey<Level>, LinkedHashMap<BlockPos, BlockState>> PLAYER_BLOCKS = new ConcurrentHashMap<>();
   private static final Map<UUID, CreeperRepairHelper.PendingBlast> PENDING_BLASTS = new ConcurrentHashMap<>();
   private static final Map<UUID, CreeperRepairHelper.RepairJob> ACTIVE_REPAIRS = new ConcurrentHashMap<>();
   private static final String[] APOLOGY_LINES = new String[]{
      "Ой нет! Это же из-за меня крипер твой дом разнёс! Прости пожалуйста, сейчас соберу все вещи и помогу починить!",
      "Вот я растяпа, не уберёг твою постройку от крипера! Прости меня, уже бегу собирать ресурсы и заделывать дыру!",
      "Прости! Не успел отвести крипера подальше! Сейчас подберу всё, что выпало, и помогу восстановить!"
   };
   private static final String[] PLAYER_HELPING_LINES = new String[]{
      "Спасибо, что чинишь вместе со мной, вдвоём быстрее справимся!", "Прости ещё раз, я стараюсь всё аккуратно поставить на место!"
   };
   private static final String[] DONE_FULL_LINES = new String[]{
      "Фух, всё залатал! Прости ещё раз, в следующий раз крипера близко не подпущу!", "Готово, почти как новенькое! Обещаю быть аккуратнее с криперами!"
   };
   private static final String[] DONE_PARTIAL_LINES = new String[]{
      "Всё, что смог найти и скрафтить из твоих ресурсов, поставил обратно! На остальное блоков не хватило, прости меня!",
      "Поставил обратно все блоки, на которые хватило материалов! Осталось совсем чуть-чуть достроить, прости ещё раз!"
   };

   private CreeperRepairHelper() {
   }

   public static void clearAll() {
      PLAYER_BLOCKS.clear();
      PENDING_BLASTS.clear();
      ACTIVE_REPAIRS.clear();
   }

   public static boolean isRepairing(BoryaEntity var0) {
      return var0 != null && ACTIVE_REPAIRS.containsKey(var0.getUUID());
   }

   public static void cancelRepair(BoryaEntity var0) {
      if (var0 != null) {
         CreeperRepairHelper.RepairJob var1 = ACTIVE_REPAIRS.remove(var0.getUUID());
         if (var1 != null) {
            restoreSwappedHand(var0, var1);
         }

         PENDING_BLASTS.remove(var0.getUUID());
      }
   }

   public static void recordPlayerPlacedBlock(ServerLevel var0, BlockPos var1, BlockState var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.isAir()) {
         if (isSimpleRebuildable(var2)) {
            LinkedHashMap var3 = PLAYER_BLOCKS.computeIfAbsent(var0.dimension(), var0x -> new LinkedHashMap<BlockPos, BlockState>(256, 0.75F, true) {
               @Override
               protected boolean removeEldestEntry(Entry<BlockPos, BlockState> var1) {
                  return this.size() > 4096;
               }
            });
            synchronized (var3) {
               var3.put(var1.immutable(), var2);
            }
         }
      }
   }

   public static void recordPlayerBrokeBlock(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         LinkedHashMap var2 = PLAYER_BLOCKS.get(var0.dimension());
         if (var2 != null) {
            synchronized (var2) {
               var2.remove(var1);
            }
         }
      }
   }

   public static void onCreeperAboutToExplode(Creeper var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         BoryaEntity var19 = null;
         double var3 = 576.0;

         for (BoryaEntity var6 : var1.getEntitiesOfClass(BoryaEntity.class, var0.getBoundingBox().inflate(24.0), LivingEntity::isAlive)) {
            if (!var6.погиб() && !var6.вОбмороке() && !var6.isSleeping()) {
               boolean var7 = var0.getTarget() == var6 || var6.getTarget() == var0 || var6.distanceToSqr(var0) <= 576.0;
               if (var7) {
                  double var8 = var6.distanceToSqr(var0);
                  if (var8 < var3) {
                     var3 = var8;
                     var19 = var6;
                  }
               }
            }
         }

         if (var19 != null) {
            BlockPos var20 = var0.blockPosition();
            LinkedHashMap var21 = PLAYER_BLOCKS.get(var1.dimension());
            LinkedHashMap var22 = new LinkedHashMap();
            ArrayList var23 = new ArrayList();
            byte var9 = 5;

            for (int var10 = -3; var10 <= 4; var10++) {
               for (int var11 = -var9; var11 <= var9; var11++) {
                  for (int var12 = -var9; var12 <= var9; var12++) {
                     if (var11 * var11 + var10 * var10 + var12 * var12 <= var9 * var9 + 2) {
                        BlockPos var13 = var20.offset(var11, var10, var12);
                        BlockState var14 = var1.getBlockState(var13);
                        if (!var14.isAir()) {
                           if (var14.getBlock() instanceof ChestBlock || var14.getBlock() instanceof BarrelBlock) {
                              var23.add(var13.immutable());
                           } else if (isSimpleRebuildable(var14)) {
                              boolean var15 = false;
                              if (var21 != null) {
                                 synchronized (var21) {
                                    var15 = var21.containsKey(var13);
                                 }
                              }

                              boolean var16 = TargetedMineLogic.isNearHome(var19, var13);
                              if (var15 || var16 || isClearlyBuiltStructureBlock(var14)) {
                                 var22.put(var13.immutable(), var14);
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!var22.isEmpty() || !var23.isEmpty()) {
               PENDING_BLASTS.put(var19.getUUID(), new CreeperRepairHelper.PendingBlast(var20.immutable(), var1.getGameTime() + 3L, var22, var23));
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
         long var6 = var1.getGameTime();
         CreeperRepairHelper.PendingBlast var4 = PENDING_BLASTS.get(var0.getUUID());
         if (var4 != null && var6 >= var4.resolveAtTick) {
            PENDING_BLASTS.remove(var0.getUUID());
            evaluateAndStartRepair(var0, var1, var4, var6);
         }

         CreeperRepairHelper.RepairJob var5 = ACTIVE_REPAIRS.get(var0.getUUID());
         if (var5 != null) {
            if (var6 <= var5.expireAtTick
               && !BoryaPetHelper.isAnyPetSessionActive(var0)
               && !var0.isFallFlying()
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var6)
               && !PortalAndDimensionHelper.isEnteringPortal(var0)) {
               if (var0.getTarget() != null && var0.getTarget().isAlive() && var0.distanceToSqr(var0.getTarget()) < 64.0) {
                  restoreSwappedHand(var0, var5);
               } else {
                  switch (var5.phase) {
                     case COLLECT_DROPS:
                        tickCollectDrops(var0, var1, var5, var6, false);
                        break;
                     case FETCH_SUPPLY:
                        tickFetchSupply(var0, var1, var5, var6);
                        break;
                     case CRAFT_AT_TABLE:
                        tickCraftAtTable(var0, var1, var5, var6);
                        break;
                     case PLACE_BLOCKS:
                        tickPlaceBlocks(var0, var1, var5, var6);
                        break;
                     case FINAL_COLLECT:
                        tickCollectDrops(var0, var1, var5, var6, true);
                        break;
                     case PLACE_CHEST:
                        tickPlaceChest(var0, var1, var5, var6);
                        break;
                     case DEPOSIT_LOOT:
                        tickDepositLoot(var0, var1, var5, var6);
                  }
               }
            } else {
               restoreSwappedHand(var0, var5);
               ACTIVE_REPAIRS.remove(var0.getUUID());
            }
         }
      } else {
         CreeperRepairHelper.RepairJob var2 = var0 != null ? ACTIVE_REPAIRS.get(var0.getUUID()) : null;
         if (var2 != null) {
            restoreSwappedHand(var0, var2);
         }
      }
   }

   private static void evaluateAndStartRepair(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.PendingBlast var2, long var3) {
      ArrayList var5 = new ArrayList();

      for (Entry var7 : var2.beforeSnapshot.entrySet()) {
         BlockPos var8 = (BlockPos)var7.getKey();
         BlockState var9 = var1.getBlockState(var8);
         if (var9.isAir() || var9.canBeReplaced()) {
            var5.add(new CreeperRepairHelper.RepairTarget(var8, (BlockState)var7.getValue()));
         }
      }

      ArrayList var10 = new ArrayList();

      for (BlockPos var13 : var2.chestPositions) {
         BlockState var15 = var1.getBlockState(var13);
         if (var15.isAir() || var15.canBeReplaced()) {
            var10.add(var13);
         }
      }

      if (!var5.isEmpty() || !var10.isEmpty()) {
         var5.sort(
            Comparator.<CreeperRepairHelper.RepairTarget>comparingInt(var0x -> var0x.desiredState.is(Blocks.CRAFTING_TABLE) ? -1 : 0)
               .thenComparingInt(var0x -> var0x.pos.getY())
               .thenComparingDouble(var1x -> var1x.pos.distSqr(var2.center))
         );
         if (var5.size() > 36) {
            var5 = new ArrayList(var5.subList(0, 36));
         }

         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         CreeperRepairHelper.RepairJob var12 = ACTIVE_REPAIRS.remove(var0.getUUID());
         if (var12 != null) {
            restoreSwappedHand(var0, var12);
         }

         ACTIVE_REPAIRS.put(var0.getUUID(), new CreeperRepairHelper.RepairJob(var2.center, var5, var10, var3));
         var0.eyes().лицоРеплики(5, 5.0F);
         var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 0.78F, 0.8F);
         ServerPlayer var14 = findNearestPlayer(var1, var0, 26.0);
         Vec3 var16 = var14 != null ? var14.getEyePosition() : Vec3.atCenterOf(var2.center);
         AddonSpeech.speakExact(var0, APOLOGY_LINES[RNG.nextInt(APOLOGY_LINES.length)], "грусть", 5, null, var16);
      }
   }

   private static void tickCollectDrops(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3, boolean var5) {
      if (var3 < var2.collectUntilTick && countFreeBagSlots(var0) > 1) {
         if (var3 >= var2.nextCollectSweepTick) {
            var2.nextCollectSweepTick = var3 + 6L;
            AABB var6 = new AABB(var2.craterCenter).inflate(11.0, 5.0, 11.0);
            List var7 = var1.getEntitiesOfClass(ItemEntity.class, var6, var0x -> var0x.isAlive() && !var0x.getItem().isEmpty());
            if (var7.isEmpty()) {
               advanceAfterCollect(var0, var1, var2, var3, var5);
            } else {
               List var8 = new ArrayList(var7.size());

               for (ItemEntity var10 : var7) {
                  if (!var10.hasPickUpDelay()) {
                     var8.add(var10);
                  }
               }

               if (var8.isEmpty()) {
                  var8 = var7;
               }

               ItemEntity var17 = null;
               double var18 = Double.MAX_VALUE;

               for (ItemEntity var13 : var8) {
                  double var14 = var0.distanceToSqr(var13);
                  if (var14 < var18) {
                     var18 = var14;
                     var17 = var13;
                  }
               }

               if (var17 == null) {
                  advanceAfterCollect(var0, var1, var2, var3, var5);
               } else {
                  aimAtPoint(var0, var17.position().add(0.0, 0.25, 0.0));
                  if (var18 <= 3.8) {
                     ItemStack var19 = var17.getItem().copy();
                     int var20 = var19.getCount();
                     Item var21 = var19.getItem();
                     ItemStack var15 = insertIntoBag(var0, var19);
                     int var16 = var20 - (var15.isEmpty() ? 0 : var15.getCount());
                     if (var16 > 0) {
                        var2.rescuedTotalPicked += var16;
                        var2.rescuedCounts.merge(var21, var16, Integer::sum);
                        if (var15.isEmpty()) {
                           var17.discard();
                        } else {
                           var17.setItem(var15);
                        }

                        var0.swing(InteractionHand.MAIN_HAND);
                        var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.48F, 1.12F);
                     } else {
                        advanceAfterCollect(var0, var1, var2, var3, var5);
                     }
                  } else if (var3 % 6L == 0L) {
                     CoreBugFixHooks.navigateToWorkTarget(var0, var1, var17.blockPosition(), 1.24);
                  }
               }
            }
         }
      } else {
         advanceAfterCollect(var0, var1, var2, var3, var5);
      }
   }

   private static void advanceAfterCollect(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3, boolean var5) {
      if (!var5 && !var2.targets.isEmpty()) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
         var2.nextActionTick = var3 + 4L;
      } else {
         beginLootStoragePhase(var0, var1, var2, var3);
      }
   }

   private static void tickPlaceBlocks(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         Iterator var5 = var2.targets.iterator();

         while (var5.hasNext()) {
            CreeperRepairHelper.RepairTarget var6 = (CreeperRepairHelper.RepairTarget)var5.next();
            BlockState var7 = var1.getBlockState(var6.pos);
            if (!var7.isAir() && !var7.canBeReplaced()) {
               var5.remove();
               var2.playerHelpedCount++;
            }
         }

         if (var2.playerHelpedCount >= 2 && !var2.thankedPlayer) {
            var2.thankedPlayer = true;
            ServerPlayer var19 = findNearestPlayer(var1, var0, 16.0);
            if (var19 != null) {
               AddonSpeech.speakExact(var0, PLAYER_HELPING_LINES[RNG.nextInt(PLAYER_HELPING_LINES.length)], "радость", 9, null, var19.getEyePosition());
            }
         }

         if (var2.targets.isEmpty()) {
            restoreSwappedHand(var0, var2);
            startFinalCollectOrStore(var0, var1, var2, var3);
         } else {
            CreeperRepairHelper.RepairTarget var20 = null;
            int var21 = -1;

            for (int var8 = 0; var8 < var2.targets.size(); var8++) {
               CreeperRepairHelper.RepairTarget var9 = var2.targets.get(var8);
               if (findExactBlockSlot(var0, var9.desiredState.getBlock().asItem()) != -99) {
                  var20 = var9;
                  var21 = var8;
                  break;
               }
            }

            if (var20 == null) {
               for (CreeperRepairHelper.RepairTarget var26 : var2.targets) {
                  Item var10 = var26.desiredState.getBlock().asItem();
                  if (!var2.failedCrafts.contains(var10) && canFitResultInBag(var0, var10) && canHonestlyCraftInBag(var0, var10)) {
                     BlockPos var11 = findNearestCraftingTable(var1, var2.craterCenter, 14);
                     var2.activeCraft = new CreeperRepairHelper.CraftOrder(var10, var11);
                     var2.phase = CreeperRepairHelper.RepairPhase.CRAFT_AT_TABLE;
                     var2.nextActionTick = var3 + 2L;
                     restoreSwappedHand(var0, var2);
                     return;
                  }
               }
            }

            if (var20 == null && countFreeBagSlots(var0) > 0) {
               CreeperRepairHelper.SupplyFetch var23 = findSupplyInNearbyChests(var0, var1, var2);
               if (var23 != null) {
                  var2.activeFetch = var23;
                  var2.phase = CreeperRepairHelper.RepairPhase.FETCH_SUPPLY;
                  var2.nextActionTick = var3 + 2L;
                  restoreSwappedHand(var0, var2);
                  return;
               }
            }

            if (var20 == null) {
               for (int var24 = 0; var24 < var2.targets.size(); var24++) {
                  CreeperRepairHelper.RepairTarget var27 = var2.targets.get(var24);
                  if (findFamilySubstituteSlot(var0, var27.desiredState) != -99) {
                     var20 = var27;
                     var21 = var24;
                     break;
                  }
               }
            }

            if (var20 == null) {
               restoreSwappedHand(var0, var2);
               startFinalCollectOrStore(var0, var1, var2, var3);
            } else {
               Vec3 var25 = Vec3.atCenterOf(var20.pos);
               double var28 = var0.position().distanceToSqr(var25);
               if (var28 > 13.0) {
                  aimAtPoint(var0, var25);
                  if (var3 % 6L == 0L) {
                     CoreBugFixHooks.navigateToWorkTarget(var0, var1, var20.pos, 1.2);
                  }

                  var20.stuckTicks++;
                  if (var20.stuckTicks > 85) {
                     var2.targets.remove(var21);
                  }
               } else {
                  AABB var29 = new AABB(var20.pos);
                  if (var0.getBoundingBox().intersects(var29)) {
                     Vec3 var30 = var0.position().subtract(var25);
                     double var31 = Math.hypot(var30.x, var30.z);
                     double var15 = var31 < 0.05 ? 1.0 : var30.x / var31;
                     double var17 = var31 < 0.05 ? 0.0 : var30.z / var31;
                     var0.setDeltaMovement(var15 * 0.3, 0.34, var17 * 0.3);
                     var20.stuckTicks += 5;
                     if (var20.stuckTicks > 65) {
                        var2.targets.remove(var21);
                     }

                     var2.nextActionTick = var3 + 5L;
                  } else if (!var1.getEntitiesOfClass(ServerPlayer.class, var29, var0x -> var0x.isAlive() && !var0x.isSpectator()).isEmpty()) {
                     var20.stuckTicks += 4;
                     if (var20.stuckTicks > 65) {
                        var2.targets.remove(var21);
                     }

                     var2.nextActionTick = var3 + 8L;
                  } else if (!var20.desiredState.canSurvive(var1, var20.pos)) {
                     var20.stuckTicks += 10;
                     if (var20.stuckTicks > 40) {
                        var2.targets.remove(var21);
                     } else {
                        var2.targets.remove(var21);
                        var2.targets.add(var20);
                     }
                  } else {
                     int var12 = findExactBlockSlot(var0, var20.desiredState.getBlock().asItem());
                     if (var12 == -99) {
                        var12 = findFamilySubstituteSlot(var0, var20.desiredState);
                     }

                     if (var12 != -99) {
                        equipRealBlockInMainHand(var0, var2, var12);
                        var0.getNavigation().stop();
                        aimAtPoint(var0, var25);
                        if (var20.aimTicks < 4) {
                           var20.aimTicks++;
                        } else {
                           BlockState var13 = consumeRealBlockForTarget(var0, var2, var20.desiredState);
                           if (var13 == null) {
                              var2.targets.remove(var21);
                           } else {
                              var0.swing(InteractionHand.MAIN_HAND);
                              var1.setBlock(var20.pos, var13, 3);
                              recordPlayerPlacedBlock(var1, var20.pos, var13);
                              SoundType var14 = var13.getSoundType();
                              var1.playSound(
                                 null,
                                 var20.pos,
                                 var14.getPlaceSound(),
                                 SoundSource.BLOCKS,
                                 (var14.getVolume() + 1.0F) * 0.5F,
                                 var14.getPitch() * 0.88F
                              );
                              var1.sendParticles(
                                 new BlockParticleOption(ParticleTypes.BLOCK, var13), var25.x, var25.y, var25.z, 7, 0.25, 0.25, 0.25, 0.05
                              );
                              var2.targets.remove(var21);
                              var2.placedCount++;
                              var2.nextActionTick = var3 + 8L;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickFetchSupply(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      CreeperRepairHelper.SupplyFetch var5 = var2.activeFetch;
      if (var5 == null) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
      } else {
         Vec3 var6 = Vec3.atCenterOf(var5.chestPos);
         double var7 = var0.position().distanceToSqr(var6);
         aimAtPoint(var0, var6);
         double var9 = Math.abs(var0.getY() - var5.chestPos.getY());
         if (!(var7 > 13.0) && !(var9 > 1.85)) {
            var0.getNavigation().stop();
            Container var20 = ChestSortLogic.resolveContainer(var1, var5.chestPos);
            if (var20 != null) {
               int var12 = var5.amount;
               int var13 = 0;

               for (int var14 = 0; var14 < var20.getContainerSize() && var12 > 0; var14++) {
                  ItemStack var15 = var20.getItem(var14);
                  if (!var15.isEmpty() && var15.getItem() == var5.item) {
                     int var16 = Math.min(var12, var15.getCount());
                     ItemStack var17 = var15.copyWithCount(var16);
                     ItemStack var18 = insertIntoBag(var0, var17);
                     int var19 = var16 - (var18.isEmpty() ? 0 : var18.getCount());
                     if (var19 <= 0) {
                        break;
                     }

                     var15.shrink(var19);
                     if (var15.isEmpty()) {
                        var20.setItem(var14, ItemStack.EMPTY);
                     }

                     var12 -= var19;
                     var13 += var19;
                  }
               }

               if (var13 > 0) {
                  var20.setChanged();
                  var0.swing(InteractionHand.MAIN_HAND);
                  var1.playSound(null, var5.chestPos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.55F, 1.0F);
                  var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var6.x, var6.y + 0.65, var6.z, 3, 0.2, 0.15, 0.2, 0.02);
               } else {
                  var2.failedChests.add(var5.chestPos);
               }
            } else {
               var2.failedChests.add(var5.chestPos);
            }

            var2.activeFetch = null;
            var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            var2.nextActionTick = var3 + 6L;
         } else {
            if (var3 % 6L == 0L) {
               Vec3 var11 = CoreBugFixHooks.findAdjacentStandablePos(var0, var5.chestPos);
               CoreBugFixHooks.navigateToWorkTarget(var0, var1, BlockPos.containing(var11.x, var11.y, var11.z), 1.22);
            }

            var5.approachTicks++;
            if (var5.approachTicks > 80) {
               var2.failedChests.add(var5.chestPos);
               var2.activeFetch = null;
               var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            }
         }
      }
   }

   private static void tickCraftAtTable(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      CreeperRepairHelper.CraftOrder var5 = var2.activeCraft;
      if (var5 == null) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
      } else {
         if (var5.tablePos != null) {
            Vec3 var6 = Vec3.atCenterOf(var5.tablePos);
            double var7 = var0.position().distanceToSqr(var6);
            aimAtPoint(var0, var6);
            if (var7 > 13.0) {
               if (var3 % 6L == 0L) {
                  CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.tablePos, 1.22);
               }

               var5.approachTicks++;
               if (var5.approachTicks <= 75) {
                  return;
               }
            }

            var0.getNavigation().stop();
         }

         if (var5.workTicks < 6) {
            var5.workTicks++;
            if (var5.workTicks == 3) {
               var0.swing(InteractionHand.MAIN_HAND);
               var1.playSound(null, var0.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.55F, 1.15F);
            }
         } else {
            boolean var10 = executeHonestCraftInBag(var0, var5.desiredItem);
            if (var10) {
               var2.craftedCount++;
               var0.swing(InteractionHand.MAIN_HAND);
               Vec3 var11 = var5.tablePos != null ? Vec3.atCenterOf(var5.tablePos).add(0.0, 0.65, 0.0) : var0.getEyePosition();
               var1.playSound(null, var0.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.65F, 1.05F);
               var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var11.x, var11.y, var11.z, 5, 0.25, 0.2, 0.25, 0.02);
               if (!var2.announcedCraft) {
                  var2.announcedCraft = true;
                  ServerPlayer var8 = findNearestPlayer(var1, var0, 20.0);
                  Vec3 var9 = var8 != null ? var8.getEyePosition() : var11;
                  AddonSpeech.speakExact(var0, "Блоков не хватило, но я сейчас скрафчу из твоих материалов и дострою!", "спокойно", 9, null, var9);
               }
            } else {
               var2.failedCrafts.add(var5.desiredItem);
            }

            var2.activeCraft = null;
            var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            var2.nextActionTick = var3 + 5L;
         }
      }
   }

   private static void startFinalCollectOrStore(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      AABB var5 = new AABB(var2.craterCenter).inflate(11.0, 5.0, 11.0);
      List var6 = var1.getEntitiesOfClass(ItemEntity.class, var5, var0x -> var0x.isAlive() && !var0x.getItem().isEmpty());
      if (!var6.isEmpty() && countFreeBagSlots(var0) > 1) {
         var2.phase = CreeperRepairHelper.RepairPhase.FINAL_COLLECT;
         var2.collectUntilTick = var3 + 90L;
      } else {
         beginLootStoragePhase(var0, var1, var2, var3);
      }
   }

   private static void beginLootStoragePhase(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      boolean var5 = hasDepositableRescuedLoot(var0, var2);
      boolean var6 = !var2.destroyedChests.isEmpty();
      if (!var5 && !var6) {
         finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
      } else {
         BlockPos var7 = findNearbyChestWithSpace(var1, var2.craterCenter, 14);
         boolean var8 = var7 == null || var6 && hasRealChestOrWoodForChest(var0);
         if (var8) {
            BlockPos var9 = findChestPlacementSpot(var1, var2);
            if (var9 != null) {
               boolean var10 = countItemInBag(var0, Items.CHEST) > 0;
               boolean var11 = false;
               if (!var10 && canFitResultInBag(var0, Items.CHEST)) {
                  var11 = tryHonestlyCraftChestInBag(var0);
                  var10 = var11 && countItemInBag(var0, Items.CHEST) > 0;
               }

               if (var10) {
                  var2.targetChestPlacePos = var9;
                  var2.craftedNewChest = var11;
                  var2.chestPlaceAimTicks = 0;
                  var2.chestPlaceStuckTicks = 0;
                  var2.phase = CreeperRepairHelper.RepairPhase.PLACE_CHEST;
                  var2.nextActionTick = var3 + 4L;
                  if (var11) {
                     var1.playSound(null, var0.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.7F, 1.0F);
                     ServerPlayer var12 = findNearestPlayer(var1, var0, 24.0);
                     Vec3 var13 = var12 != null ? var12.getEyePosition() : Vec3.atCenterOf(var9);
                     AddonSpeech.speakExact(
                        var0, "Сундука рядом нет, скрафтил новый из досок! Сейчас поставлю и сложу туда всё, что выпало!", "радость", 9, null, var13
                     );
                  }

                  return;
               }
            }
         }

         if (var7 != null && var5) {
            var2.depositChestPos = var7;
            var2.depositStuckTicks = 0;
            var2.phase = CreeperRepairHelper.RepairPhase.DEPOSIT_LOOT;
            var2.nextActionTick = var3 + 4L;
         } else {
            if (var5) {
               finishRepair(
                  var0,
                  var1,
                  var2,
                  var2.targets.isEmpty(),
                  "Собрал всё, что выпало после взрыва, но дерева на сундук не хватило! Забери вещи у меня из рюкзака (Shift+ПКМ)!"
               );
            } else {
               finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
            }
         }
      }
   }

   private static void tickPlaceChest(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         BlockPos var5 = var2.targetChestPlacePos;
         if (var5 == null) {
            beginDepositOrFinish(var0, var1, var2, var3, null);
         } else {
            Vec3 var6 = Vec3.atCenterOf(var5);
            double var7 = var0.position().distanceToSqr(var6);
            if (var7 > 13.0) {
               aimAtPoint(var0, var6);
               if (var3 % 6L == 0L) {
                  var0.getNavigation().moveTo(var6.x, var5.getY(), var6.z, 1.22);
               }

               var2.chestPlaceStuckTicks++;
               if (var2.chestPlaceStuckTicks > 85) {
                  restoreSwappedHand(var0, var2);
                  beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
               }
            } else {
               AABB var9 = new AABB(var5);
               if (var0.getBoundingBox().intersects(var9)) {
                  Vec3 var17 = var0.position().subtract(var6);
                  double var18 = Math.hypot(var17.x, var17.z);
                  double var20 = var18 < 0.05 ? 1.0 : var17.x / var18;
                  double var15 = var18 < 0.05 ? 0.0 : var17.z / var18;
                  var0.setDeltaMovement(var20 * 0.3, 0.34, var15 * 0.3);
                  var2.chestPlaceStuckTicks += 5;
                  if (var2.chestPlaceStuckTicks > 85) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  }

                  var2.nextActionTick = var3 + 5L;
               } else if (!var1.getEntitiesOfClass(ServerPlayer.class, var9, var0x -> var0x.isAlive() && !var0x.isSpectator()).isEmpty()) {
                  var2.chestPlaceStuckTicks += 5;
                  if (var2.chestPlaceStuckTicks > 85) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  }

                  var2.nextActionTick = var3 + 6L;
               } else {
                  int var10 = findExactBlockSlot(var0, Items.CHEST);
                  if (var10 == -99) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  } else {
                     equipRealBlockInMainHand(var0, var2, var10);
                     var0.getNavigation().stop();
                     aimAtPoint(var0, var6);
                     if (var2.chestPlaceAimTicks < 5) {
                        var2.chestPlaceAimTicks++;
                     } else {
                        BlockState var11 = var1.getBlockState(var5);
                        if (!var11.isAir() && !var11.canBeReplaced()) {
                           BlockPos var19 = findChestPlacementSpot(var1, var2);
                           if (var19 == null) {
                              restoreSwappedHand(var0, var2);
                              beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                           } else {
                              var2.targetChestPlacePos = var19;
                              var2.chestPlaceAimTicks = 0;
                           }
                        } else if (!consumeOneItemFromHandOrBag(var0, var2, Items.CHEST)) {
                           restoreSwappedHand(var0, var2);
                           beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                        } else {
                           Direction var12 = var0.getDirection().getOpposite();
                           BlockState var13 = Blocks.CHEST.defaultBlockState();
                           if (var13.hasProperty(ChestBlock.FACING)) {
                              var13 = (BlockState)var13.setValue(ChestBlock.FACING, var12);
                           }

                           var0.swing(InteractionHand.MAIN_HAND);
                           var1.setBlock(var5, var13, 3);
                           var1.playSound(null, var5, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.85F, 0.92F);
                           var1.sendParticles(
                              new BlockParticleOption(ParticleTypes.BLOCK, var13), var6.x, var6.y, var6.z, 8, 0.28, 0.28, 0.28, 0.05
                           );
                           var2.placedNewChest = true;
                           restoreSwappedHand(var0, var2);
                           beginDepositOrFinish(var0, var1, var2, var3, var5);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void beginDepositOrFinish(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3, BlockPos var5) {
      if (var5 != null && hasDepositableRescuedLoot(var0, var2)) {
         var2.depositChestPos = var5;
         var2.depositStuckTicks = 0;
         var2.phase = CreeperRepairHelper.RepairPhase.DEPOSIT_LOOT;
         var2.nextActionTick = var3 + 5L;
      } else {
         finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
      }
   }

   private static void tickDepositLoot(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         BlockPos var5 = var2.depositChestPos;
         if (var5 == null) {
            finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
         } else {
            Vec3 var6 = Vec3.atCenterOf(var5);
            double var7 = var0.position().distanceToSqr(var6);
            aimAtPoint(var0, var6);
            double var9 = Math.abs(var0.getY() - var5.getY());
            if (!(var7 > 13.0) && !(var9 > 1.85)) {
               var0.getNavigation().stop();
               Container var13 = ChestSortLogic.resolveContainer(var1, var5);
               if (var13 != null) {
                  int var12 = depositRescuedLootIntoChest(var0, var2, var13);
                  if (var12 > 0) {
                     var2.depositedStacks += var12;
                     var13.setChanged();
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.playSound(null, var5, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.65F, 1.02F);
                     var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var6.x, var6.y + 0.65, var6.z, 6, 0.28, 0.2, 0.28, 0.02);
                  }
               }

               String var14 = null;
               if (var2.depositedStacks > 0) {
                  if (var2.craftedNewChest) {
                     var14 = "Починил всё, что мог, скрафтил сундук из досок и аккуратно сложил туда все спасённые вещи!";
                  } else if (var2.placedNewChest) {
                     var14 = "Поставил сундук обратно и сложил туда все уцелевшие ресурсы! Прости ещё раз за крипера!";
                  } else {
                     var14 = "Всё починил и сложил выпавшие вещи в ближайший сундук! Обещаю быть осторожнее с криперами!";
                  }
               }

               finishRepair(var0, var1, var2, var2.targets.isEmpty(), var14);
            } else {
               if (var3 % 6L == 0L) {
                  Vec3 var11 = CoreBugFixHooks.findAdjacentStandablePos(var0, var5);
                  var0.getNavigation().moveTo(var11.x, var11.y, var11.z, 1.2);
               }

               var2.depositStuckTicks++;
               if (var2.depositStuckTicks > 85) {
                  finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
               }
            }
         }
      }
   }

   private static void finishRepair(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2, boolean var3, String var4) {
      restoreSwappedHand(var0, var2);
      ACTIVE_REPAIRS.remove(var0.getUUID());
      ServerPlayer var5 = findNearestPlayer(var1, var0, 26.0);
      Vec3 var6 = var5 != null ? var5.getEyePosition() : Vec3.atCenterOf(var2.craterCenter);
      if (var4 != null && !var4.isEmpty()) {
         var0.eyes().лицоРеплики(9, 4.0F);
         AddonSpeech.speakExact(var0, var4, "радость", 9, null, var6);
      } else if (var3) {
         var0.eyes().лицоРеплики(9, 4.0F);
         AddonSpeech.speakExact(var0, DONE_FULL_LINES[RNG.nextInt(DONE_FULL_LINES.length)], "радость", 9, null, var6);
      } else if (var2.placedCount > 0 || var2.depositedStacks > 0 || var2.rescuedTotalPicked > 0) {
         var0.eyes().лицоРеплики(5, 3.5F);
         AddonSpeech.speakExact(var0, DONE_PARTIAL_LINES[RNG.nextInt(DONE_PARTIAL_LINES.length)], "грусть", 5, null, var6);
      }

      if (var2.placedCount > 0 || var2.depositedStacks > 0) {
         MinecraftServer var7 = var1.getServer();
         if (var7 != null) {
            AddonSkillsData var8 = AddonSkillsData.get(var7);
            var8.discoverBranch(var7, AddonBranch.FRIEND);
            var8.addXp(var7, AddonBranch.FRIEND, Math.min(6, 2 + (var2.placedCount + var2.depositedStacks) / 2));
         }
      }
   }

   private static boolean canHonestlyCraftInBag(BoryaEntity var0, Item var1) {
      if (var0 != null && var1 != null && var1 != Items.AIR) {
         Identifier var2 = BuiltInRegistries.ITEM.getKey(var1);
         if (var2 != null && "minecraft".equals(var2.getNamespace())) {
            String var3 = var2.getPath();
            if (var3.endsWith("_planks")) {
               return findMatchingLogInBag(var0, var3.substring(0, var3.length() - "_planks".length())) != null;
            }

            if (var1 == Items.CRAFTING_TABLE) {
               return countTotalPlanksOrConvertibleLogs(var0) >= 4;
            }

            if (var1 == Items.CHEST) {
               return countTotalPlanksOrConvertibleLogs(var0) >= 8;
            }

            if (var1 == Items.STONE_BRICKS) {
               return countItemInBag(var0, Items.STONE) >= 4;
            }

            if (var1 == Items.GLASS_PANE) {
               return countItemInBag(var0, Items.GLASS) >= 6;
            }

            if (var1 == Items.COBBLESTONE_WALL) {
               return countItemInBag(var0, Items.COBBLESTONE) >= 6;
            }

            if (var1 == Items.STONE_BRICK_WALL) {
               return countItemInBag(var0, Items.STONE_BRICKS) >= 6 || countItemInBag(var0, Items.STONE) >= 8;
            }

            if (var3.endsWith("_stairs")) {
               Item var9 = resolveBaseMaterialForShape(var3.substring(0, var3.length() - "_stairs".length()));
               return var9 != null && countMaterialWithLogConversion(var0, var9) >= 6;
            }

            if (var3.endsWith("_slab")) {
               Item var8 = resolveBaseMaterialForShape(var3.substring(0, var3.length() - "_slab".length()));
               return var8 != null && countMaterialWithLogConversion(var0, var8) >= 3;
            }

            if (var3.endsWith("_fence")) {
               Item var7 = (Item)BuiltInRegistries.ITEM
                  .get(Identifier.withDefaultNamespace(var3.substring(0, var3.length() - "_fence".length()) + "_planks"));
               if (var7 == Items.AIR) {
                  return false;
               }

               int var5 = countItemInBag(var0, Items.STICK);
               int var6 = var5 >= 2 ? 0 : 2;
               return countMaterialWithLogConversion(var0, var7) >= 4 && (var6 == 0 || countTotalPlanksOrConvertibleLogs(var0) >= 4 + var6);
            } else {
               if (!var3.endsWith("_trapdoor")) {
                  return false;
               }

               Item var4 = (Item)BuiltInRegistries.ITEM
                  .get(Identifier.withDefaultNamespace(var3.substring(0, var3.length() - "_trapdoor".length()) + "_planks"));
               return var4 != Items.AIR && countMaterialWithLogConversion(var0, var4) >= 6;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean executeHonestCraftInBag(BoryaEntity var0, Item var1) {
      if (!canHonestlyCraftInBag(var0, var1)) {
         return false;
      }

      String var2 = BuiltInRegistries.ITEM.getKey(var1).getPath();
      if (var2.endsWith("_planks")) {
         String var7 = var2.substring(0, var2.length() - "_planks".length());
         return craftPlanksFromRealLog(var0, var7, var1);
      }

      if (var1 == Items.CRAFTING_TABLE) {
         if (!ensureAnyPlanksInBag(var0, 4)) {
            return false;
         }

         if (!consumeAnyPlanksFromBag(var0, 4)) {
            return false;
         }

         insertOrDrop(var0, new ItemStack(Items.CRAFTING_TABLE, 1));
         return true;
      } else {
         if (var1 == Items.CHEST) {
            return tryHonestlyCraftChestInBag(var0);
         }

         if (var1 == Items.STONE_BRICKS) {
            if (!consumeExactFromBag(var0, Items.STONE, 4)) {
               return false;
            }

            insertOrDrop(var0, new ItemStack(Items.STONE_BRICKS, 4));
            return true;
         } else if (var1 == Items.GLASS_PANE) {
            if (!consumeExactFromBag(var0, Items.GLASS, 6)) {
               return false;
            }

            insertOrDrop(var0, new ItemStack(Items.GLASS_PANE, 16));
            return true;
         } else if (var1 == Items.COBBLESTONE_WALL) {
            if (!consumeExactFromBag(var0, Items.COBBLESTONE, 6)) {
               return false;
            }

            insertOrDrop(var0, new ItemStack(Items.COBBLESTONE_WALL, 6));
            return true;
         } else if (var1 != Items.STONE_BRICK_WALL) {
            if (var2.endsWith("_stairs")) {
               Item var6 = resolveBaseMaterialForShape(var2.substring(0, var2.length() - "_stairs".length()));
               if (var6 == null || !ensureMaterialInBag(var0, var6, 6)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var6, 6)) {
                  return false;
               }

               insertOrDrop(var0, new ItemStack(var1, 4));
               return true;
            } else if (var2.endsWith("_slab")) {
               Item var5 = resolveBaseMaterialForShape(var2.substring(0, var2.length() - "_slab".length()));
               if (var5 == null || !ensureMaterialInBag(var0, var5, 3)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var5, 3)) {
                  return false;
               }

               insertOrDrop(var0, new ItemStack(var1, 6));
               return true;
            } else if (var2.endsWith("_fence")) {
               Item var4 = (Item)BuiltInRegistries.ITEM
                  .get(Identifier.withDefaultNamespace(var2.substring(0, var2.length() - "_fence".length()) + "_planks"));
               if (var4 != Items.AIR && ensureMaterialInBag(var0, var4, 4)) {
                  if (countItemInBag(var0, Items.STICK) < 2) {
                     if (!ensureAnyPlanksInBag(var0, 6)) {
                        return false;
                     }

                     if (!consumeAnyPlanksReserving(var0, 2, var4, 4)) {
                        return false;
                     }

                     insertOrDrop(var0, new ItemStack(Items.STICK, 4));
                  }

                  if (countItemInBag(var0, var4) >= 4 && countItemInBag(var0, Items.STICK) >= 2) {
                     consumeExactFromBag(var0, var4, 4);
                     consumeExactFromBag(var0, Items.STICK, 2);
                     insertOrDrop(var0, new ItemStack(var1, 3));
                     return true;
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else if (var2.endsWith("_trapdoor")) {
               Item var3 = (Item)BuiltInRegistries.ITEM
                  .get(Identifier.withDefaultNamespace(var2.substring(0, var2.length() - "_trapdoor".length()) + "_planks"));
               if (var3 == Items.AIR || !ensureMaterialInBag(var0, var3, 6)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var3, 6)) {
                  return false;
               }

               insertOrDrop(var0, new ItemStack(var1, 2));
               return true;
            } else {
               return false;
            }
         } else {
            while (
               countItemInBag(var0, Items.STONE_BRICKS) < 6
                  && countItemInBag(var0, Items.STONE) >= 4
                  && consumeExactFromBag(var0, Items.STONE, 4)
            ) {
               insertOrDrop(var0, new ItemStack(Items.STONE_BRICKS, 4));
            }

            if (!consumeExactFromBag(var0, Items.STONE_BRICKS, 6)) {
               return false;
            }

            insertOrDrop(var0, new ItemStack(Items.STONE_BRICK_WALL, 6));
            return true;
         }
      }
   }

   private static boolean hasRealChestOrWoodForChest(BoryaEntity var0) {
      return countItemInBag(var0, Items.CHEST) > 0 || countTotalPlanksOrConvertibleLogs(var0) >= 8;
   }

   private static boolean tryHonestlyCraftChestInBag(BoryaEntity var0) {
      if (countTotalPlanksOrConvertibleLogs(var0) < 8) {
         return false;
      }

      if (!ensureAnyPlanksInBag(var0, 8)) {
         return false;
      }

      if (!consumeAnyPlanksFromBag(var0, 8)) {
         return false;
      }

      insertOrDrop(var0, new ItemStack(Items.CHEST, 1));
      return true;
   }

   private static Item resolveBaseMaterialForShape(String var0) {
      if ("stone_brick".equals(var0)) {
         return Items.STONE_BRICKS;
      }

      if ("brick".equals(var0)) {
         return Items.BRICKS;
      }

      if ("deepslate_brick".equals(var0)) {
         return Items.DEEPSLATE_BRICKS;
      }

      if ("deepslate_tile".equals(var0)) {
         return Items.DEEPSLATE_TILES;
      }

      Item var1 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var0));
      if (var1 != Items.AIR && var1 instanceof BlockItem) {
         return var1;
      }

      Item var2 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var0 + "_planks"));
      return var2 != Items.AIR && var2 instanceof BlockItem ? var2 : null;
   }

   private static Item findMatchingLogInBag(BoryaEntity var0, String var1) {
      String[] var2 = new String[]{
         var1 + "_log",
         "stripped_" + var1 + "_log",
         var1 + "_wood",
         "stripped_" + var1 + "_wood",
         var1 + "_stem",
         "stripped_" + var1 + "_stem",
         var1 + "_hyphae",
         "bamboo".equals(var1) ? "bamboo_block" : ""
      };

      for (String var6 : var2) {
         if (!var6.isEmpty()) {
            Item var7 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var6));
            if (var7 != Items.AIR && countItemInBag(var0, var7) >= 1) {
               return var7;
            }
         }
      }

      return null;
   }

   private static boolean craftPlanksFromRealLog(BoryaEntity var0, String var1, Item var2) {
      Item var3 = findMatchingLogInBag(var0, var1);
      if (var3 == null) {
         return false;
      }

      if (!consumeExactFromBag(var0, var3, 1)) {
         return false;
      }

      int var4 = "bamboo".equals(var1) ? 2 : 4;
      insertOrDrop(var0, new ItemStack(var2, var4));
      return true;
   }

   private static int countMaterialWithLogConversion(BoryaEntity var0, Item var1) {
      int var2 = countItemInBag(var0, var1);
      String var3 = BuiltInRegistries.ITEM.getKey(var1).getPath();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());
         int var5 = "bamboo".equals(var4) ? 2 : 4;
         var2 += countAllMatchingLogsInBag(var0, var4) * var5;
      } else if (var1 == Items.STONE_BRICKS) {
         var2 += countItemInBag(var0, Items.STONE) / 4 * 4;
      }

      return var2;
   }

   private static boolean ensureMaterialInBag(BoryaEntity var0, Item var1, int var2) {
      String var3 = BuiltInRegistries.ITEM.getKey(var1).getPath();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());

         while (countItemInBag(var0, var1) < var2 && craftPlanksFromRealLog(var0, var4, var1)) {
         }
      } else if (var1 == Items.STONE_BRICKS) {
         while (
            countItemInBag(var0, Items.STONE_BRICKS) < var2
               && countItemInBag(var0, Items.STONE) >= 4
               && consumeExactFromBag(var0, Items.STONE, 4)
         ) {
            insertOrDrop(var0, new ItemStack(Items.STONE_BRICKS, 4));
         }
      }

      return countItemInBag(var0, var1) >= var2;
   }

   private static int countAllMatchingLogsInBag(BoryaEntity var0, String var1) {
      int var2 = 0;
      String[] var3 = new String[]{
         var1 + "_log",
         "stripped_" + var1 + "_log",
         var1 + "_wood",
         "stripped_" + var1 + "_wood",
         var1 + "_stem",
         "stripped_" + var1 + "_stem",
         "bamboo".equals(var1) ? "bamboo_block" : ""
      };

      for (String var7 : var3) {
         if (!var7.isEmpty()) {
            Item var8 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var7));
            if (var8 != Items.AIR) {
               var2 += countItemInBag(var0, var8);
            }
         }
      }

      return var2;
   }

   private static int countTotalPlanksOrConvertibleLogs(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (!var4.isEmpty()) {
            String var5 = BuiltInRegistries.ITEM.getKey(var4.getItem()).getPath();
            if (var5.endsWith("_planks")) {
               var2 += var4.getCount();
            } else if (isConvertibleLogPath(var5)) {
               var2 += var4.getCount() * ("bamboo_block".equals(var5) ? 2 : 4);
            }
         }
      }

      return var2;
   }

   private static boolean ensureAnyPlanksInBag(BoryaEntity var0, int var1) {
      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      int var3 = countAnyPlanksInBag(var0);

      label57:
      while (var3 < var1) {
         boolean var4 = false;

         for (int var5 = 0; var5 < var2.getContainerSize(); var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (!var6.isEmpty()) {
               String var7 = BuiltInRegistries.ITEM.getKey(var6.getItem()).getPath();
               if (isConvertibleLogPath(var7)) {
                  Item var8 = planksForLogPath(var7);
                  if (var8 != Items.AIR && canFitResultInBag(var0, var8)) {
                     var6.shrink(1);
                     if (var6.isEmpty()) {
                        var2.setItem(var5, ItemStack.EMPTY);
                     }

                     var2.setChanged();
                     int var9 = "bamboo_block".equals(var7) ? 2 : 4;
                     insertOrDrop(var0, new ItemStack(var8, var9));
                     int var10 = countAnyPlanksInBag(var0);
                     if (var10 <= var3) {
                        return false;
                     }

                     var3 = var10;
                     var4 = true;
                     if (!var4) {
                        return var3 >= var1;
                     }
                     continue label57;
                  }
               }
            }
         }
         break;
      }

      return var3 >= var1;
   }

   private static boolean consumeAnyPlanksReserving(BoryaEntity var0, int var1, Item var2, int var3) {
      Container var4 = var0.bag();
      if (var4 == null) {
         return false;
      }

      int var5 = var1;

      for (int var6 = 0; var6 < var4.getContainerSize() && var5 > 0; var6++) {
         ItemStack var7 = var4.getItem(var6);
         if (!var7.isEmpty() && var7.getItem() != var2 && BuiltInRegistries.ITEM.getKey(var7.getItem()).getPath().endsWith("_planks")) {
            int var8 = Math.min(var5, var7.getCount());
            var7.shrink(var8);
            if (var7.isEmpty()) {
               var4.setItem(var6, ItemStack.EMPTY);
            }

            var5 -= var8;
         }
      }

      int var9 = Math.max(0, countItemInBag(var0, var2) - var3);
      if (var5 > 0 && var9 > 0) {
         int var10 = Math.min(var5, var9);
         if (consumeExactFromBag(var0, var2, var10)) {
            var5 -= var10;
         }
      }

      var4.setChanged();
      return var5 == 0;
   }

   private static boolean canFitResultInBag(BoryaEntity var0, Item var1) {
      Container var2 = var0.bag();
      if (var2 != null && var1 != null && var1 != Items.AIR) {
         int var3 = AddonBoryaState.mainBagLimit(var2);
         ItemStack var4 = new ItemStack(var1);

         for (int var5 = 0; var5 < var3; var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (var6.isEmpty() && var2.canPlaceItem(var5, var4)) {
               return true;
            }

            if (var6.getItem() == var1 && var6.getCount() < Math.min(var6.getMaxStackSize(), var2.getMaxStackSize())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int countAnyPlanksInBag(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (!var4.isEmpty() && BuiltInRegistries.ITEM.getKey(var4.getItem()).getPath().endsWith("_planks")) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static boolean consumeAnyPlanksFromBag(BoryaEntity var0, int var1) {
      if (countAnyPlanksInBag(var0) < var1) {
         return false;
      }

      Container var2 = var0.bag();
      int var3 = var1;

      for (int var4 = 0; var4 < var2.getContainerSize() && var3 > 0; var4++) {
         ItemStack var5 = var2.getItem(var4);
         if (!var5.isEmpty() && BuiltInRegistries.ITEM.getKey(var5.getItem()).getPath().endsWith("_planks")) {
            int var6 = Math.min(var3, var5.getCount());
            var5.shrink(var6);
            if (var5.isEmpty()) {
               var2.setItem(var4, ItemStack.EMPTY);
            }

            var3 -= var6;
         }
      }

      return var3 == 0;
   }

   private static boolean isConvertibleLogPath(String var0) {
      return var0.endsWith("_log") || var0.endsWith("_wood") || var0.endsWith("_stem") || "bamboo_block".equals(var0);
   }

   private static Item planksForLogPath(String var0) {
      if ("bamboo_block".equals(var0)) {
         return Items.BAMBOO_PLANKS;
      }

      String var1 = var0;
      if (var1.startsWith("stripped_")) {
         var1 = var1.substring("stripped_".length());
      }

      for (String var5 : new String[]{"_log", "_wood", "_stem"}) {
         if (var1.endsWith(var5)) {
            var1 = var1.substring(0, var1.length() - var5.length());
            break;
         }
      }

      return (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var1 + "_planks"));
   }

   private static CreeperRepairHelper.SupplyFetch findSupplyInNearbyChests(BoryaEntity var0, ServerLevel var1, CreeperRepairHelper.RepairJob var2) {
      List var3 = ChestSortLogic.findStorageChests(var1, var2.craterCenter, 12);
      if (var3.isEmpty()) {
         return null;
      }

      LinkedHashMap var4 = new LinkedHashMap();

      for (CreeperRepairHelper.RepairTarget var6 : var2.targets) {
         Item var7 = var6.desiredState.getBlock().asItem();
         if (var7 instanceof BlockItem) {
            var4.merge(var7, 1, Integer::sum);
         }
      }

      for (BlockPos var14 : var3) {
         if (!var2.failedChests.contains(var14)) {
            Container var16 = ChestSortLogic.resolveContainer(var1, var14);
            if (var16 != null) {
               for (Entry var9 : var4.entrySet()) {
                  int var10 = countItemInContainer(var16, (Item)var9.getKey());
                  if (var10 > 0) {
                     return new CreeperRepairHelper.SupplyFetch(var14, (Item)var9.getKey(), Math.min(var10, Math.min(16, (Integer)var9.getValue())));
                  }
               }
            }
         }
      }

      for (BlockPos var15 : var3) {
         if (!var2.failedChests.contains(var15)) {
            Container var17 = ChestSortLogic.resolveContainer(var1, var15);
            if (var17 != null) {
               for (Item var19 : var4.keySet()) {
                  if (!var2.failedCrafts.contains(var19)) {
                     Item var20 = findIngredientForInContainer(var0, var17, var19);
                     if (var20 != null) {
                        int var11 = countItemInContainer(var17, var20);
                        return new CreeperRepairHelper.SupplyFetch(var15, var20, Math.min(var11, 8));
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static Item findIngredientForInContainer(BoryaEntity var0, Container var1, Item var2) {
      String var3 = BuiltInRegistries.ITEM.getKey(var2).getPath();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());
         Item var5 = (Item)BuiltInRegistries.ITEM.get(Identifier.withDefaultNamespace(var4 + "_log"));
         if (var5 != Items.AIR && countItemInContainer(var1, var5) > 0) {
            return var5;
         }
      } else if (!var3.endsWith("_stairs") && !var3.endsWith("_slab") && !var3.endsWith("_fence") && !var3.endsWith("_trapdoor")) {
         if (var2 == Items.STONE_BRICKS
            && countItemInContainer(var1, Items.STONE) > 0
            && countItemInBag(var0, Items.STONE) + countItemInContainer(var1, Items.STONE) >= 4) {
            return Items.STONE;
         }

         if (var2 == Items.GLASS_PANE
            && countItemInContainer(var1, Items.GLASS) > 0
            && countItemInBag(var0, Items.GLASS) + countItemInContainer(var1, Items.GLASS) >= 6) {
            return Items.GLASS;
         }
      } else {
         int var7 = var3.lastIndexOf(95);
         Item var8 = resolveBaseMaterialForShape(var3.substring(0, var7));
         int var6 = var3.endsWith("_slab") ? 3 : (var3.endsWith("_fence") ? 4 : 6);
         if (var8 != null && countItemInContainer(var1, var8) > 0 && countItemInBag(var0, var8) + countItemInContainer(var1, var8) >= var6) {
            return var8;
         }
      }

      return null;
   }

   private static BlockPos findNearestCraftingTable(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -3; var6 <= 4; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -var2; var8 <= var2; var8++) {
               BlockPos var9 = var1.offset(var7, var6, var8);
               if (var0.isLoaded(var9) && var0.getBlockState(var9).is(Blocks.CRAFTING_TABLE)) {
                  double var10 = var9.distSqr(var1);
                  if (var10 < var4) {
                     var4 = var10;
                     var3 = var9.immutable();
                  }
               }
            }
         }
      }

      return var3;
   }

   private static BlockPos findNearbyChestWithSpace(ServerLevel var0, BlockPos var1, int var2) {
      List var3 = ChestSortLogic.findStorageChests(var0, var1, var2);
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (BlockPos var8 : var3) {
         Container var9 = ChestSortLogic.resolveContainer(var0, var8);
         if (var9 != null && hasAnyFreeSlot(var9)) {
            double var10 = var8.distSqr(var1);
            if (var10 < var5) {
               var5 = var10;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static BlockPos findChestPlacementSpot(ServerLevel var0, CreeperRepairHelper.RepairJob var1) {
      for (BlockPos var3 : var1.destroyedChests) {
         if (isValidChestSpot(var0, var3)) {
            return var3;
         }
      }

      BlockPos var8 = var1.craterCenter;

      for (int var9 = 1; var9 <= 4; var9++) {
         for (int var4 = -1; var4 <= 2; var4++) {
            for (int var5 = -var9; var5 <= var9; var5++) {
               for (int var6 = -var9; var6 <= var9; var6++) {
                  if (Math.max(Math.abs(var5), Math.abs(var6)) == var9) {
                     BlockPos var7 = var8.offset(var5, var4, var6);
                     if (isValidChestSpot(var0, var7)) {
                        return var7.immutable();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isValidChestSpot(ServerLevel var0, BlockPos var1) {
      BlockState var2 = var0.getBlockState(var1);
      if (!var2.isAir() && !var2.canBeReplaced()) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1.above());
      if (var3.isRedstoneConductor(var0, var1.above())) {
         return false;
      }

      BlockState var4 = var0.getBlockState(var1.below());
      return var4.isFaceSturdy(var0, var1.below(), Direction.UP);
   }

   private static boolean hasDepositableRescuedLoot(BoryaEntity var0, CreeperRepairHelper.RepairJob var1) {
      if (var1.rescuedCounts.isEmpty()) {
         return false;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (Entry var4 : var1.rescuedCounts.entrySet()) {
         if ((Integer)var4.getValue() > 0 && !isBoryaPersonalGear((Item)var4.getKey()) && countItemInBag(var0, (Item)var4.getKey()) > 0) {
            return true;
         }
      }

      return false;
   }

   private static int depositRescuedLootIntoChest(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, Container var2) {
      Container var3 = var0.bag();
      if (var3 != null && var2 != null) {
         int var4 = 0;
         HashMap var5 = new HashMap<>(var1.rescuedCounts);

         for (int var6 = 0; var6 < var3.getContainerSize(); var6++) {
            ItemStack var7 = var3.getItem(var6);
            if (!var7.isEmpty() && !isBoryaPersonalGear(var7.getItem())) {
               Item var8 = var7.getItem();
               int var9 = var5.getOrDefault(var8, 0);
               if (var9 > 0) {
                  int var10 = Math.min(var9, var7.getCount());
                  ItemStack var11 = var7.copyWithCount(var10);
                  ItemStack var12 = insertIntoContainer(var2, var11);
                  int var13 = var10 - (var12.isEmpty() ? 0 : var12.getCount());
                  if (var13 > 0) {
                     var7.shrink(var13);
                     if (var7.isEmpty()) {
                        var3.setItem(var6, ItemStack.EMPTY);
                     }

                     var5.put(var8, var9 - var13);
                     var4++;
                  }
               }
            }
         }

         if (var4 > 0) {
            var3.setChanged();
         }

         return var4;
      } else {
         return 0;
      }
   }

   private static boolean isBoryaPersonalGear(Item var0) {
      return var0 instanceof SwordItem
         || var0 instanceof TieredItem
         || var0 instanceof BowItem
         || var0 instanceof CrossbowItem
         || var0 instanceof ShieldItem
         || var0 instanceof ArmorItem
         || var0 instanceof ElytraItem
         || var0 instanceof FireworkRocketItem;
   }

   private static void aimAtPoint(BoryaEntity var0, Vec3 var1) {
      PortalAndDimensionHelper.facePointSmoothly(var0, var1);
      var0.getLookControl().setLookAt(var1.x, var1.y, var1.z, 35.0F, 35.0F);
      var0.eyes().смотреть(var1, true);
   }

   private static void equipRealBlockInMainHand(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, int var2) {
      if (var2 >= 0) {
         Container var3 = var0.bag();
         if (var3 != null && var2 < var3.getContainerSize()) {
            if (var1.swappedBagSlot == var2) {
               restoreSwappedHand(var0, var1);
            } else {
               if (var1.swappedBagSlot >= 0) {
                  restoreSwappedHand(var0, var1);
               }

               ItemStack var4 = var0.getMainHandItem().copy();
               ItemStack var5 = var3.getItem(var2).copy();
               if (!var4.isEmpty() && (var2 >= AddonBoryaState.mainBagLimit(var3) || !var3.canPlaceItem(var2, var4))) {
                  int var6 = AddonBoryaState.mainBagLimit(var3);
                  int var7 = -1;

                  for (int var8 = 0; var8 < var6; var8++) {
                     if (var3.getItem(var8).isEmpty() && var3.canPlaceItem(var8, var4)) {
                        var7 = var8;
                        break;
                     }
                  }

                  if (var7 >= 0) {
                     var0.setItemInHand(InteractionHand.MAIN_HAND, var5);
                     var3.setItem(var2, ItemStack.EMPTY);
                     var3.setItem(var7, var4);
                     var3.setChanged();
                     var1.swappedBagSlot = var7;
                  }
               } else {
                  var0.setItemInHand(InteractionHand.MAIN_HAND, var5);
                  var3.setItem(var2, var4);
                  var3.setChanged();
                  var1.swappedBagSlot = var2;
               }
            }
         }
      }
   }

   private static void restoreSwappedHand(BoryaEntity var0, CreeperRepairHelper.RepairJob var1) {
      if (var1 != null && var1.swappedBagSlot >= 0) {
         Container var2 = var0.bag();
         int var3 = var1.swappedBagSlot;
         var1.swappedBagSlot = -1;
         if (var2 != null && var3 < var2.getContainerSize()) {
            ItemStack var4 = var0.getMainHandItem().copy();
            ItemStack var5 = var2.getItem(var3).copy();
            var0.setItemInHand(InteractionHand.MAIN_HAND, var5);
            var2.setItem(var3, var4);
            var2.setChanged();
         }
      }
   }

   private static int findExactBlockSlot(BoryaEntity var0, Item var1) {
      if (!(var1 instanceof BlockItem)) {
         return -99;
      }

      ItemStack var2 = var0.getMainHandItem();
      if (!var2.isEmpty() && var2.getItem() == var1) {
         return -1;
      }

      Container var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
            ItemStack var5 = var3.getItem(var4);
            if (!var5.isEmpty() && var5.getItem() == var1) {
               return var4;
            }
         }
      }

      return -99;
   }

   private static int findFamilySubstituteSlot(BoryaEntity var0, BlockState var1) {
      String var2 = BuiltInRegistries.BLOCK.getKey(var1.getBlock()).getPath();
      ItemStack var3 = var0.getMainHandItem();
      if (!var3.isEmpty() && var3.getItem() instanceof BlockItem var4 && isSameMaterialFamily(var2, var4.getBlock())) {
         return -1;
      }

      Container var9 = var0.bag();
      if (var9 != null) {
         for (int var10 = 0; var10 < var9.getContainerSize(); var10++) {
            ItemStack var6 = var9.getItem(var10);
            if (!var6.isEmpty() && var6.getItem() instanceof BlockItem var7 && isSameMaterialFamily(var2, var7.getBlock())) {
               return var10;
            }
         }
      }

      return -99;
   }

   private static BlockState consumeRealBlockForTarget(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, BlockState var2) {
      int var3 = findExactBlockSlot(var0, var2.getBlock().asItem());
      if (var3 == -99) {
         var3 = findFamilySubstituteSlot(var0, var2);
      }

      if (var3 == -99) {
         return null;
      }

      ItemStack var4 = var3 == -1 ? var0.getMainHandItem() : var0.bag().getItem(var3);
      if (!var4.isEmpty() && var4.getItem() instanceof BlockItem var5) {
         boolean var12 = var5.getBlock() == var2.getBlock();
         BlockState var7 = var12 ? var2 : var5.getBlock().defaultBlockState();
         BlockItem var8 = var5;
         boolean var9 = var12
            && var2.getBlock() instanceof SlabBlock
            && var2.hasProperty(SlabBlock.TYPE)
            && var2.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
         byte var10 = 1;
         if (var9) {
            if (countItemInBag(var0, var8) >= 2) {
               var10 = 2;
            } else {
               var7 = (BlockState)var2.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
            }
         }

         var4.shrink(1);
         if (var3 == -1 && var4.isEmpty()) {
            var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         } else if (var3 >= 0) {
            if (var4.isEmpty()) {
               var0.bag().setItem(var3, ItemStack.EMPTY);
            }

            var0.bag().setChanged();
         }

         if (var10 == 2 && !consumeOneItemFromHandOrBag(var0, var1, var8)) {
            var7 = (BlockState)var2.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
         }

         int var11 = var1.rescuedCounts.getOrDefault(var8, 0);
         if (var11 > 0) {
            var1.rescuedCounts.put(var8, var11 - 1);
         }

         return var7;
      } else {
         return null;
      }
   }

   private static boolean consumeOneItemFromHandOrBag(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, Item var2) {
      ItemStack var3 = var0.getMainHandItem();
      if (!var3.isEmpty() && var3.getItem() == var2) {
         var3.shrink(1);
         if (var3.isEmpty()) {
            var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         }

         int var5 = var1.rescuedCounts.getOrDefault(var2, 0);
         if (var5 > 0) {
            var1.rescuedCounts.put(var2, var5 - 1);
         }

         return true;
      } else if (consumeExactFromBag(var0, var2, 1)) {
         int var4 = var1.rescuedCounts.getOrDefault(var2, 0);
         if (var4 > 0) {
            var1.rescuedCounts.put(var2, var4 - 1);
         }

         return true;
      } else {
         return false;
      }
   }

   private static int countItemInBag(BoryaEntity var0, Item var1) {
      Container var2 = var0.bag();
      int var3 = 0;
      ItemStack var4 = var0.getMainHandItem();
      if (!var4.isEmpty() && var4.getItem() == var1) {
         var3 += var4.getCount();
      }

      if (var2 != null) {
         var3 += countItemInContainer(var2, var1);
      }

      return var3;
   }

   private static int countItemInContainer(Container var0, Item var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty() && var4.getItem() == var1) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static boolean consumeExactFromBag(BoryaEntity var0, Item var1, int var2) {
      if (countItemInBag(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;
      Container var4 = var0.bag();
      if (var4 != null) {
         boolean var5 = false;

         for (int var6 = 0; var6 < var4.getContainerSize() && var3 > 0; var6++) {
            ItemStack var7 = var4.getItem(var6);
            if (!var7.isEmpty() && var7.getItem() == var1) {
               int var8 = Math.min(var3, var7.getCount());
               var7.shrink(var8);
               if (var7.isEmpty()) {
                  var4.setItem(var6, ItemStack.EMPTY);
               }

               var3 -= var8;
               var5 = true;
            }
         }

         if (var5) {
            var4.setChanged();
         }
      }

      if (var3 > 0) {
         ItemStack var9 = var0.getMainHandItem();
         if (!var9.isEmpty() && var9.getItem() == var1) {
            int var10 = Math.min(var3, var9.getCount());
            var9.shrink(var10);
            if (var9.isEmpty()) {
               var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }

            var3 -= var10;
         }
      }

      return var3 == 0;
   }

   private static int countFreeBagSlots(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = AddonBoryaState.mainBagLimit(var1);
      int var3 = 0;

      for (int var4 = 0; var4 < var2; var4++) {
         if (var1.getItem(var4).isEmpty()) {
            var3++;
         }
      }

      return var3;
   }

   private static boolean hasAnyFreeSlot(Container var0) {
      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         if (var0.getItem(var1).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static ItemStack insertIntoBag(BoryaEntity var0, ItemStack var1) {
      return insertIntoContainer(var0.bag(), var1);
   }

   private static void insertOrDrop(BoryaEntity var0, ItemStack var1) {
      ItemStack var2 = insertIntoBag(var0, var1);
      if (!var2.isEmpty() && var0.level() instanceof ServerLevel var3) {
         ItemEntity var5 = new ItemEntity(var3, var0.getX(), var0.getY() + 0.4, var0.getZ(), var2);
         var3.addFreshEntity(var5);
      }
   }

   private static ItemStack insertIntoContainer(Container var0, ItemStack var1) {
      if (var0 != null && !var1.isEmpty()) {
         boolean var2 = false;
         int var3 = var0.getMaxStackSize();
         int var4 = AddonBoryaState.mainBagLimit(var0);

         for (int var5 = 0; var5 < var4 && !var1.isEmpty(); var5++) {
            ItemStack var6 = var0.getItem(var5);
            int var7 = Math.min(var6.getMaxStackSize(), var3);
            if (!var6.isEmpty() && ItemStack.isSameItemSameComponents(var6, var1) && var6.getCount() < var7) {
               int var8 = Math.min(var1.getCount(), var7 - var6.getCount());
               var6.grow(var8);
               var1.shrink(var8);
               var2 = true;
            }
         }

         for (int var9 = 0; var9 < var4 && !var1.isEmpty(); var9++) {
            if (var0.getItem(var9).isEmpty() && var0.canPlaceItem(var9, var1)) {
               int var10 = Math.min(var1.getCount(), Math.min(var1.getMaxStackSize(), var3));
               var0.setItem(var9, var1.copyWithCount(var10));
               var1.shrink(var10);
               var2 = true;
            }
         }

         if (var2) {
            var0.setChanged();
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static boolean isSameMaterialFamily(String var0, Block var1) {
      if (!isSimpleRebuildable(var1.defaultBlockState())) {
         return false;
      }

      String var2 = BuiltInRegistries.BLOCK.getKey(var1).getPath();
      if (!var2.startsWith("infested_") && !var0.startsWith("infested_")) {
         boolean var3 = var0.endsWith("_slab") || var0.endsWith("_stairs") || var0.endsWith("_wall");
         boolean var4 = var2.endsWith("_slab") || var2.endsWith("_stairs") || var2.endsWith("_wall");
         if (var3 || var4) {
            return false;
         } else if (var0.endsWith("_planks") && var2.endsWith("_planks")) {
            return true;
         } else if (!var0.equals("cobblestone")
               && !var0.equals("stone_bricks")
               && !var0.equals("stone")
               && !var0.equals("mossy_cobblestone")
               && !var0.equals("cracked_stone_bricks")
               && !var0.equals("mossy_stone_bricks")
            || !var2.equals("cobblestone")
               && !var2.equals("stone_bricks")
               && !var2.equals("stone")
               && !var2.equals("mossy_cobblestone")
               && !var2.equals("cracked_stone_bricks")
               && !var2.equals("mossy_stone_bricks")) {
            return !var0.equals("dirt") && !var0.equals("coarse_dirt") && !var0.equals("grass_block") || !var2.equals("dirt") && !var2.equals("coarse_dirt")
               ? var0.endsWith("_log") && var2.endsWith("_log")
               : true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean isSimpleRebuildable(BlockState var0) {
      if (var0 != null && !var0.isAir() && var0.getFluidState().isEmpty()) {
         Block var1 = var0.getBlock();
         return !(var1 instanceof EntityBlock)
               && !(var1 instanceof DoorBlock)
               && !(var1 instanceof BedBlock)
               && !(var1 instanceof DoublePlantBlock)
               && !(var1 instanceof CandleBlock)
               && !(var1 instanceof SnowLayerBlock)
               && !(var1 instanceof PinkPetalsBlock)
               && !(var1 instanceof SeaPickleBlock)
               && !(var1 instanceof TurtleEggBlock)
            ? var1.asItem() instanceof BlockItem
            : false;
      } else {
         return false;
      }
   }

   private static boolean isClearlyBuiltStructureBlock(BlockState var0) {
      String var1 = BuiltInRegistries.BLOCK.getKey(var0.getBlock()).getPath();
      return var1.contains("planks")
         || var1.contains("stairs")
         || var1.contains("slab")
         || var1.contains("fence")
         || var1.contains("wall")
         || var1.contains("glass")
         || var1.contains("brick")
         || var1.contains("cobblestone")
         || var1.contains("concrete")
         || var1.contains("terracotta")
         || var1.contains("wool")
         || var1.contains("stripped_")
         || var1.contains("polished_")
         || var1.contains("lantern")
         || var1.contains("torch")
         || var1.contains("trapdoor")
         || var1.contains("bookshelf")
         || var1.contains("crafting_table");
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (var8 != null && var8.isAlive() && !var8.isSpectator()) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static final class CraftOrder {
      final Item desiredItem;
      final BlockPos tablePos;
      int approachTicks;
      int workTicks;

      CraftOrder(Item var1, BlockPos var2) {
         this.desiredItem = var1;
         this.tablePos = var2;
      }
   }

   private static final class PendingBlast {
      final BlockPos center;
      final long resolveAtTick;
      final Map<BlockPos, BlockState> beforeSnapshot;
      final List<BlockPos> chestPositions;

      PendingBlast(BlockPos var1, long var2, Map<BlockPos, BlockState> var4, List<BlockPos> var5) {
         this.center = var1;
         this.resolveAtTick = var2;
         this.beforeSnapshot = var4;
         this.chestPositions = var5;
      }
   }

   private static final class RepairJob {
      final BlockPos craterCenter;
      final List<CreeperRepairHelper.RepairTarget> targets;
      final List<BlockPos> destroyedChests;
      final Map<Item, Integer> rescuedCounts = new LinkedHashMap<>();
      final Set<BlockPos> failedChests = new HashSet<>();
      final Set<Item> failedCrafts = new HashSet<>();
      CreeperRepairHelper.RepairPhase phase = CreeperRepairHelper.RepairPhase.COLLECT_DROPS;
      long collectUntilTick;
      long expireAtTick;
      long nextActionTick;
      long nextCollectSweepTick;
      int placedCount;
      int craftedCount;
      int rescuedTotalPicked;
      int depositedStacks;
      int playerHelpedCount;
      boolean thankedPlayer;
      boolean announcedCraft;
      boolean craftedNewChest;
      boolean placedNewChest;
      int swappedBagSlot = -1;
      CreeperRepairHelper.SupplyFetch activeFetch;
      CreeperRepairHelper.CraftOrder activeCraft;
      BlockPos targetChestPlacePos;
      int chestPlaceAimTicks;
      int chestPlaceStuckTicks;
      BlockPos depositChestPos;
      int depositStuckTicks;

      RepairJob(BlockPos var1, List<CreeperRepairHelper.RepairTarget> var2, List<BlockPos> var3, long var4) {
         this.craterCenter = var1;
         this.targets = var2;
         this.destroyedChests = var3;
         this.collectUntilTick = var4 + 140L;
         this.expireAtTick = var4 + 1800L;
         this.nextActionTick = var4 + 8L;
      }
   }

   private enum RepairPhase {
      COLLECT_DROPS,
      FETCH_SUPPLY,
      CRAFT_AT_TABLE,
      PLACE_BLOCKS,
      FINAL_COLLECT,
      PLACE_CHEST,
      DEPOSIT_LOOT;
   }

   private static final class RepairTarget {
      final BlockPos pos;
      final BlockState desiredState;
      int stuckTicks;
      int aimTicks;

      RepairTarget(BlockPos var1, BlockState var2) {
         this.pos = var1;
         this.desiredState = var2;
      }
   }

   private static final class SupplyFetch {
      final BlockPos chestPos;
      final Item item;
      final int amount;
      int approachTicks;

      SupplyFetch(BlockPos var1, Item var2, int var3) {
         this.chestPos = var1;
         this.item = var2;
         this.amount = var3;
      }
   }
}
