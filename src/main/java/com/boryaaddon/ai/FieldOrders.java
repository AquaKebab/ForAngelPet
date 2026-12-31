package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.ДелаетВещи;
import net.donila.friend.wood.Chops;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class FieldOrders {
   private static final Pattern DRAGON = Pattern.compile(
      "(?:бей|атакуй|убей|ломай|сломай|сбей|разбей|уничтожь) (?:все |всех |эндер |энд )?(?:кристалл(?:ы|а|ов)?|дракон(?:а)?)(?:(?: и |/)(?:кристаллы|дракона))?(?: края| энда)?"
   );
   public static boolean inChatBubbleRender;

   private FieldOrders() {
   }

   public static String directAction(String var0) {
      if (var0 != null && var0.length() <= 160 && !var0.contains("?")) {
         String var1 = var0.toLowerCase(Locale.ROOT)
            .replace('ё', 'е')
            .trim()
            .replaceFirst("^(?:эй[, ]+)?(?:боря|борька|борис)[,!: ]+", "")
            .replaceFirst("^пожалуйста[, ]+", "")
            .replaceFirst("[.! ]+$", "")
            .replaceFirst("[, ]+пожалуйста$", "")
            .replaceAll("\\s+", " ")
            .trim();
         if (DRAGON.matcher(var1).matches()) {
            return "dragon";
         }

         return switch (var1) {
            case "за мной", "следуй за мной", "иди за мной", "ходи за мной" -> "follow";
            case "ко мне", "подойди", "подойди ко мне", "иди сюда" -> "come";
            case "стой", "останься здесь", "стой здесь" -> "stay";
            case "стоп", "остановись" -> "stop";
            case "займись огородом", "собери урожай", "поработай на грядках" -> "garden";
            case "покорми животных", "покорми скот", "займись животными" -> "herd";
            case "порыбачь", "рыбачь", "иди порыбачь", "сходи порыбачь", "порыбачим", "на рыбалку", "полови рыбу", "ловить рыбу", "лови рыбу", "иди на рыбалку", "сходи на рыбалку" -> "fish";
            case "сходи в шахту", "иди в шахту", "пойди в шахту", "сбегай в шахту", "сгоняй в шахту", "покопай в шахте", "сходи за рудой", "иди за рудой" -> "mine";
            default -> "";
         };
      } else {
         return "";
      }
   }

   public static boolean canPlaceFurnace(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         return BoryaCookingHelper.isCookingActive(var0) ? true : var0.tasks() != null && var0.tasks().current() instanceof ДелаетВещи;
      }
   }

   public static boolean keepBowEquipped(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (CrystalRoute.isBowActive(var0)) {
         return true;
      }

      if (var0.isUsingItem() && var0.getUseItem().is(Items.BOW)) {
         return true;
      }

      if (!var0.getMainHandItem().is(Items.BOW)) {
         return false;
      }

      if (!OpenSkills.открыт("fight", "лук")) {
         return false;
      }

      Object var1 = var0.getTarget();
      if (var1 == null && var0.враги() != null) {
         var1 = var0.враги().стрелок(var0);
      }

      if (var1 == null) {
         return true;
      } else {
         return var1 instanceof Ghast ? true : var0.distanceToSqr((Entity)var1) >= 20.25;
      }
   }

   public static boolean dragon(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      } else if (!CoreBugFixHooks.canBoryaFight()) {
         var2.sendSystemMessage(Component.literal("Боря пока не умеет драться. Сначала открой навык боя."));
         return true;
      } else {
         return DragonFightHelper.requestDragonHelp(var0, var1, var2);
      }
   }

   public static boolean toggleFarm(AddonSkillsData var0, BoryaEntity var1) {
      boolean var2 = var0.toggleAutoHerd();
      if (var2 && var1 != null) {
         AddonBoryaState.Data var3 = AddonBoryaState.of(var1);
         var3.nextAutoHerdMs = 0L;
         var3.nextAutoHerdScanTick = 0L;
         if (var1.switched("ходить за мной") || BoryaFollowHelper.isStayMode(var1)) {
            var1.flip("ходить за мной", false);
            GhastAndCommandFixes.clearPausedFollow(var1);
            GhastAndCommandFixes.clearComeHereSpot(var1);
            BoryaFollowHelper.onSentHome(var1);
         }
      }

      return var2;
   }

   public static long herdDelay(int var0) {
      return var0 == 0 ? 10000L : 60000L;
   }

   public static void replaceOldOrder(BoryaEntity var0, AddonBoryaState.Order var1) {
      if (var1 == AddonBoryaState.Order.GARDEN || var1 == AddonBoryaState.Order.HERD || var1 == AddonBoryaState.Order.FISH) {
         if (DragonFightHelper.isManualFocusActive(var0)) {
            DragonFightHelper.stopManualFocus(var0);
         }

         if (PortalAndDimensionHelper.hasActivePlayerCommand(var0)) {
            PortalAndDimensionHelper.cancelActiveOrders(var0);
         }
      }
   }

   public static boolean availableCrystal(EndCrystal var0, long var1) {
      return var0.isAlive() && !DragonCrystalChainHelper.isCrystalTemporarilySkipped(var0.getUUID(), var1);
   }

   public static List<EndCrystal> candidates(List<EndCrystal> var0, long var1) {
      for (EndCrystal var4 : var0) {
         if (!availableCrystal(var4, var1)) {
            return var0.stream().filter(var2 -> availableCrystal(var2, var1)).toList();
         }
      }

      return var0;
   }

   public static boolean canCookFood() {
      return BoryaSmeltHelper.hasFurnaceSkill();
   }

   public static boolean blockCookOrder(BoryaEntity var0, ServerPlayer var1) {
      if (BoryaSmeltHelper.hasFurnaceSkill()) {
         return false;
      }

      if (var1 != null) {
         var1.sendSystemMessage(Component.literal("Боря » Я ещё не умею пользоваться печкой — сначала открой навык «Печка»."));
      }

      return true;
   }

   public static void clearStaleCoreOrders(BoryaEntity var0) {
      if (var0 != null) {
         var0.дрова(null);
         var0.найдиЕды(null, 0L, false);
      }
   }

   public static boolean handleWheelStop(BoryaEntity var0, ServerPlayer var1, String var2) {
      if (var0 != null && ("дрова_хватит".equals(var2) || "дрова_не_надо".equals(var2))) {
         if ("дрова_не_надо".equals(var2) && var1 != null) {
            var0.помощьНеНадо(Chops.серия(var1.getUUID()));
         }

         AddonBoryaState.stopOrder(var0);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         CoreBugFixHooks.stopActiveTasksSafely(var0);
         clearStaleCoreOrders(var0);
         var0.getNavigation().stop();
         AddonSpeech.speakExact(var0, "хорошо, хватит", "спокойно", 9, null, var1 != null ? var1.getEyePosition() : null);
         return true;
      } else {
         return false;
      }
   }

   public static void onMobVictoryChecked(ServerLevel var0, ServerPlayer var1, LivingEntity var2) {
      if (var0 != null && var1 != null && var2 != null) {
         if (!(Math.abs(var2.getY() - var1.getY()) > 6.0)) {
            BoryaDiaryData.onMobVictory(var0, var1);
         }
      }
   }

   public static void tickOffhandTotem(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
         ItemStack var2 = var0.getOffhandItem();
         if (var2 == null || var2.isEmpty() || !var2.is(Items.TOTEM_OF_UNDYING)) {
            boolean var3 = var0.getHealth() <= 6.0F;
            if (var2 == null || var2.isEmpty() || var3) {
               Container var4 = var0.bag();
               if (var4 != null) {
                  int var5 = -1;

                  for (int var6 = 0; var6 < var4.getContainerSize(); var6++) {
                     ItemStack var7 = var4.getItem(var6);
                     if (!var7.isEmpty() && var7.is(Items.TOTEM_OF_UNDYING)) {
                        var5 = var6;
                        break;
                     }
                  }

                  if (var5 >= 0) {
                     ItemStack var9 = var4.getItem(var5);
                     if (var2 != null && !var2.isEmpty()) {
                        if (var9.getCount() == 1) {
                           var4.setItem(var5, var2.copy());
                           var0.setItemInHand(InteractionHand.OFF_HAND, var9);
                        } else {
                           int var11 = -1;

                           for (int var8 = 0; var8 < var4.getContainerSize(); var8++) {
                              if (var4.getItem(var8).isEmpty()) {
                                 var11 = var8;
                                 break;
                              }
                           }

                           if (var11 < 0) {
                              return;
                           }

                           var4.setItem(var11, var2.copy());
                           ItemStack var12 = var9.split(1);
                           if (var9.isEmpty()) {
                              var4.setItem(var5, ItemStack.EMPTY);
                           }

                           var0.setItemInHand(InteractionHand.OFF_HAND, var12);
                        }
                     } else {
                        ItemStack var10 = var9.split(1);
                        if (var9.isEmpty()) {
                           var4.setItem(var5, ItemStack.EMPTY);
                        }

                        var0.setItemInHand(InteractionHand.OFF_HAND, var10);
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean alreadyHasAmulet(Map<String, ?> var0, ServerPlayer var1) {
      if (var0 != null && var0.containsKey("amulet_gift")) {
         return true;
      }

      if (var1 == null) {
         return false;
      }

      Inventory var2 = var1.getInventory();

      for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty() && var4.is(Items.AMETHYST_SHARD) && var4.getHoverName().getString().contains("Талисман дружбы Бори")) {
            return true;
         }
      }

      return false;
   }
}
