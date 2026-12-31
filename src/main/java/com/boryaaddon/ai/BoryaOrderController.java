package com.boryaaddon.ai;

import java.util.List;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_4836;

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

      long var1 = var0.method_37908() instanceof class_3218 var3 ? var3.method_8510() : 0L;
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
               return "Поесть".equals(var2) ? var0.method_6032() <= 8.0F : false;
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
               ? var0.method_5669() < 120
               : false;
         } else if ("Fight".equals(var2) || "Foe".equals(var2)) {
            return hasCloseRangeThreat(var0);
         } else if ("Поесть".equals(var2)) {
            return var0.method_6032() <= 10.0F;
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
      if (var0.method_37908() instanceof class_3218 var3) {
         double var8 = var1 * var1;

         for (class_3222 var7 : var3.method_18456()) {
            if (var7 != null && var7.method_5805() && !var7.method_7325() && var0.method_5858(var7) <= var8) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasCloseRangeThreat(BoryaEntity var0) {
      if (!(var0.method_37908() instanceof class_3218 var1)) {
         return false;
      } else {
         class_1309 var6 = var0.method_5968();
         if (!(var6 instanceof class_1588) && !(var6 instanceof class_1569)
            || !var6.method_5805()
            || !(var0.method_5858(var6) <= 400.0)
            || var6 instanceof class_4836 && PiglinBarterHelper.isBarteringActive(var0)) {
            if (var0.method_6065() instanceof class_1308 var4
               && var4.method_5805()
               && var0.method_5858(var4) <= 49.0
               && (!(var4 instanceof class_4836) || !PiglinBarterHelper.isBarteringActive(var0))
               && !BoryaPingHelper.isAttackingEntity(var0, var4)
               && !CoopHuntHelper.isHuntingEntity(var0, var4)) {
               return true;
            } else {
               List var7 = var1.method_8390(
                  class_1588.class,
                  var0.method_5829().method_1014(6.0),
                  var1x -> var1x.method_5805()
                     && (!(var1x instanceof class_4836) || !PiglinBarterHelper.isBarteringActive(var0))
                     && (var1x.method_5968() == var0 || var1x.method_5968() instanceof class_3222 || var0.method_5858(var1x) <= 20.0)
               );
               if (!var7.isEmpty()) {
                  return true;
               }

               List var5 = var1.method_8390(class_1548.class, var0.method_5829().method_1014(6.5), var0x -> var0x.method_5805());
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
