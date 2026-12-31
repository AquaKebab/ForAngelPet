package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class FriendLootRescueTask implements Task {
   private FriendLootRescueTask.Phase phase = FriendLootRescueTask.Phase.COLLECT;
   private int repathCooldown = 0;
   private int guardTicks = 0;
   private int returnTicks = 0;
   private long nextReturnRetryTick = 0L;
   private int collectApproachTicks = 0;
   private int dropChaseTicks = 0;
   private UUID lastChasedDrop = null;
   private final Set<UUID> skippedDrops = new HashSet<>();
   private ItemStack savedOffhand = ItemStack.EMPTY;
   private Item heldOffhandItem = null;
   private boolean finished = false;

   @Override
   public String name() {
      return "addon_friend_loot_rescue";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public String doing() {
      return switch (this.phase) {
         case COLLECT -> "собирает твои вещи после гибели";
         case GUARD -> "сторожит твои спасённые вещи";
         case RETURN -> "возвращает тебе спасённый лут";
      };
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (!AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
            return false;
         }

         if (var1.isAlive()
            && !var1.погиб()
            && !var1.вОбмороке()
            && !var1.isSleeping()
            && !var1.isPassenger()
            && !ElytraFlightHelper.isFlying(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
            AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
            ServerPlayer var5 = findOwner(var3, var4);
            if (!(var1.meters().value("сытость") < 2.5) || var5 != null && !(var1.distanceToSqr(var5) > 256.0)) {
               if (!var4.rescuedItems.isEmpty()) {
                  if (var5 != null
                     && var5.isAlive()
                     && !var5.isSpectator()
                     && var1.distanceToSqr(var5) <= 324.0
                     && var3.getGameTime() >= this.nextReturnRetryTick) {
                     return true;
                  }

                  boolean var6 = var4.rescueDeathDim == null || var3.dimension().equals(var4.rescueDeathDim);
                  return var4.rescueDeathPos != null
                     && var6
                     && var3.getGameTime() <= var4.rescueUntilTick
                     && var1.blockPosition().distSqr(var4.rescueDeathPos) <= 1936.0;
               } else {
                  return var4.rescueDeathPos != null
                        && (var4.rescueDeathDim == null || var3.dimension().equals(var4.rescueDeathDim))
                        && var3.getGameTime() <= var4.rescueUntilTick
                     ? var1.blockPosition().distSqr(var4.rescueDeathPos) <= 1936.0
                     : false;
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

   @Override
   public void begin(BoryaEntity var1) {
      this.finished = false;
      this.repathCooldown = 0;
      this.guardTicks = 0;
      this.collectApproachTicks = 0;
      this.dropChaseTicks = 0;
      this.lastChasedDrop = null;
      this.skippedDrops.clear();
      this.savedOffhand = var1.getOffhandItem().copy();
      this.heldOffhandItem = null;
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      long var3 = var1.level() != null ? var1.level().getGameTime() : 0L;
      boolean var5 = var2.rescueDeathDim == null || var1.level() != null && var1.level().dimension().equals(var2.rescueDeathDim);
      this.returnTicks = 0;
      this.phase = var2.rescueDeathPos != null && var5 && var3 <= var2.rescueUntilTick && var2.rescuedItems.size() < 42
         ? FriendLootRescueTask.Phase.COLLECT
         : FriendLootRescueTask.Phase.GUARD;
      AddonBoryaState.setStatus(var1, "Спасает твои вещи", Items.CHEST);
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         ServerPlayer var5 = findOwner(var3, var4);
         if (var5 != null
            && var5.isAlive()
            && !var5.isSpectator()
            && !var4.rescuedItems.isEmpty()
            && var1.distanceToSqr(var5) <= 256.0
            && this.phase == FriendLootRescueTask.Phase.GUARD
            && var3.getGameTime() >= this.nextReturnRetryTick) {
            this.enterReturnPhase(var1, var4, var5);
         }

         switch (this.phase) {
            case COLLECT:
               this.tickCollect(var1, var3, var4, var5);
               break;
            case GUARD:
               this.tickGuard(var1, var3, var4, var5);
               break;
            case RETURN:
               this.tickReturn(var1, var3, var4, var5);
         }
      } else {
         this.finished = true;
      }
   }

   private void tickCollect(BoryaEntity var1, ServerLevel var2, AddonBoryaState.Data var3, ServerPlayer var4) {
      BlockPos var5 = var3.rescueDeathPos;
      long var6 = var2.getGameTime();
      boolean var8 = var3.rescueDeathDim == null || var2.dimension().equals(var3.rescueDeathDim);
      if (var5 != null && var8 && var6 <= var3.rescueUntilTick && var2.isLoaded(var5)) {
         if (var1.blockPosition().distSqr(var5) > 16.0) {
            if (++this.collectApproachTicks > 240) {
               if (var3.rescuedItems.isEmpty()) {
                  var3.rescueDeathPos = null;
                  this.finished = true;
               } else {
                  this.phase = FriendLootRescueTask.Phase.GUARD;
                  this.guardTicks = 0;
                  var1.stop();
               }

               return;
            }

            var1.setSprinting(true);
            if (this.repathCooldown <= 0) {
               var1.sendTo(var5);
               this.repathCooldown = 10;
            }

            var1.eyes().смотреть(Vec3.atCenterOf(var5), false);
         } else {
            this.collectApproachTicks = 0;
            var1.setSprinting(false);
            AABB var9 = new AABB(var5).inflate(7.5, 4.0, 7.5);
            List var10 = var2.getEntitiesOfClass(
               ItemEntity.class,
               var9,
               var2x -> var2x.isAlive()
                  && !var2x.getItem().isEmpty()
                  && var3.rescuedItems.size() < 42
                  && !this.skippedDrops.contains(var2x.getUUID())
            );
            var10.sort(Comparator.comparingDouble(var1::distanceToSqr));
            if (!var10.isEmpty()) {
               ItemEntity var11 = (ItemEntity)var10.get(0);
               if (var1.distanceToSqr(var11) <= 9.0) {
                  this.dropChaseTicks = 0;
                  this.lastChasedDrop = null;

                  for (ItemEntity var13 : var10) {
                     if (var3.rescuedItems.size() >= 42) {
                        break;
                     }

                     if (var1.distanceToSqr(var13) <= 9.5 && var13.isAlive() && !var13.getItem().isEmpty()) {
                        var3.rescuedItems.add(var13.getItem().copy());
                        var13.discard();
                     }
                  }

                  var1.swing(InteractionHand.MAIN_HAND);
                  var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.25F);
                  var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var1.getX(), var1.getY() + 0.9, var1.getZ(), 5, 0.3, 0.3, 0.3, 0.04);
                  AddonBoryaState.setStatus(var1, "Спас вещей: " + var3.rescuedItems.size(), Items.CHEST);
               } else {
                  if (var11.getUUID().equals(this.lastChasedDrop)) {
                     if (++this.dropChaseTicks > 80) {
                        this.skippedDrops.add(var11.getUUID());
                        this.dropChaseTicks = 0;
                        this.lastChasedDrop = null;
                        return;
                     }
                  } else {
                     this.lastChasedDrop = var11.getUUID();
                     this.dropChaseTicks = 0;
                  }

                  if (this.repathCooldown <= 0) {
                     var1.sendTo(var11.blockPosition());
                     this.repathCooldown = 8;
                  }
               }
            } else if (++this.guardTicks >= 30) {
               if (var3.rescuedItems.isEmpty()) {
                  var3.rescueDeathPos = null;
                  this.finished = true;
               } else if (var4 != null && var4.isAlive() && var1.distanceToSqr(var4) <= 256.0) {
                  this.enterReturnPhase(var1, var3, var4);
               } else {
                  this.phase = FriendLootRescueTask.Phase.GUARD;
                  this.guardTicks = 0;
                  var1.stop();
                  AddonBoryaState.setStatus(var1, "Сторожит твои вещи (" + var3.rescuedItems.size() + ")", Items.SHIELD);
               }
            }
         }
      } else {
         if (var3.rescuedItems.isEmpty()) {
            if (var8 && (var5 == null || var6 > var3.rescueUntilTick)) {
               var3.rescueDeathPos = null;
            }

            this.finished = true;
         } else {
            this.phase = FriendLootRescueTask.Phase.GUARD;
            this.guardTicks = 0;
            var1.stop();
         }
      }
   }

   private void tickGuard(BoryaEntity var1, ServerLevel var2, AddonBoryaState.Data var3, ServerPlayer var4) {
      if (var3.rescuedItems.isEmpty()) {
         var3.rescueDeathPos = null;
         this.finished = true;
      } else {
         this.guardTicks++;
         if (this.guardTicks % 40 == 0) {
            var1.осматриваться();
         }

         boolean var5 = var3.rescueDeathDim == null || var2.dimension().equals(var3.rescueDeathDim);
         long var6 = var2.getGameTime();
         if (var5
            && var3.rescueDeathPos != null
            && var6 <= var3.rescueUntilTick
            && var2.isLoaded(var3.rescueDeathPos)
            && var1.blockPosition().distSqr(var3.rescueDeathPos) <= 36.0
            && this.guardTicks % 30 == 0
            && var3.rescuedItems.size() < 42) {
            AABB var8 = new AABB(var3.rescueDeathPos).inflate(5.0, 3.0, 5.0);

            for (ItemEntity var10 : var2.getEntitiesOfClass(
               ItemEntity.class, var8, var1x -> var1x.isAlive() && !var1x.getItem().isEmpty() && !this.skippedDrops.contains(var1x.getUUID())
            )) {
               if (var3.rescuedItems.size() >= 42) {
                  break;
               }

               var3.rescuedItems.add(var10.getItem().copy());
               var10.discard();
            }
         }

         if (var4 != null && var4.isAlive() && !var4.isSpectator() && var1.distanceToSqr(var4) <= 324.0 && var6 >= this.nextReturnRetryTick) {
            this.enterReturnPhase(var1, var3, var4);
         } else if (this.guardTicks <= 600 && (var3.rescueDeathPos == null || var6 <= var3.rescueUntilTick)) {
            if (var5
               && var3.rescueDeathPos != null
               && var2.isLoaded(var3.rescueDeathPos)
               && var1.blockPosition().distSqr(var3.rescueDeathPos) > 25.0
               && this.repathCooldown <= 0) {
               var1.sendTo(var3.rescueDeathPos);
               this.repathCooldown = 20;
            }
         } else {
            this.finished = true;
         }
      }
   }

   private void enterReturnPhase(BoryaEntity var1, AddonBoryaState.Data var2, ServerPlayer var3) {
      this.phase = FriendLootRescueTask.Phase.RETURN;
      this.repathCooldown = 0;
      this.returnTicks = 0;
      if (!var2.rescuedItems.isEmpty()) {
         Item var4 = var2.rescuedItems.get(0).getItem();
         var1.показывать(true);
         AddonBoryaState.setStatus(var1, "Несёт твои спасённые вещи!", var4);
      }

      var1.eyes().смотреть(var3);
      var1.eyes().лицоРеплики(9, 3.5F);
   }

   private void tickReturn(BoryaEntity var1, ServerLevel var2, AddonBoryaState.Data var3, ServerPlayer var4) {
      if (var3.rescuedItems.isEmpty()) {
         var3.rescueDeathPos = null;
         this.finished = true;
      } else if (var4 != null && var4.isAlive() && !var4.isSpectator()) {
         double var5 = var1.distanceToSqr(var4);
         if (var5 > 1024.0 || ++this.returnTicks > 200) {
            var1.показывать(false);
            this.restoreOffhand(var1);
            this.nextReturnRetryTick = var2.getGameTime() + 120L;
            this.phase = FriendLootRescueTask.Phase.GUARD;
            this.guardTicks = 0;
            this.returnTicks = 0;
            this.finished = true;
            return;
         }

         var1.eyes().смотреть(var4);
         if (var5 > 7.5) {
            if (this.repathCooldown <= 0) {
               var1.sendTo(var4.blockPosition());
               this.repathCooldown = 10;
            }
         } else {
            var1.stop();
            var1.swing(InteractionHand.OFF_HAND);
            var1.показывать(false);
            this.restoreOffhand(var1);

            for (ItemStack var8 : var3.rescuedItems) {
               if (!var8.isEmpty()) {
                  ItemStack var9 = var8.copy();
                  if (!var4.getInventory().add(var9) || !var9.isEmpty()) {
                     ItemEntity var10 = new ItemEntity(var2, var4.getX(), var4.getY() + 0.3, var4.getZ(), var9);
                     var10.setPickUpDelay(0);
                     var2.addFreshEntity(var10);
                  }
               }
            }

            var3.rescuedItems.clear();
            var3.rescueDeathPos = null;
            var3.rescueDeathDim = null;
            var3.rescueOwnerUuid = null;
            var2.sendParticles(ParticleTypes.HEART, var1.getX(), var1.getY() + 1.35, var1.getZ(), 10, 0.4, 0.35, 0.4, 0.05);
            var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var4.getX(), var4.getY() + 1.0, var4.getZ(), 10, 0.4, 0.4, 0.4, 0.05);
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.85F, 1.15F);
            AddonSpeech.speakExact(var1, "фух, всё уберёг! забирай своё добро, больше так не пугай!", "радость", 9, "CELEBRATE_HOP", var4.getEyePosition());
            this.finished = true;
         }
      } else {
         var1.показывать(false);
         this.restoreOffhand(var1);
         this.phase = FriendLootRescueTask.Phase.GUARD;
      }
   }

   @Override
   public boolean done(BoryaEntity var1) {
      if (!this.finished
         && var1.isAlive()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.isSleeping()
         && !var1.isPassenger()
         && !ElytraFlightHelper.isFlying(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var1.level() instanceof ServerLevel var2) {
            AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
            if (var5.rescuedItems.isEmpty() && (var5.rescueDeathPos == null || var2.getGameTime() > var5.rescueUntilTick)) {
               return true;
            }

            if ((this.phase == FriendLootRescueTask.Phase.GUARD || this.phase == FriendLootRescueTask.Phase.RETURN) && var1.meters().value("сытость") < 2.5) {
               ServerPlayer var4 = findOwner(var2, var5);
               return var4 == null || var1.distanceToSqr(var4) > 256.0;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.setSprinting(false);
      var1.показывать(false);
      this.restoreOffhand(var1);
      var1.stop();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      var2.statusText = null;
      if (!var1.isAlive() && var1.level() instanceof ServerLevel var3 && !var2.rescuedItems.isEmpty()) {
         for (ItemStack var5 : var2.rescuedItems) {
            if (!var5.isEmpty()) {
               ItemEntity var6 = new ItemEntity(var3, var1.getX(), var1.getY() + 0.3, var1.getZ(), var5.copy());
               var6.setPickUpDelay(10);
               var3.addFreshEntity(var6);
            }
         }

         var2.rescuedItems.clear();
      }
   }

   private void restoreOffhand(BoryaEntity var1) {
      if (this.heldOffhandItem != null) {
         if (var1.getOffhandItem().is(this.heldOffhandItem)) {
            var1.setItemInHand(InteractionHand.OFF_HAND, this.savedOffhand);
         }

         this.heldOffhandItem = null;
      }
   }

   private static ServerPlayer findOwner(ServerLevel var0, AddonBoryaState.Data var1) {
      if (var1.rescueOwnerUuid != null && var0.getServer() != null) {
         ServerPlayer var2 = var0.getServer().getPlayerList().getPlayer(var1.rescueOwnerUuid);
         if (var2 != null && var2.level() == var0 && var2.isAlive() && !var2.isSpectator()) {
            return var2;
         }
      }

      return null;
   }

   private enum Phase {
      COLLECT,
      GUARD,
      RETURN;
   }
}
