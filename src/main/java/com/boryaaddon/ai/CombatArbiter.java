package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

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

   private static boolean present(class_1309 mob, class_3218 world) {
      return mob != null && mob.method_37908() == world && !mob.method_31481() && mob.method_5805() && mob.method_6032() > 0.0F;
   }

   private static int flags(BoryaEntity who) {
      Object task = who.tasks() == null ? null : who.tasks().current();
      int flags = task instanceof Fight ? 1 : 0;
      if (task instanceof Foe || who.fleeing() || who.нораСтоя()) {
         flags |= 2;
      }

      if (who.method_6032() <= who.method_6063() * 0.25F) {
         flags |= 4;
      }

      if (who.ordered()
         || who.вПутиДомой()
         || who.method_5765()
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
      return !BoryaCombatHelper.isUnavailable(who) && CoreBugFixHooks.canBoryaFight() && CombatLease.allowGuard(flags(who)) && who.method_5968() == null;
   }

   public static void tierFour(BoryaEntity who, class_3218 world, class_3222 player, AddonBoryaState.Data data, long now, double distance) {
      if (canShieldCharge(who) && world != null && present(player, world) && who.method_37908() == world) {
         GhastAndCommandFixes.tickForFriendTier4(who, world, player, data, now, distance);
         class_1309 accepted = who.method_5968();
         if (accepted != null && present(accepted, world)) {
            state(who).acquired(accepted.method_5667(), now);
         }
      }
   }

   public static boolean availableBackup(boolean candidate, BoryaEntity who) {
      return candidate && canShieldCharge(who);
   }

   public static void propose(BoryaEntity who, class_1309 mob) {
      class_1937 var3;
      if (who != null && (var3 = who.method_37908()) instanceof class_3218) {
         class_3218 world = (class_3218)var3;
         if (mob instanceof class_1308 && who != mob && present(mob, world) && (mob instanceof class_1588 || mob instanceof class_1569)) {
            state(who).propose(mob.method_5667(), world.method_8510());
            return;
         }
      }
   }

   public static void playerAssist(class_3218 world, class_3222 player, class_1309 mob) {
      if (world != null && present(player, world) && present(mob, world) && !player.method_7325() && CoreBugFixHooks.canBoryaFight()) {
         BoryaEntity best = null;
         double score = Double.POSITIVE_INFINITY;

         for (BoryaEntity who : world.method_8390(BoryaEntity.class, player.method_5829().method_1014(22.0), e -> !BoryaCombatHelper.isUnavailable(e))) {
            UUID owner = BoryaMultiplayerHelper.getOwnerUuid(who);
            boolean mine = player.method_5667().equals(owner);
            double candidate = CombatLease.ownerScore(mine, owner != null && !mine, who.method_5858(player));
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

   public static void accept(BoryaEntity who, class_1309 target) {
      class_1937 var3;
      if ((var3 = who.method_37908()) instanceof class_3218) {
         class_3218 world = (class_3218)var3;
         if (present(target, world) && who != target) {
            if (who.method_5968() != target) {
               who.method_5980(target);
            }

            if (who.method_5968() == target) {
               state(who).acquired(target.method_5667(), world.method_8510());
            }

            return;
         }
      }
   }

   private static boolean validAssist(BoryaEntity who, class_3218 world, class_1308 mob) {
      return present(mob, world)
         && who != mob
         && who.method_5858(mob) <= 484.0
         && !(mob instanceof class_1548 creeper && HumanCombatAndCreeper.isCreeperSwelling(creeper))
         && !CoreBugFixHooks.isProtectedNonHostileMob(who, mob)
         && !CoreBugFixHooks.isUnsafeDimensionCombatTarget(who, mob);
   }

   public static boolean beforeGuardian(BoryaEntity who) {
      class_1937 var2;
      if (!BoryaCombatHelper.isUnavailable(who) && (var2 = who.method_37908()) instanceof class_3218) {
         class_3218 world = (class_3218)var2;
         int f = flags(who);
         boolean nativeFight = (f & 1) != 0;
         boolean retreat = (f & 2) != 0;
         boolean reserved = (f & 8) != 0;
         boolean ready = CombatLease.allowGuard(f);
         CombatLease state = state(who);
         long now = world.method_8510();
         class_1309 old = who.method_5968();
         boolean stale = old != null && (!present(old, world) || old == who);
         boolean drop = state.release(
            old == null ? null : old.method_5667(),
            now,
            nativeFight,
            retreat,
            reserved,
            old == null || (f & 4) == 0 && CoreBugFixHooks.canBoryaFight(),
            old != null && !stale ? who.method_5858(old) : 0.0
         );
         if ((stale || drop) && who.method_5968() == old) {
            who.method_5980(null);
         }

         UUID id = state.take(now, ready && who.method_5968() == null);
         class_1297 var16;
         if (id != null && CoreBugFixHooks.canBoryaFight() && (var16 = world.method_14190(id)) instanceof class_1308) {
            class_1308 mob = (class_1308)var16;
            if (validAssist(who, world, mob)) {
               BoryaCombatHelper.ensureMeleeWeaponEquipped(who);
               accept(who, mob);
            }
         }

         boolean explicit = BoryaFollowHelper.isExplicitFollow(who);
         if (old != null) {
            state.updateFollow(true, explicit, reserved);
         }

         if (state.updateFollow(nativeFight || retreat || who.method_5968() != null, explicit, reserved)) {
            who.method_5942().method_6340();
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

   public static boolean chase(BoryaEntity who, class_2338 pos) {
      class_2338 previous = who.цельХода();
      return previous != null && CombatLease.reusePath(who.ищетДорогу(), who.getRoute() != null && !who.getRoute().isEmpty(), previous.method_10262(pos))
         ? true
         : who.sendTo(pos);
   }

   public static boolean validStrike(class_1309 target, BoryaEntity who, class_3218 world) {
      return who != target && who.method_37908() == world && present(target, world);
   }
}
