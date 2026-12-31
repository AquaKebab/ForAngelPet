package com.boryaaddon.ai;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sleep;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.core.Direction.Plane;

public final class BoryaCampHelper {
   private static final long CAMP_SPOT_TTL_TICKS = 72000L;
   private static final long MAX_REST_TICKS = 900L;
   private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> TEMP_CAMP_SPOTS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCampHelper.CampJob> ACTIVE_CAMPS = new ConcurrentHashMap<>();

   private BoryaCampHelper() {
   }

   public static void clearAll() {
      TEMP_CAMP_SPOTS.clear();
      ACTIVE_CAMPS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_CAMPS.containsKey(var0.getUUID());
   }

   public static boolean isResting(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaCampHelper.CampJob var1 = ACTIVE_CAMPS.get(var0.getUUID());
      return var1 != null && var1.phase == BoryaCampHelper.Phase.COOK_AND_REST;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCampHelper.CampJob var1 = ACTIVE_CAMPS.remove(var0.getUUID());
         if (var1 != null) {
            var0.setShiftKeyDown(false);

            try {
               var0.stop();
            } catch (Throwable var4) {
            }

            try {
               var0.getNavigation().stop();
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static boolean hasNearbyCampThreat(ServerLevel var0, BoryaEntity var1) {
      return !var0.getEntitiesOfClass(
            Monster.class,
            var1.getBoundingBox().inflate(10.0, 4.0, 10.0),
            var1x -> {
               if (var1x == null || !var1x.isAlive() || Math.abs(var1x.getY() - var1.getY()) > 4.0) {
                  return false;
               } else if (var1x instanceof Warden) {
                  return false;
               } else if (var1x instanceof ZombifiedPiglin || var1x instanceof Piglin) {
                  return var1x.getTarget() != null;
               } else {
                  return var1x instanceof EnderMan var2
                     ? var2.isCreepy() || var2.getTarget() != null
                     : var1.hasLineOfSight(var1x) || var1x.distanceToSqr(var1) <= 25.0;
               }
            }
         )
         .isEmpty();
   }

   public static void registerTemporaryCamp(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         Map var2 = TEMP_CAMP_SPOTS.computeIfAbsent(var0.dimension(), var0x -> new ConcurrentHashMap<>());
         long var3 = var0.getGameTime();
         if (var2.size() > 64) {
            var2.entrySet().removeIf(var2x -> var2x.getValue() == null || (Long)var2x.getValue() < var3);
         }

         var2.put(var1.immutable(), var3 + 72000L);
      }
   }

   public static boolean isNearTemporaryCamp(ServerLevel var0, BlockPos var1, double var2) {
      if (var0 != null && var1 != null) {
         Map var4 = TEMP_CAMP_SPOTS.get(var0.dimension());
         if (var4 != null && !var4.isEmpty()) {
            long var5 = var0.getGameTime();
            double var7 = var2 * var2;
            Iterator var9 = var4.entrySet().iterator();

            while (var9.hasNext()) {
               Entry var10 = (Entry)var9.next();
               if (var10.getValue() != null && (Long)var10.getValue() >= var5) {
                  if (((BlockPos)var10.getKey()).distSqr(var1) <= var7) {
                     return true;
                  }
               } else {
                  var9.remove();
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

   public static boolean isCampChatCommand(String var0) {
      return var0 != null && !var0.isEmpty()
         ? var0.equals("привал")
            || var0.equals("лагерь")
            || var0.contains("разбей лагерь")
            || var0.contains("разбивай лагерь")
            || var0.contains("сделай лагерь")
            || var0.contains("поставь костер")
            || var0.contains("разведи костер")
            || var0.contains("давай привал")
            || var0.contains("устроим привал")
            || var0.contains("отдохнем здесь")
            || var0.equals("боря привал")
            || var0.equals("боря лагерь")
            || isCancelCampChat(var0)
         : false;
   }

   private static boolean isCancelCampChat(String var0) {
      return var0.contains("сверни лагерь")
         || var0.contains("сворачиваем лагерь")
         || var0.contains("хватит привал")
         || var0.contains("заканчивай привал")
         || var0.contains("убираем лагерь");
   }

   public static void tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = resolveOwnedBorya(var0, var1);
         if (var3 != null && !BoryaCombatHelper.isUnavailable(var3)) {
            if (isCancelCampChat(var2)) {
               if (isActive(var3)) {
                  cancel(var3);
                  AddonSpeech.speakExact(var3, "Сворачиваем лагерь, идем дальше!", "спокойно", 9, null, var1.getEyePosition());
               }
            } else {
               startCampOrder(var3, var0, var1);
            }
         }
      }
   }

   public static void toggleCampOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null && !BoryaCombatHelper.isUnavailable(var0)) {
         if (isActive(var0)) {
            cancel(var0);
            AddonSpeech.speakExact(var0, "Сворачиваю привал! Куда двигаемся?", "спокойно", 9, null, var2.getEyePosition());
         } else {
            startCampOrder(var0, var1, var2);
         }
      }
   }

   private static BoryaEntity resolveOwnedBorya(ServerLevel var0, ServerPlayer var1) {
      BoryaEntity var2 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 28.0);
      if (var2 != null) {
         return var2;
      }

      BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 28.0);
      return var3 != null && !BoryaMultiplayerHelper.isOwnedByOther(var3, var1) ? var3 : null;
   }

   private static void startCampOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (hasNearbyCampThreat(var1, var0)) {
         AddonSpeech.speakExact(var0, "Сначала разберемся с монстрами рядом, потом привал!", "злость", 15, null, var2.getEyePosition());
      } else {
         BlockPos var3 = findLitCampfireNearby(var1, var0.blockPosition(), 6);
         long var4 = var1.getGameTime();
         if (var3 != null) {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            registerTemporaryCamp(var1, var3);
            BoryaCampHelper.CampJob var8 = new BoryaCampHelper.CampJob();
            var8.phase = BoryaCampHelper.Phase.COOK_AND_REST;
            var8.playerUuid = var2.getUUID();
            var8.campfirePos = var3;
            var8.restSpot = findCozySpotNearFire(var0, var1, var3);
            var8.startedTick = var4;
            var8.untilTick = var4 + 900L;
            ACTIVE_CAMPS.put(var0.getUUID(), var8);
            AddonSpeech.speakExact(var0, "Тут уже горит отличный костер! Устраиваю привал!", "радость", 9, null, Vec3.atCenterOf(var3));
         } else if (!ensureCampfireInBag(var0)) {
            AddonSpeech.speakExact(var0, "Чтобы развести костер для привала, мне нужны 3 бревна, 3 палки и уголь!", "вопрос", 8, null, var2.getEyePosition());
         } else {
            BlockPos var6 = findSafeCampfireSpot(var0, var1, var2);
            if (var6 == null) {
               AddonSpeech.speakExact(var0, "Тут нет ровного безопасного места для костра, отойдем на полянку!", "вопрос", 8, null, var2.getEyePosition());
            } else {
               CoreBugFixHooks.cancelAllPhase8Tasks(var0);
               BoryaCampHelper.CampJob var7 = new BoryaCampHelper.CampJob();
               var7.phase = BoryaCampHelper.Phase.WALK_PLACE;
               var7.playerUuid = var2.getUUID();
               var7.campfirePos = var6;
               var7.startedTick = var4;
               var7.untilTick = var4 + 220L;
               ACTIVE_CAMPS.put(var0.getUUID(), var7);
               AddonSpeech.speakExact(var0, "Отличная мысль! Ставлю костер и устраиваем привал!", "радость", 9, null, Vec3.atCenterOf(var6));
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaCampHelper.CampJob var2 = ACTIVE_CAMPS.get(var0.getUUID());
         if (var2 != null) {
            ServerPlayer var3 = var1.getServer().getPlayerList().getPlayer(var2.playerUuid);
            boolean var4 = var0.isSleeping()
               || BoryaPortalAndSleepHelper.isSleepActive(var0)
               || var0.tasks() != null && var0.tasks().current() instanceof Sleep
               || var3 != null && var3.isSleeping();
            long var5 = var1.getGameTime();
            if (!var4
               && var5 < var2.untilTick
               && !BoryaCombatHelper.isUnavailable(var0)
               && !var0.isPassenger()
               && var0.getTarget() == null
               && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))
               && (var5 % 10L != 0L || !hasNearbyCampThreat(var1, var0))) {
               if (var3 != null && var3.level() == var1 && var3.distanceToSqr(var0) > 324.0) {
                  cancel(var0);
               } else if (var2.phase == BoryaCampHelper.Phase.WALK_PLACE) {
                  if (var2.campfirePos != null && var1.isLoaded(var2.campfirePos)) {
                     if (!var1.getBlockState(var2.campfirePos).canBeReplaced()) {
                        BlockPos var11 = findSafeCampfireSpot(var0, var1, (Entity)(var3 != null ? var3 : var0));
                        if (var11 == null) {
                           cancel(var0);
                           return;
                        }

                        var2.campfirePos = var11;
                     }

                     double var12 = var0.distanceToSqr(Vec3.atCenterOf(var2.campfirePos));
                     if (!(var12 > 10.24)) {
                        ItemStack var9 = consumeOneCampfire(var0.bag());
                        if (var9.isEmpty()) {
                           cancel(var0);
                        } else {
                           BlockState var10 = var9.is(Items.SOUL_CAMPFIRE)
                              ? Blocks.SOUL_CAMPFIRE.defaultBlockState()
                              : Blocks.CAMPFIRE.defaultBlockState();
                           var1.setBlock(var2.campfirePos, var10, 3);
                           var1.playSound(null, var2.campfirePos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.9F);
                           var1.playSound(null, var2.campfirePos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
                           var0.swing(InteractionHand.MAIN_HAND);
                           registerTemporaryCamp(var1, var2.campfirePos);
                           var2.phase = BoryaCampHelper.Phase.COOK_AND_REST;
                           var2.restSpot = findCozySpotNearFire(var0, var1, var2.campfirePos);
                           var2.untilTick = var5 + 900L;
                        }
                     } else {
                        if (var5 % 5L == 0L || var0.getNavigation().isDone()) {
                           CoreBugFixHooks.navigateToWorkTarget(var0, var1, var2.campfirePos, 1.15);
                        }
                     }
                  } else {
                     cancel(var0);
                  }
               } else if (var2.campfirePos != null
                  && var1.isLoaded(var2.campfirePos)
                  && var1.getBlockState(var2.campfirePos).getBlock() instanceof CampfireBlock) {
                  registerTemporaryCamp(var1, var2.campfirePos);
                  if (!var2.loadedMeat && var0.distanceToSqr(Vec3.atCenterOf(var2.campfirePos)) <= 16.0) {
                     var2.loadedMeat = true;
                     if (tryLoadRawFoodOnCampfire(var0, var1, var2.campfirePos)) {
                        var0.swing(InteractionHand.MAIN_HAND);
                        AddonSpeech.speakExact(var0, "Закинул еду на костер, сейчас поджарится!", "радость", 9, null, Vec3.atCenterOf(var2.campfirePos));
                     }
                  }

                  Vec3 var7 = var2.restSpot != null ? var2.restSpot : Vec3.atCenterOf(var2.campfirePos);
                  if (!(var0.distanceToSqr(var7) > 1.0)) {
                     var0.stop();
                     var0.getNavigation().stop();
                     var0.setShiftKeyDown(true);
                     BoryaCombatHelper.turnSmoothlyToward(var0, Vec3.atCenterOf(var2.campfirePos), 14.0F);
                     if (!var2.restedSpoken) {
                        var2.restedSpoken = true;
                        BoryaReactionAnimHelper.playEmote(var0, var1, 9, 70);
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 3.0F);
                     }

                     if (var5 % 10L == 0L && var0.meters() != null) {
                        double var8 = var0.meters().value("энергия");
                        if (var8 < 9.5) {
                           var0.meters().set("энергия", Math.min(9.5, var8 + 0.12));
                        }
                     }

                     if (var5 % 80L == 0L) {
                        var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.8, var0.getZ(), 1, 0.2, 0.15, 0.2, 0.01);
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 2.5F);
                     }
                  } else {
                     var0.setShiftKeyDown(false);
                     if (var5 % 6L == 0L || var0.getNavigation().isDone()) {
                        var0.stop();
                        var0.getNavigation().moveTo(var7.x, var7.y, var7.z, 1.02);
                     }
                  }
               } else {
                  cancel(var0);
               }
            } else {
               cancel(var0);
            }
         }
      }
   }

   private static boolean tryLoadRawFoodOnCampfire(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (!(var1.getBlockEntity(var2) instanceof CampfireBlockEntity var3)) {
         return false;
      } else {
         Container var10 = var0.bag();
         if (var10 == null) {
            return false;
         }

         int var5 = 0;

         for (int var6 = 0; var6 < var10.getContainerSize() && var5 < 4; var6++) {
            ItemStack var7 = var10.getItem(var6);
            if (!var7.isEmpty() && !BoryaCookingHelper.isDangerousRawOrBadFood(var7) && BoryaCookingHelper.isCookableRawFood(var7)) {
               while (!var7.isEmpty() && var5 < 4) {
                  Optional var8 = var3.getCookableRecipe(var7);
                  if (var8.isEmpty()) {
                     break;
                  }

                  int var9 = ((CampfireCookingRecipe)((RecipeHolder)var8.get()).comp_1933()).cookingTime();
                  if (!var3.placeFood(var0, var7, var9)) {
                     break;
                  }

                  var5++;
               }

               if (var7.isEmpty()) {
                  var10.setItem(var6, ItemStack.EMPTY);
               }
            }
         }

         if (var5 > 0) {
            var10.setChanged();
            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean ensureCampfireInBag(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (!var3.isEmpty() && (var3.is(Items.CAMPFIRE) || var3.is(Items.SOUL_CAMPFIRE))) {
            return true;
         }
      }

      int var8 = countMatching(var1, var0x -> var0x.is(ItemTags.LOGS));
      int var9 = countMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL));
      int var4 = countMatching(var1, var0x -> var0x.is(Items.STICK));
      int var5 = countMatching(var1, var0x -> var0x.is(ItemTags.PLANKS));
      if (var8 >= 3 && var9 >= 1) {
         int var6 = Math.max(0, 3 - var4);
         if (var6 == 0) {
            consumeMatching(var1, var0x -> var0x.is(ItemTags.LOGS), 3);
            consumeMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL), 1);
            consumeMatching(var1, var0x -> var0x.is(Items.STICK), 3);
         } else if (var5 >= 2) {
            consumeMatching(var1, var0x -> var0x.is(ItemTags.LOGS), 3);
            consumeMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL), 1);
            if (var4 > 0) {
               consumeMatching(var1, var0x -> var0x.is(Items.STICK), var4);
            }

            consumeMatching(var1, var0x -> var0x.is(ItemTags.PLANKS), 2);
            int var7 = 4 - var6;
            if (var7 > 0) {
               AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, var7));
            }
         } else {
            if (var8 < 4) {
               return false;
            }

            consumeMatching(var1, var0x -> var0x.is(ItemTags.LOGS), 4);
            consumeMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL), 1);
            if (var4 > 0) {
               consumeMatching(var1, var0x -> var0x.is(Items.STICK), var4);
            }

            AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.OAK_PLANKS, 2));
            int var10 = 4 - var6;
            if (var10 > 0) {
               AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, var10));
            }
         }

         AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.CAMPFIRE, 1));
         return true;
      } else {
         return false;
      }
   }

   private static int countMatching(Container var0, Predicate<ItemStack> var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty() && var1.test(var4)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static boolean consumeMatching(Container var0, Predicate<ItemStack> var1, int var2) {
      if (countMatching(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;

      for (int var4 = 0; var4 < var0.getContainerSize() && var3 > 0; var4++) {
         ItemStack var5 = var0.getItem(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            int var6 = Math.min(var3, var5.getCount());
            var5.shrink(var6);
            var3 -= var6;
            if (var5.isEmpty()) {
               var0.setItem(var4, ItemStack.EMPTY);
            }
         }
      }

      var0.setChanged();
      return var3 == 0;
   }

   private static ItemStack consumeOneCampfire(Container var0) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && (var2.is(Items.CAMPFIRE) || var2.is(Items.SOUL_CAMPFIRE))) {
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

   private static BlockPos findLitCampfireNearby(ServerLevel var0, BlockPos var1, int var2) {
      return CoreBugFixHooks.findBlockEntityNearby(var0, var1, var2, 2, 2, var0x -> {
         if (!(var0x instanceof CampfireBlockEntity)) {
            return false;
         }

         BlockState var1x = var0x.getBlockState();
         return !var1x.hasProperty(CampfireBlock.LIT) || Boolean.TRUE.equals(var1x.getValue(CampfireBlock.LIT));
      });
   }

   private static BlockPos findSafeCampfireSpot(BoryaEntity var0, ServerLevel var1, Entity var2) {
      BlockPos var3 = var0.blockPosition();

      for (int var4 = 2; var4 <= 4; var4++) {
         for (int var5 = -var4; var5 <= var4; var5++) {
            for (int var6 = -var4; var6 <= var4; var6++) {
               if (Math.abs(var5) + Math.abs(var6) >= 2) {
                  for (int var7 = -1; var7 <= 1; var7++) {
                     BlockPos var8 = var3.offset(var5, var7, var6);
                     if ((var2 == null || !var2.blockPosition().equals(var8)) && isValidCampfireSpot(var1, var8)) {
                        return var8.immutable();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isValidCampfireSpot(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      }

      BlockState var2 = var0.getBlockState(var1);
      if (var2.canBeReplaced() && var2.getFluidState().isEmpty()) {
         BlockState var3 = var0.getBlockState(var1.above());
         if (var3.isAir() && var3.getFluidState().isEmpty()) {
            BlockPos var4 = var1.below();
            BlockState var5 = var0.getBlockState(var4);
            return var5.isFaceSturdy(var0, var4, Direction.UP) && var5.getFluidState().isEmpty()
               ? !var5.is(BlockTags.LEAVES)
                  && !var5.is(BlockTags.WOOL)
                  && !var5.is(BlockTags.BEDS)
                  && !var5.is(Blocks.TNT)
               : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static Vec3 findCozySpotNearFire(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      for (Direction var4 : Plane.HORIZONTAL) {
         for (int var5 = 2; var5 >= 1; var5--) {
            BlockPos var6 = var2.relative(var4, var5);

            for (int var7 = -1; var7 <= 1; var7++) {
               BlockPos var8 = var6.offset(0, var7, 0);
               if (!var8.equals(var2)
                  && var1.getBlockState(var8).getCollisionShape(var1, var8).isEmpty()
                  && var1.getBlockState(var8.above()).getCollisionShape(var1, var8.above()).isEmpty()
                  && var1.getBlockState(var8.below()).isFaceSturdy(var1, var8.below(), Direction.UP)
                  && var1.getFluidState(var8).isEmpty()) {
                  return Vec3.atBottomCenterOf(var8);
               }
            }
         }
      }

      return Vec3.atBottomCenterOf(var0.blockPosition());
   }

   private static final class CampJob {
      BoryaCampHelper.Phase phase;
      UUID playerUuid;
      BlockPos campfirePos;
      Vec3 restSpot;
      boolean loadedMeat;
      boolean restedSpoken;
      long startedTick;
      long untilTick;
   }

   private enum Phase {
      WALK_PLACE,
      COOK_AND_REST;
   }
}
