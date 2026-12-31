package com.boryaaichat.voice;

import com.boryaaichat.BoryaActionBridge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.server.MinecraftServer;

public final class BoryaSmartOrders {
   private static final Map<UUID, BoryaSmartOrders.SmartJob> ACTIVE = new ConcurrentHashMap<>();
   private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b(\\d{1,3})\\b");
   private static final Pattern DIM_PATTERN = Pattern.compile("(\\d)\\s*[xх×*]\\s*(\\d)");

   private BoryaSmartOrders() {
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         ACTIVE.remove(var0.getUUID());
      }
   }

   public static void clearAll() {
      ACTIVE.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE.containsKey(var0.getUUID());
   }

   public static void reportToPlayer(BoryaEntity var0, ServerLevel var1, UUID var2, String var3) {
      if (var0 != null && var1 != null && var3 != null && !var3.isBlank()) {
         try {
            ServerPlayer var4 = var2 != null ? var1.getServer().getPlayerList().getPlayer(var2) : null;
            if (var4 != null && !var4.hasDisconnected() && var4.level() == var1) {
               var0.getLookControl().setLookAt(var4.getX(), var4.getEyeY(), var4.getZ(), 50.0F, 50.0F);
               BoryaActionBridge.speak(var0, var4, var3, "радость");
               var4.sendSystemMessage(Component.literal("§6✦ Боря §8» §f" + var3));
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static LivingEntity findAimedMob(ServerLevel var0, ServerPlayer var1, double var2) {
      if (var0 != null && var1 != null) {
         Vec3 var4 = var1.getEyePosition();
         Vec3 var5 = var1.getLookAngle().normalize();
         Vec3 var6 = var4.add(var5.scale(var2));
         AABB var7 = var1.getBoundingBox().expandTowards(var5.scale(var2)).inflate(2.0);
         LivingEntity var8 = null;
         double var9 = Double.MAX_VALUE;

         for (Entity var12 : var0.getEntities(
            var1, var7, var0x -> var0x instanceof LivingEntity var1x && var1x.isAlive() && !(var0x instanceof BoryaEntity) && !(var0x instanceof ServerPlayer)
         )) {
            LivingEntity var13 = (LivingEntity)var12;
            AABB var14 = var13.getBoundingBox().inflate(0.75);
            Optional var15 = var14.clip(var4, var6);
            if (var15.isPresent()) {
               double var16 = var4.distanceToSqr((Vec3)var15.get());
               if (var16 < var9) {
                  var9 = var16;
                  var8 = var13;
               }
            }
         }

         return var8;
      } else {
         return null;
      }
   }

   public static boolean trySmartAttack(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
         LivingEntity var5 = null;
         LivingEntity var6 = findAimedMob(var1, var2, 36.0);
         if (var6 != null && (var4.isEmpty() || var4.equals("aim") || mobMatchesRussian(var6, var4))) {
            var5 = var6;
         }

         if (var5 == null && !var4.isEmpty() && !var4.equals("aim")) {
            List var7 = var1.getEntitiesOfClass(
               LivingEntity.class,
               var0.getBoundingBox().inflate(30.0),
               var1x -> var1x.isAlive() && !(var1x instanceof BoryaEntity) && !(var1x instanceof ServerPlayer) && mobMatchesRussian(var1x, var4)
            );
            var7.sort(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var0)));
            if (!var7.isEmpty()) {
               var5 = (LivingEntity)var7.get(0);
            }
         }

         if (var5 == null) {
            List var8 = var1.getEntitiesOfClass(LivingEntity.class, var0.getBoundingBox().inflate(28.0), var0x -> var0x.isAlive() && var0x instanceof Enemy);
            var8.sort(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var0)));
            if (!var8.isEmpty()) {
               var5 = (LivingEntity)var8.get(0);
            }
         }

         if (var5 == null) {
            return false;
         }

         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         var0.setTarget(var5);
         var0.getNavigation().moveTo(var5, 1.3);
         var0.getLookControl().setLookAt(var5, 60.0F, 60.0F);
         return true;
      } else {
         return false;
      }
   }

   private static boolean mobMatchesRussian(LivingEntity var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType()).getPath().toLowerCase(Locale.ROOT);
         String var3 = var0.getType().getDescription().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (var3.contains(var1) || var2.contains(var1)) {
            return true;
         }

         if (var1.contains("скелет") && var2.contains("skeleton")) {
            return true;
         }

         if (!var1.contains("зомб") || !var2.contains("zombie") && !var2.contains("husk") && !var2.contains("drowned")) {
            if (var1.contains("крипер") && var2.contains("creeper")) {
               return true;
            }

            if (var1.contains("паук") && var2.contains("spider")) {
               return true;
            }

            if (var1.contains("эндер") && var2.contains("enderman")) {
               return true;
            }

            if (var1.contains("ведьм") && var2.contains("witch")) {
               return true;
            }

            if (var1.contains("пиглин") && var2.contains("piglin")) {
               return true;
            }

            if (var1.contains("ифрит") && var2.contains("blaze")) {
               return true;
            }

            if (var1.contains("гаст") && var2.contains("ghast")) {
               return true;
            }

            if (var1.contains("слиз") && var2.contains("slime")) {
               return true;
            }

            if (var1.contains("магм") && var2.contains("magma_cube")) {
               return true;
            }

            if (!var1.contains("разбойн") || !var2.contains("pillager") && !var2.contains("vindicator") && !var2.contains("evoker")) {
               if (var1.contains("утопл") && var2.contains("drowned")) {
                  return true;
               } else if (var1.contains("шалкер") && var2.contains("shulker")) {
                  return true;
               } else if (var1.contains("коров") && var2.contains("cow")) {
                  return true;
               } else if (var1.contains("свин") && var2.contains("pig")) {
                  return true;
               } else {
                  return var1.contains("овц") && var2.contains("sheep") ? true : var1.contains("кур") && var2.contains("chicken");
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean startLootPickup(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null) {
         List var3 = var1.getEntitiesOfClass(
            ItemEntity.class, var0.getBoundingBox().inflate(24.0), var0x -> var0x != null && var0x.isAlive() && !var0x.getItem().isEmpty()
         );
         if (var3.isEmpty()) {
            return false;
         }

         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         BoryaSmartOrders.SmartJob var4 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.LOOT, var1, var2.getUUID(), var1.getGameTime(), 280L);
         ACTIVE.put(var0.getUUID(), var4);
         return true;
      } else {
         return false;
      }
   }

   public static boolean startDigPit(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         int var4 = 3;
         int var5 = 3;
         byte var6 = 2;
         if (var3 != null) {
            Matcher var7 = DIM_PATTERN.matcher(var3.toLowerCase(Locale.ROOT));
            if (var7.find()) {
               var4 = Math.max(2, Math.min(5, Integer.parseInt(var7.group(1))));
               var5 = Math.max(2, Math.min(5, Integer.parseInt(var7.group(2))));
            }
         }

         BlockPos var16 = null;

         try {
            if (var2.pick(24.0, 0.0F, false) instanceof BlockHitResult var9 && var9.getType() == Type.BLOCK) {
               BlockPos var10 = var9.getBlockPos();
               if (var10.distSqr(var0.blockPosition()) <= 676.0) {
                  var16 = var10;
               }
            }
         } catch (Throwable var15) {
         }

         if (var16 == null) {
            var16 = var0.blockPosition().relative(var2.getDirection(), 2).below();
         }

         BoryaSmartOrders.SmartJob var17 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.PIT, var1, var2.getUUID(), var1.getGameTime(), 420L);
         int var18 = var4 / 2;
         int var19 = var5 / 2;

         for (int var11 = 0; var11 < var6; var11++) {
            for (int var12 = -var18; var12 <= var18 && var12 + var18 < var4; var12++) {
               for (int var13 = -var19; var13 <= var19 && var13 + var19 < var5; var13++) {
                  BlockPos var14 = var16.offset(var12, -var11, var13);
                  if (isSafeBreakableBlock(var1, var14)) {
                     var17.targets.add(var14);
                  }
               }
            }
         }

         if (var17.targets.isEmpty()) {
            return false;
         }

         var17.goalCount = var17.targets.size();
         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         ACTIVE.put(var0.getUUID(), var17);
         return true;
      } else {
         return false;
      }
   }

   public static boolean startBreakFarAim(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null) {
         BlockPos var4 = null;

         try {
            if (var2.pick(30.0, 0.0F, false) instanceof BlockHitResult var6 && var6.getType() == Type.BLOCK) {
               var4 = var6.getBlockPos();
            }
         } catch (Throwable var10) {
         }

         if (var4 != null && !(var4.distSqr(var0.blockPosition()) > 1024.0)) {
            BoryaSmartOrders.SmartJob var11 = new BoryaSmartOrders.SmartJob(
               BoryaSmartOrders.JobKind.BREAK_FAR, var1, var2.getUUID(), var1.getGameTime(), 300L
            );
            if (var3) {
               Direction var12 = var2.getDirection().getClockWise();

               for (int var7 = 0; var7 <= 1; var7++) {
                  for (int var8 = -1; var8 <= 1; var8++) {
                     BlockPos var9 = var4.above(var7).relative(var12, var8);
                     if (isSafeBreakableBlock(var1, var9)) {
                        var11.targets.add(var9);
                     }
                  }
               }
            } else if (isSafeBreakableBlock(var1, var4)) {
               var11.targets.add(var4);
            }

            if (var11.targets.isEmpty()) {
               return false;
            }

            var11.goalCount = var11.targets.size();
            cancel(var0);
            BoryaSmartBuildTask.cancel(var0);
            ACTIVE.put(var0.getUUID(), var11);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean startPlaceAtAim(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (findMatchingBlockSlot(var0, var4) < 0) {
            return false;
         }

         BlockPos var5 = null;

         try {
            if (var2.pick(24.0, 0.0F, false) instanceof BlockHitResult var7 && var7.getType() == Type.BLOCK) {
               BlockPos var8 = var7.getBlockPos();
               if (var8.distSqr(var0.blockPosition()) <= 676.0) {
                  var5 = var8.relative(var7.getDirection());
               }
            }
         } catch (Throwable var9) {
         }

         if (var5 == null) {
            var5 = var0.blockPosition().relative(var2.getDirection(), 1);
         }

         BoryaSmartOrders.SmartJob var10 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.PLACE_AIM, var1, var2.getUUID(), var1.getGameTime(), 220L);
         var10.targets.add(var5);
         var10.itemKeyword = var4;
         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         ACTIVE.put(var0.getUUID(), var10);
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasQuantityHint(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е');
         return NUMBER_PATTERN.matcher(var1).find() || var1.contains("half") || var1.contains("половин");
      } else {
         return false;
      }
   }

   public static String tryGiveWithQuantity(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var0.bag() != null) {
         String var4 = var3 == null ? "" : var3.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
         boolean var5 = var4.contains("half") || var4.contains("половин");
         int var6 = -1;
         Matcher var7 = NUMBER_PATTERN.matcher(var4);
         if (var7.find()) {
            var6 = Math.max(1, Math.min(256, Integer.parseInt(var7.group(1))));
         }

         String var8 = var4.replaceAll("\\b\\d{1,3}\\b", "").replace("half", "").replace("половину", "").replace("половина", "").replace(":", " ").trim();
         Container var9 = var0.bag();
         int var10 = 0;
         ArrayList var11 = new ArrayList();
         int var12 = Math.min(54, var9.getContainerSize());

         for (int var13 = 0; var13 < var12; var13++) {
            ItemStack var14 = var9.getItem(var13);
            if (!var14.isEmpty() && itemStackMatchesRussian(var14, var8)) {
               var11.add(var13);
               var10 += var14.getCount();
            }
         }

         if (var10 <= 0) {
            return "NONE";
         }

         int var26 = var5 ? Math.max(1, var10 / 2) : (var6 > 0 ? Math.min(var6, var10) : Math.min(64, var10));
         int var27 = var26;
         int var15 = 0;
         Vec3 var16 = var2.getEyePosition().subtract(var0.getEyePosition());
         double var17 = Math.max(0.1, var16.length());
         Vec3 var19 = var16.scale(Math.min(0.42, var17 * 0.08) / var17).add(0.0, 0.18, 0.0);

         for (int var21 : var11) {
            if (var27 <= 0) {
               break;
            }

            ItemStack var22 = var9.getItem(var21);
            if (!var22.isEmpty()) {
               int var23 = Math.min(var27, var22.getCount());
               ItemStack var24 = var22.copyWithCount(var23);
               var22.shrink(var23);
               if (var22.isEmpty()) {
                  var9.setItem(var21, ItemStack.EMPTY);
               }

               ItemEntity var25 = new ItemEntity(var1, var0.getX(), var0.getEyeY() - 0.2, var0.getZ(), var24);
               var25.setDeltaMovement(var19);
               var25.setPickUpDelay(10);
               var1.addFreshEntity(var25);
               var27 -= var23;
               var15 += var23;
            }
         }

         var9.setChanged();
         var0.swing(InteractionHand.MAIN_HAND);
         var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.15F);
         return var6 > 0 && var15 < var6 ? "PARTIAL:" + var15 : "OK:" + var15;
      } else {
         return null;
      }
   }

   public static boolean tryAutoGatherThenBuild(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, int var3, Runnable var4) {
      if (var0 != null && var1 != null && var2 != null && var4 != null) {
         BlockPos var5 = var0.blockPosition();
         BoryaSmartOrders.SmartJob var6 = new BoryaSmartOrders.SmartJob(
            BoryaSmartOrders.JobKind.AUTO_GATHER_BLOCKS, var1, var2.getUUID(), var1.getGameTime(), 240L
         );
         var6.goalCount = Math.max(4, Math.min(12, var3));
         var6.onComplete = var4;

         for (int var7 = 1; var7 <= 8 && var6.targets.size() < var6.goalCount + 4; var7++) {
            for (int var8 = -var7; var8 <= var7 && var6.targets.size() < var6.goalCount + 4; var8++) {
               for (int var9 = -var7; var9 <= var7 && var6.targets.size() < var6.goalCount + 4; var9++) {
                  if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                     for (int var10 = 1; var10 >= -1; var10--) {
                        BlockPos var11 = var5.offset(var8, var10, var9);
                        if (!var11.equals(var5.below()) && isSafeNaturalGatherBlock(var1, var11)) {
                           var6.targets.add(var11);
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (var6.targets.size() < 2) {
            return false;
         }

         cancel(var0);
         ACTIVE.put(var0.getUUID(), var6);
         reportToPlayer(var0, var1, var2.getUUID(), "Блоков нет — ща быстро копну рядом и сразу построюсь!");
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasPickaxe(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (!isPickaxe(var0.getMainHandItem()) && !isPickaxe(var0.getOffhandItem())) {
         Container var1 = var0.bag();
         if (var1 != null) {
            int var2 = Math.min(54, var1.getContainerSize());

            for (int var3 = 0; var3 < var2; var3++) {
               if (isPickaxe(var1.getItem(var3))) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean canCraftPickaxeFromBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         int var1 = 0;
         int var2 = 0;
         int var3 = 0;
         int var4 = 0;
         Container var5 = var0.bag();
         int var6 = Math.min(54, var5.getContainerSize());

         for (int var7 = 0; var7 < var6; var7++) {
            ItemStack var8 = var5.getItem(var7);
            if (!var8.isEmpty()) {
               if (var8.is(ItemTags.PLANKS)) {
                  var1 += var8.getCount();
               } else if (var8.is(ItemTags.LOGS)) {
                  var2 += var8.getCount();
               } else if (!var8.is(Blocks.COBBLESTONE.asItem()) && !var8.is(Blocks.COBBLED_DEEPSLATE.asItem())) {
                  if (BuiltInRegistries.ITEM.getKey(var8.getItem()).getPath().equals("stick")) {
                     var4 += var8.getCount();
                  }
               } else {
                  var3 += var8.getCount();
               }
            }
         }

         int var10 = var1 + var2 * 4;
         boolean var11 = var4 >= 2 || var10 >= 2;
         boolean var9 = var3 >= 3 || (var4 >= 2 ? var10 >= 3 : var10 >= 5);
         return var11 && var9;
      } else {
         return false;
      }
   }

   public static boolean hasNearbyTrees(ServerLevel var0, BoryaEntity var1, int var2) {
      if (var0 != null && var1 != null) {
         BlockPos var3 = var1.blockPosition();
         int var4 = Math.min(44, var2);

         for (int var5 = -var4; var5 <= var4; var5 += 2) {
            for (int var6 = -var4; var6 <= var4; var6 += 2) {
               if (var5 * var5 + var6 * var6 <= var4 * var4) {
                  int var7 = var3.getX() + var5;
                  int var8 = var3.getZ() + var6;
                  if (var0.hasChunkAt(new BlockPos(var7, var3.getY(), var8))) {
                     for (byte var9 = -6; var9 <= 14; var9 += 2) {
                        BlockPos var10 = new BlockPos(var7, var3.getY() + var9, var8);
                        if (var0.getBlockState(var10).is(BlockTags.LOGS)) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static int parseRequestedCount(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Matcher var1 = NUMBER_PATTERN.matcher(var0);
         return var1.find() ? Math.max(1, Math.min(128, Integer.parseInt(var1.group(1)))) : 0;
      } else {
         return 0;
      }
   }

   public static void startWoodCountWatcher(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, int var3) {
      if (var0 != null && var1 != null && var2 != null && var3 > 0) {
         BoryaSmartOrders.SmartJob var4 = new BoryaSmartOrders.SmartJob(
            BoryaSmartOrders.JobKind.WOOD_COUNT, var1, var2.getUUID(), var1.getGameTime(), 1200L
         );
         var4.initialBagLogs = countLogsInBag(var0);
         var4.goalCount = var3;
         ACTIVE.put(var0.getUUID(), var4);
      }
   }

   private static int countLogsInBag(BoryaEntity var0) {
      int var1 = 0;
      if (var0.getMainHandItem().is(ItemTags.LOGS)) {
         var1 += var0.getMainHandItem().getCount();
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.getContainerSize());

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = var2.getItem(var4);
            if (var5.is(ItemTags.LOGS)) {
               var1 += var5.getCount();
            }
         }
      }

      return var1;
   }

   public static void tickAll(MinecraftServer var0) {
      if (!ACTIVE.isEmpty() && var0 != null) {
         Iterator var1 = ACTIVE.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            BoryaSmartOrders.SmartJob var3 = (BoryaSmartOrders.SmartJob)var2.getValue();
            if (var3 != null && var3.level != null) {
               long var4 = var3.level.getGameTime();
               if (var4 > var3.untilTick) {
                  var1.remove();
               } else if (!(
                  var3.level.getEntity((UUID)var2.getKey()) instanceof BoryaEntity var7
                     && var7.isAlive()
                     && !var7.isSleeping()
                     && var7.level() == var3.level
               )) {
                  var1.remove();
               } else if (var4 >= var3.nextStepTick) {
                  var3.nextStepTick = var4 + 5L;

                  boolean var8 = switch (var3.kind) {
                     case LOOT -> tickLoot(var7, var3);
                     case PIT, BREAK_FAR -> tickBreakList(var7, var3);
                     case PLACE_AIM -> tickPlaceAim(var7, var3);
                     case AUTO_GATHER_BLOCKS -> tickAutoGather(var7, var3);
                     case WOOD_COUNT -> tickWoodCount(var7, var3);
                  };
                  if (!var8) {
                     Runnable var9 = var3.onComplete;
                     var1.remove();
                     if (var9 != null) {
                        try {
                           var9.run();
                        } catch (Throwable var11) {
                        }
                     }
                  }
               }
            } else {
               var1.remove();
            }
         }
      }
   }

   private static boolean tickLoot(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      ServerLevel var2 = var1.level;
      List var3 = var2.getEntitiesOfClass(
         ItemEntity.class, var0.getBoundingBox().inflate(24.0), var0x -> var0x != null && var0x.isAlive() && !var0x.getItem().isEmpty()
      );
      if (var3.isEmpty()) {
         if (var1.doneCount > 0) {
            reportToPlayer(var0, var2, var1.playerId, "Собрал " + var1.doneCount + " шт. с земли в мешок!");
         }

         return false;
      } else {
         var3.sort(Comparator.comparingDouble(var1x -> var1x.distanceToSqr(var0)));
         ItemEntity var4 = (ItemEntity)var3.get(0);
         if (var0.distanceToSqr(var4) <= 6.25) {
            ItemStack var5 = var4.getItem().copy();
            int var6 = insertIntoBag(var0, var5);
            if (var6 > 0) {
               var1.doneCount += var6;
               var0.swing(InteractionHand.MAIN_HAND);
               var2.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 1.2F);
               if (var5.isEmpty()) {
                  var4.discard();
               } else {
                  var4.setItem(var5);
               }

               return true;
            } else {
               reportToPlayer(var0, var2, var1.playerId, "Мешок забит! Собрал " + var1.doneCount + " шт.");
               return false;
            }
         } else {
            var0.getNavigation().moveTo(var4, 1.3);
            return true;
         }
      }
   }

   private static boolean tickBreakList(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      ServerLevel var2 = var1.level;

      while (!var1.targets.isEmpty() && !isSafeBreakableBlock(var2, var1.targets.get(0))) {
         var1.targets.remove(0);
      }

      if (var1.targets.isEmpty()) {
         if (var1.doneCount > 0) {
            String var6 = var1.kind == BoryaSmartOrders.JobKind.PIT
               ? "Выкопал яму (" + var1.doneCount + " бл.)!"
               : "Сломал указанные блоки (" + var1.doneCount + " шт.)!";
            reportToPlayer(var0, var2, var1.playerId, var6);
         }

         return false;
      } else {
         BlockPos var3 = var1.targets.get(0);
         if (var0.blockPosition().distSqr(var3) <= 22.0) {
            var0.getNavigation().stop();
            faceBlock(var0, var3);
            BlockState var4 = var2.getBlockState(var3);
            if (var2.destroyBlock(var3, false, var0)) {
               ItemStack var5 = new ItemStack(var4.getBlock().asItem());
               if (!var5.isEmpty()) {
                  insertIntoBag(var0, var5);
               }

               var0.swing(InteractionHand.MAIN_HAND);
               var1.doneCount++;
            }

            var1.targets.remove(0);
            var1.stuckSteps = 0;
            return true;
         } else {
            if (stepApproachOrUnstick(var0, var2, var1, var3)) {
               return true;
            }

            var1.targets.remove(0);
            return !var1.targets.isEmpty();
         }
      }
   }

   private static boolean tickPlaceAim(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      ServerLevel var2 = var1.level;
      if (var1.targets.isEmpty()) {
         return false;
      }

      BlockPos var3 = var1.targets.get(0);
      if (var0.blockPosition().distSqr(var3) <= 22.0) {
         var0.getNavigation().stop();
         int var4 = findMatchingBlockSlot(var0, var1.itemKeyword);
         if (var4 < 0) {
            reportToPlayer(var0, var2, var1.playerId, "В мешке не нашлось нужного блока для установки.");
            return false;
         }

         Container var5 = var0.bag();
         ItemStack var6 = var5.getItem(var4);
         if (var6.getItem() instanceof BlockItem var7) {
            BlockState var11 = var2.getBlockState(var3);
            if (var11.isAir() || var11.canBeReplaced() || var11.is(Blocks.PINK_PETALS) || var11.is(BlockTags.FLOWERS)) {
               if (!var11.isAir()) {
                  var2.destroyBlock(var3, true, var0);
               }

               BlockState var9 = var7.getBlock().defaultBlockState();
               if (var2.setBlock(var3, var9, 3)) {
                  var6.shrink(1);
                  if (var6.isEmpty()) {
                     var5.setItem(var4, ItemStack.EMPTY);
                  }

                  var5.setChanged();
                  var0.swing(InteractionHand.MAIN_HAND);
                  SoundType var10 = var9.getSoundType();
                  var2.playSound(null, var3, var10.getPlaceSound(), SoundSource.BLOCKS, 0.8F, var10.getPitch());
                  reportToPlayer(var0, var2, var1.playerId, "Поставил «" + var9.getBlock().getName().getString() + "» туда, куда ты указал!");
               }
            }
         }

         return false;
      } else {
         return stepApproachOrUnstick(var0, var2, var1, var3);
      }
   }

   private static boolean tickAutoGather(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      ServerLevel var2 = var1.level;
      if (BoryaSmartBuildTask.countBuildingBlocks(var0) >= var1.goalCount) {
         return false;
      }

      while (!var1.targets.isEmpty() && !isSafeNaturalGatherBlock(var2, var1.targets.get(0))) {
         var1.targets.remove(0);
      }

      if (var1.targets.isEmpty()) {
         if (BoryaSmartBuildTask.countBuildingBlocks(var0) <= 0) {
            var1.onComplete = null;
            reportToPlayer(var0, var2, var1.playerId, "Не нашлось блоков рядом — скинь земли или булыжника!");
         }

         return false;
      } else {
         BlockPos var3 = var1.targets.get(0);
         if (var0.blockPosition().distSqr(var3) <= 20.0) {
            BlockState var4 = var2.getBlockState(var3);
            if (var2.destroyBlock(var3, false, var0)) {
               Block var5 = var4.is(Blocks.GRASS_BLOCK)
                  ? Blocks.DIRT
                  : (var4.is(Blocks.STONE) ? Blocks.COBBLESTONE : var4.getBlock());
               insertIntoBag(var0, new ItemStack(var5.asItem()));
               var0.swing(InteractionHand.MAIN_HAND);
               var1.doneCount++;
            }

            var1.targets.remove(0);
            return true;
         } else {
            if (stepApproachOrUnstick(var0, var2, var1, var3)) {
               return true;
            }

            var1.targets.remove(0);
            return true;
         }
      }
   }

   private static boolean tickWoodCount(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      int var2 = countLogsInBag(var0) - var1.initialBagLogs;
      if (var2 >= var1.goalCount) {
         try {
            if (var0.tasks() != null) {
               var0.tasks().прервать(var0, "готово");
            }
         } catch (Throwable var4) {
         }

         reportToPlayer(var0, var1.level, var1.playerId, "Нарубил " + var2 + " брёвен, как ты просил!");
         return false;
      } else {
         return true;
      }
   }

   private static boolean stepApproachOrUnstick(BoryaEntity var0, ServerLevel var1, BoryaSmartOrders.SmartJob var2, BlockPos var3) {
      BlockPos var4 = var0.blockPosition();
      if (var2.lastPos != null && var2.lastPos.equals(var4)) {
         var2.stuckSteps++;
         if (var2.stuckSteps == 3) {
            BlockPos var5 = var4.relative(var0.getDirection());
            BlockState var6 = var1.getBlockState(var5);
            if (var6.is(BlockTags.LEAVES) || var6.is(Blocks.PINK_PETALS) || var6.is(BlockTags.FLOWERS)) {
               var1.destroyBlock(var5, true, var0);
            }

            if (var0.onGround()) {
               var0.setDeltaMovement(var0.getDeltaMovement().x, 0.44, var0.getDeltaMovement().z);
               var0.hurtMarked = true;
            }
         } else if (var2.stuckSteps >= 7) {
            return false;
         }
      } else {
         var2.stuckSteps = 0;
         var2.lastPos = var4;
      }

      var0.getNavigation().moveTo(var3.getX() + 0.5, var3.getY(), var3.getZ() + 0.5, 1.25);
      faceBlock(var0, var3);
      return true;
   }

   private static void faceBlock(BoryaEntity var0, BlockPos var1) {
      try {
         Vec3 var2 = Vec3.atCenterOf(var1);
         var0.getLookControl().setLookAt(var2.x, var2.y, var2.z, 60.0F, 60.0F);
      } catch (Throwable var3) {
      }
   }

   private static boolean isSafeBreakableBlock(ServerLevel var0, BlockPos var1) {
      if (var1.getY() > var0.getMinY() + 1 && var1.getY() < var0.getMaxY() - 1) {
         BlockState var2 = var0.getBlockState(var1);
         if (!var2.isAir() && var2.getFluidState().isEmpty() && !var2.hasBlockEntity()) {
            float var3 = var2.getDestroySpeed(var0, var1);
            if (!(var3 < 0.0F) && !(var3 > 15.0F)) {
               Block var4 = var2.getBlock();
               if (var4 != Blocks.NETHER_PORTAL && var4 != Blocks.END_PORTAL && var4 != Blocks.END_GATEWAY && var4 != Blocks.CRAFTING_TABLE) {
                  String var5 = BuiltInRegistries.BLOCK.getKey(var4).getPath().toLowerCase(Locale.ROOT);
                  return !var5.contains("bed") && !var5.contains("chest") && !var5.contains("furnace") && !var5.contains("shulker");
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isSafeNaturalGatherBlock(ServerLevel var0, BlockPos var1) {
      if (!isSafeBreakableBlock(var0, var1)) {
         return false;
      }

      Block var2 = var0.getBlockState(var1).getBlock();
      return var2 == Blocks.DIRT
         || var2 == Blocks.GRASS_BLOCK
         || var2 == Blocks.COARSE_DIRT
         || var2 == Blocks.NETHERRACK
         || var2 == Blocks.END_STONE
         || var2 == Blocks.STONE
         || var2 == Blocks.COBBLESTONE
         || var2 == Blocks.DEEPSLATE
         || var2 == Blocks.SANDSTONE
         || var2 == Blocks.TUFF
         || var2 == Blocks.ANDESITE
         || var2 == Blocks.DIORITE
         || var2 == Blocks.GRANITE;
   }

   private static int findMatchingBlockSlot(BoryaEntity var0, String var1) {
      Container var2 = var0.bag();
      if (var2 == null) {
         return -1;
      }

      int var3 = Math.min(54, var2.getContainerSize());

      for (int var4 = 0; var4 < var3; var4++) {
         ItemStack var5 = var2.getItem(var4);
         if (!var5.isEmpty() && var5.getItem() instanceof BlockItem && itemStackMatchesRussian(var5, var1)) {
            return var4;
         }
      }

      return -1;
   }

   private static boolean itemStackMatchesRussian(ItemStack var0, String var1) {
      if (var1 != null && !var1.isBlank() && !var1.equals("all") && !var1.equals("блок")) {
         String var2 = BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath().toLowerCase(Locale.ROOT);
         String var3 = var0.getHoverName().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (var3.contains(var1) || var2.contains(var1)) {
            return true;
         }

         if (var1.contains("ед") && var0.has(DataComponents.FOOD)) {
            return true;
         }

         if (!var1.contains("булыж") && !var1.contains("камен") || !var2.contains("cobblestone") && !var2.equals("stone")) {
            if (!var1.contains("земл") || !var2.equals("dirt") && !var2.equals("grass_block")) {
               if ((var1.contains("брев") || var1.contains("дерев") || var1.contains("дров")) && var0.is(ItemTags.LOGS)) {
                  return true;
               } else if (var1.contains("доск") && var0.is(ItemTags.PLANKS)) {
                  return true;
               } else if (var1.contains("факел") && var2.contains("torch")) {
                  return true;
               } else if (var1.contains("верстак") && var2.equals("crafting_table")) {
                  return true;
               } else if (var1.contains("сундук") && var2.contains("chest")) {
                  return true;
               } else if (var1.contains("печк") && var2.contains("furnace")) {
                  return true;
               } else if (var1.contains("желез") && var2.contains("iron")) {
                  return true;
               } else if (var1.contains("алмаз") && var2.contains("diamond")) {
                  return true;
               } else {
                  return (var1.contains("угол") || var1.contains("угл")) && var2.contains("coal") ? true : var1.contains("палк") && var2.equals("stick");
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private static boolean isPickaxe(ItemStack var0) {
      return var0 != null
         && !var0.isEmpty()
         && (var0.getItem() instanceof PickaxeItem || BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath().endsWith("_pickaxe"));
   }

   private static int insertIntoBag(BoryaEntity var0, ItemStack var1) {
      if (var0 != null && var0.bag() != null && var1 != null && !var1.isEmpty()) {
         Container var2 = var0.bag();
         int var3 = Math.min(54, var2.getContainerSize());
         int var4 = var1.getCount();

         for (int var5 = 0; var5 < var3 && !var1.isEmpty(); var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (!var6.isEmpty() && ItemStack.isSameItemSameComponents(var6, var1) && var6.getCount() < var6.getMaxStackSize()) {
               int var7 = Math.min(var1.getCount(), var6.getMaxStackSize() - var6.getCount());
               var6.grow(var7);
               var1.shrink(var7);
            }
         }

         for (int var8 = 0; var8 < var3 && !var1.isEmpty(); var8++) {
            if (var2.getItem(var8).isEmpty()) {
               var2.setItem(var8, var1.copy());
               var1.setCount(0);
            }
         }

         var2.setChanged();
         return var4 - var1.getCount();
      } else {
         return 0;
      }
   }

   private enum JobKind {
      LOOT,
      PIT,
      BREAK_FAR,
      PLACE_AIM,
      AUTO_GATHER_BLOCKS,
      WOOD_COUNT;
   }

   private static final class SmartJob {
      final BoryaSmartOrders.JobKind kind;
      final ServerLevel level;
      final UUID playerId;
      final long untilTick;
      long nextStepTick;
      final List<BlockPos> targets = new ArrayList<>();
      String itemKeyword = "";
      int doneCount = 0;
      int goalCount = 0;
      int initialBagLogs = 0;
      int stuckSteps = 0;
      BlockPos lastPos = null;
      Runnable onComplete = null;

      SmartJob(BoryaSmartOrders.JobKind var1, ServerLevel var2, UUID var3, long var4, long var6) {
         this.kind = var1;
         this.level = var2;
         this.playerId = var3;
         this.untilTick = var4 + var6;
         this.nextStepTick = var4 + 2L;
      }
   }
}
