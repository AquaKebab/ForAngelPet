package com.boryaaddon.ai;

import java.util.List;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.piglin.Piglin;

public final class BoryaOrderController {
   private static final Set<String> CRITICAL_SURVIVAL_SIMPLE_NAMES = Set.of("Fallen", "Faint", "Тушится", "Boom", "Замурован");
   private static final Set<String> PLAYER_ORDER_TASK_SIMPLE_NAMES = Set.of(
      "Follow",
      "TargetedMineTask",
      "ChestSortTask",
      "HerdTasks$OrderTask",
      "GardenTasks$OrderTask",
      "FishTasks$OrderTask",
      "FriendCareTask",
      "FriendLootRescueTask",
      "ДомойПешком",
      "BedCarry"
   );
   private static final Set<String> UNPROMPTED_WANDER_AWAY_NAMES = Set.of(
      "Afar",
      "HomeIdle",
      "СамВШахту",
      "ЗаСаженцами",
      "КопаетКамень",
      "СажаетРощу",
      "СаженцыВСундук",
      "РудаВСундук",
      "Разгрузка",
      "Разгрузиться",
      "Разобрать",
      "Блоки",
      "Лишнее",
      "Hide",
      "Shelter",
      "BedShelter",
      "NothingToDo",
      "Survey",
      "ПроситсяВШахту",
      "ПроситсяДнём",
      "ПроситсяНочью",
      "ЗаПодарком"
   );
   private static final Set<String> DISTRACTION_SIMPLE_NAMES = Set.of(
      "Разглядывает",
      "Цветок",
      "Ягоды",
      "ИграетСКристаллами",
      "ДержитРыбу",
      "ДержитЦенное",
      "ЗаПодарком",
      "Прислушивается",
      "ПоказываетРуду",
      "ПроситКусочек",
      "ПроситсяДнём",
      "ПроситсяНочью",
      "ПроситсяВШахту",
      "ОтдаётРуду",
      "ПодбираетРуду",
      "ГрустьОКирке",
      "НоваяКирка",
      "Разгрузиться",
      "РудуТебе",
      "УчитсяКопать",
      "Hide",
      "Fear",
      "Grumble",
      "Tell",
      "Pickup",
      "Sleep",
      "BedShelter",
      "Shelter",
      "Afar",
      "HomeIdle",
      "NothingToDo",
      "TiredTalk",
      "RainTalk",
      "Gaze",
      "Watched",
      "Survey",
      "ДелаетВещи",
      "СамВШахту",
      "ЗаСаженцами",
      "КопаетКамень",
      "СажаетРощу",
      "СаженцыВСундук",
      "РудаВСундук",
      "Разгрузка",
      "Разобрать",
      "Блоки",
      "Лишнее",
      "CraftTasks$AutoTask",
      "HerdTasks$AutoTask",
      "FriendGiftTask",
      "FishTasks$CoopFishTask",
      "AddonReactTask"
   );

   private BoryaOrderController() {
   }

   public static boolean isExclusiveAddonMovementActive(BoryaEntity var0) {
      if (BoryaCombatHelper.isIncapacitated(var0)) {
         return false;
      } else {
         return CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            ? true
            : GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
               || BoryaPingHelper.hasActivePingOrder(var0)
               || BoryaSmeltHelper.isSmeltingActive(var0)
               || BoryaSmeltHelper.isDeliveringFood(var0)
               || BoryaXpShareHelper.isDeliveringXp(var0)
               || CoopHuntHelper.isCoopHunting(var0)
               || BoryaSmartBrain.hasPendingBoatBoard(var0)
               || PortalAndDimensionHelper.isGuidingToPortal(var0)
               || PortalAndDimensionHelper.isEnteringPortal(var0)
               || PiglinBarterHelper.isBarteringActive(var0)
               || DragonFightHelper.isControllingBorya(var0);
      }
   }

   public static boolean hasActivePlayerOrder(BoryaEntity var0) {
      if (BoryaCombatHelper.isIncapacitated(var0)) {
         return false;
      }

      long var1 = var0.level() instanceof ServerLevel var3 ? var3.getGameTime() : 0L;
      return var0.ordered()
         || var0.switched("ходить за мной")
         || var0.вПутиДомой()
         || isExclusiveAddonMovementActive(var0)
         || PortalAndDimensionHelper.hasActivePlayerCommand(var0, var1)
         || AddonBoryaState.hasAnyOrder(var0);
   }

