package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class CombatArbiter {
   private static final Map<BoryaEntity, CombatLease> LEASES = Collections.synchronizedMap(new WeakHashMap<>());

   private CombatArbiter() {
   }

   public static void clear() {
      LEASES.clear();
   }

   private static CombatLease state(BoryaEntity who) {
      return LEASES.computeIfAbsent(who, ignored -> new CombatLease());
   }

   private static boolean present(LivingEntity mob, ServerLevel world) {
      return mob != null && mob.level() == world && !mob.isRemoved() && mob.isAlive() && mob.getHealth() > 0.0F;
   }

   private static int flags(BoryaEntity who) {
      Object task = who.tasks() == null ? null : who.tasks().current();
      int flags = task instanceof Fight ? 1 : 0;
      if (task instanceof Foe || who.fleeing() || who.нораСтоя()) {
         flags |= 2;
      }

      if (who.getHealth() <= who.getMaxHealth() * 0.25F) {
         flags |= 4;
      }

      if (who.ordered()
         || who.вПутиДомой()
         || who.isPassenger()
         || who.выбирается()
         || BoryaFollowHelper.isStayMode(who)
         || ElytraFlightHelper.isFlying(who)
         || AddonBoryaState.hasAnyOrder(who)
         || BoryaOrderController.isExclusiveAddonMovementActive(who)) {
         flags |= 8;
      }

      return flags;
   }

   public static boolean canShieldCharge(BoryaEntity who) {
      return !BoryaCombatHelper.isUnavailable(who) && CoreBugFixHooks.canBoryaFight() && CombatLease.allowGuard(flags(who)) && who.getTarget() == null;
   }

   public static void tierFour(BoryaEntity who, ServerLevel world, ServerPlayer player, AddonBoryaState.Data data, long now, double distance) {
      if (canShieldCharge(who) && world != null && present(player, world) && who.level() == world) {
         GhastAndCommandFixes.tickForFriendTier4(who, world, player, data, now, distance);
         LivingEntity accepted = who.getTarget();
         if (accepted != null && present(accepted, world)) {
            state(who).acquired(accepted.getUUID(), now);
         }
      }
   }

   public static boolean availableBackup(boolean candidate, BoryaEntity who) {
      return candidate && canShieldCharge(who);
   }

   public static void propose(BoryaEntity who, LivingEntity mob) {
      Level var3;
      if (who != null && (var3 = who.level()) instanceof ServerLevel) {
         ServerLevel world = (ServerLevel)var3;
         if (mob instanceof Mob && who != mob && present(mob, world) && (mob instanceof Monster || mob instanceof Enemy)) {
            state(who).propose(mob.getUUID(), world.getGameTime());
            return;
         }
      }
   }

   public static void playerAssist(ServerLevel world, ServerPlayer player, LivingEntity mob) {
      if (world != null && present(player, world) && present(mob, world) && !player.isSpectator() && CoreBugFixHooks.canBoryaFight()) {
         BoryaEntity best = null;
         double score = Double.POSITIVE_INFINITY;

         for (BoryaEntity who : world.getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(22.0), e -> !BoryaCombatHelper.isUnavailable(e))) {
            UUID owner = BoryaMultiplayerHelper.getOwnerUuid(who);
            boolean mine = player.getUUID().equals(owner);
            double candidate = CombatLease.ownerScore(mine, owner != null && !mine, who.distanceToSqr(player));
            if (candidate < score && (mine || CoreBugFixHooks.findOwnedNearestPlayer(world, who, 22.0) == player)) {
               best = who;
               score = candidate;
            }
         }

         if (best != null) {
            propose(best, mob);
         }
      }
   }

   public static void accept(BoryaEntity who, LivingEntity target) {
      Level var3;
      if ((var3 = who.level()) instanceof ServerLevel) {
         ServerLevel world = (ServerLevel)var3;
         if (present(target, world) && who != target) {
            if (who.getTarget() != target) {
               who.setTarget(target);
            }

            if (who.getTarget() == target) {
               state(who).acquired(target.getUUID(), world.getGameTime());
            }

            return;
         }
      }
   }

   private static boolean validAssist(BoryaEntity who, ServerLevel world, Mob mob) {
      return present(mob, world)
         && who != mob
         && who.distanceToSqr(mob) <= 484.0
         && !(mob instanceof Creeper creeper && HumanCombatAndCreeper.isCreeperSwelling(creeper))
         && !CoreBugFixHooks.isProtectedNonHostileMob(who, mob)
         && !CoreBugFixHooks.isUnsafeDimensionCombatTarget(who, mob);
   }

   public static boolean beforeGuardian(BoryaEntity who) {
      Level var2;
      if (!BoryaCombatHelper.isUnavailable(who) && (var2 = who.level()) instanceof ServerLevel) {
         ServerLevel world = (ServerLevel)var2;
         int f = flags(who);
         boolean nativeFight = (f & 1) != 0;
         boolean retreat = (f & 2) != 0;
         boolean reserved = (f & 8) != 0;
         boolean ready = CombatLease.allowGuard(f);
         CombatLease state = state(who);
         long now = world.getGameTime();
         LivingEntity old = who.getTarget();
         boolean stale = old != null && (!present(old, world) || old == who);
         boolean drop = state.release(
            old == null ? null : old.getUUID(),
            now,
            nativeFight,
            retreat,
            reserved,
            old == null || (f & 4) == 0 && CoreBugFixHooks.canBoryaFight(),
            old != null && !stale ? who.distanceToSqr(old) : 0.0
         );
         if ((stale || drop) && who.getTarget() == old) {
            who.setTarget(null);
         }

         UUID id = state.take(now, ready && who.getTarget() == null);
         Entity var16;
         if (id != null && CoreBugFixHooks.canBoryaFight() && (var16 = world.getEntity(id)) instanceof Mob) {
            Mob mob = (Mob)var16;
            if (validAssist(who, world, mob)) {
               BoryaCombatHelper.ensureMeleeWeaponEquipped(who);
               accept(who, mob);
            }
         }

         boolean explicit = BoryaFollowHelper.isExplicitFollow(who);
         if (old != null) {
            state.updateFollow(true, explicit, reserved);
         }

         if (state.updateFollow(nativeFight || retreat || who.getTarget() != null, explicit, reserved)) {
            who.getNavigation().stop();
            BoryaFollowHelper.onFollowStarted(who);
         }

         return !ready;
      } else {
         if (who != null) {
            LEASES.remove(who);
         }

         return true;
      }
   }

   public static boolean chase(BoryaEntity who, BlockPos pos) {
      BlockPos previous = who.цельХода();
      return previous != null && CombatLease.reusePath(who.ищетДорогу(), who.getRoute() != null && !who.getRoute().isEmpty(), previous.distSqr(pos))
         ? true
         : who.sendTo(pos);
   }

   public static boolean validStrike(LivingEntity target, BoryaEntity who, ServerLevel world) {
      return who != target && who.level() == world && present(target, world);
   }
}