   public static boolean shouldAllowTaskClaim(BoryaEntity var0, Task var1) {
      if (CoreBugFixHooks.shouldBlockTaskAtBedtime(var0, var1)) {
         return false;
      }

      if (CoreBugFixHooks.shouldForceAllowNativeMineOrWoodTask(var0, var1)) {
         return true;
      }

      if (CoreBugFixHooks.shouldAllowEatWhileFollowing(var0, var1)) {
         return true;
      }

      if (CoreBugFixHooks.shouldAllowFreeRoamNativeTask(var0, var1)) {
         return true;
      }

      if (var0 != null && var1 != null) {
         String var2 = simpleTaskName(var1);
         if (BoryaCombatHelper.isIncapacitated(var0)) {
            return CRITICAL_SURVIVAL_SIMPLE_NAMES.contains(var2);
         }

         if (CRITICAL_SURVIVAL_SIMPLE_NAMES.contains(var2)) {
            return true;
         }

         if (isExclusiveAddonMovementActive(var0)) {
            if ("Fight".equals(var2) || "Foe".equals(var2)) {
               return hasCloseRangeThreat(var0);
            } else {
               return "Поесть".equals(var2) ? var0.getHealth() <= 8.0F : false;
            }
         } else if (!var0.вПутиДомой()
            && !BoryaSmartBrain.isExplicitStayMode(var0)
            && (UNPROMPTED_WANDER_AWAY_NAMES.contains(var2) || "ДомойПешком".equals(var2))
            && hasPlayerWithin(var0, 44.0)) {
            return false;
         } else if (!hasActivePlayerOrder(var0)) {
            return true;
         } else if ("Ashore".equals(var2)) {
            return !BoryaSmartBrain.hasPendingBoatBoard(var0)
                  && !GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
                  && !RainWaterHelper.isFollowingIntoWater(var0)
               ? var0.getAirSupply() < 120
               : false;
         } else if ("Fight".equals(var2) || "Foe".equals(var2)) {
            return hasCloseRangeThreat(var0);
         } else if ("Поесть".equals(var2)) {
            return var0.getHealth() <= 10.0F;
         } else if (PLAYER_ORDER_TASK_SIMPLE_NAMES.contains(var2)) {
            return true;
         } else {
            return "Добывает".equals(var2) || "Wood".equals(var2) ? true : !DISTRACTION_SIMPLE_NAMES.contains(var2);
         }
      } else {
         return true;
      }
   }

   private static boolean hasPlayerWithin(BoryaEntity var0, double var1) {
      if (var0.level() instanceof ServerLevel var3) {
         double var8 = var1 * var1;

         for (ServerPlayer var7 : var3.players()) {
            if (var7 != null && var7.isAlive() && !var7.isSpectator() && var0.distanceToSqr(var7) <= var8) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasCloseRangeThreat(BoryaEntity var0) {
      if (!(var0.level() instanceof ServerLevel var1)) {
         return false;
      } else {
         LivingEntity var6 = var0.getTarget();
         if (!(var6 instanceof Monster) && !(var6 instanceof Enemy)
            || !var6.isAlive()
            || !(var0.distanceToSqr(var6) <= 400.0)
            || var6 instanceof Piglin && PiglinBarterHelper.isBarteringActive(var0)) {
            if (var0.getLastHurtByMob() instanceof Mob var4
               && var4.isAlive()
               && var0.distanceToSqr(var4) <= 49.0
               && (!(var4 instanceof Piglin) || !PiglinBarterHelper.isBarteringActive(var0))
               && !BoryaPingHelper.isAttackingEntity(var0, var4)
               && !CoopHuntHelper.isHuntingEntity(var0, var4)) {
               return true;
            } else {
               List var7 = var1.getEntitiesOfClass(
                  Monster.class,
                  var0.getBoundingBox().inflate(6.0),
                  var1x -> var1x.isAlive()
                     && (!(var1x instanceof Piglin) || !PiglinBarterHelper.isBarteringActive(var0))
                     && (var1x.getTarget() == var0 || var1x.getTarget() instanceof ServerPlayer || var0.distanceToSqr(var1x) <= 20.0)
               );
               if (!var7.isEmpty()) {
                  return true;
               }

               List var5 = var1.getEntitiesOfClass(Creeper.class, var0.getBoundingBox().inflate(6.5), var0x -> var0x.isAlive());
               return !var5.isEmpty();
            }
         } else {
            return true;
         }
      }
   }

   public static String simpleTaskName(Task var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.getClass().getName();
      int var2 = var1.lastIndexOf(46);
      return var2 >= 0 ? var1.substring(var2 + 1) : var1;
   }

   public static boolean isIdleOrPassiveTask(Task var0) {
      if (var0 == null) {
         return true;
      }

      String var1 = simpleTaskName(var0);
      return "Idle".equals(var1)
         || "HomeIdle".equals(var1)
         || "NothingToDo".equals(var1)
         || "Gaze".equals(var1)
         || "Watched".equals(var1)
         || "Survey".equals(var1)
         || "Sleep".equals(var1)
         || "Faint".equals(var1)
         || "Fallen".equals(var1)
         || "Follow".equals(var1);
   }
}
