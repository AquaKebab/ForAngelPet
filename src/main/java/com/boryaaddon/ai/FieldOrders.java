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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1571;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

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

      if (var0.method_6115() && var0.method_6030().method_31574(class_1802.field_8102)) {
         return true;
      }

      if (!var0.method_6047().method_31574(class_1802.field_8102)) {
         return false;
      }

      if (!OpenSkills.открыт("fight", "лук")) {
         return false;
      }

      Object var1 = var0.method_5968();
      if (var1 == null && var0.враги() != null) {
         var1 = var0.враги().стрелок(var0);
      }

      if (var1 == null) {
         return true;
      } else {
         return var1 instanceof class_1571 ? true : var0.method_5858((class_1297)var1) >= 20.25;
      }
   }

   public static boolean dragon(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      } else if (!CoreBugFixHooks.canBoryaFight()) {
         var2.method_43496(class_2561.method_43470("Боря пока не умеет драться. Сначала открой навык боя."));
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

   public static boolean availableCrystal(class_1511 var0, long var1) {
      return var0.method_5805() && !DragonCrystalChainHelper.isCrystalTemporarilySkipped(var0.method_5667(), var1);
   }

   public static List<class_1511> candidates(List<class_1511> var0, long var1) {
      for (class_1511 var4 : var0) {
         if (!availableCrystal(var4, var1)) {
            return var0.stream().filter(var2 -> availableCrystal(var2, var1)).toList();
         }
      }

      return var0;
   }

   public static boolean canCookFood() {
      return BoryaSmeltHelper.hasFurnaceSkill();
   }

   public static boolean blockCookOrder(BoryaEntity var0, class_3222 var1) {
      if (BoryaSmeltHelper.hasFurnaceSkill()) {
         return false;
      }

      if (var1 != null) {
         var1.method_43496(class_2561.method_43470("Боря » Я ещё не умею пользоваться печкой — сначала открой навык «Печка»."));
      }

      return true;
   }

   public static void clearStaleCoreOrders(BoryaEntity var0) {
      if (var0 != null) {
         var0.дрова(null);
         var0.найдиЕды(null, 0L, false);
      }
   }

   public static boolean handleWheelStop(BoryaEntity var0, class_3222 var1, String var2) {
      if (var0 != null && ("дрова_хватит".equals(var2) || "дрова_не_надо".equals(var2))) {
         if ("дрова_не_надо".equals(var2) && var1 != null) {
            var0.помощьНеНадо(Chops.серия(var1.method_5667()));
         }

         AddonBoryaState.stopOrder(var0);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         CoreBugFixHooks.stopActiveTasksSafely(var0);
         clearStaleCoreOrders(var0);
         var0.method_5942().method_6340();
         AddonSpeech.speakExact(var0, "хорошо, хватит", "спокойно", 9, null, var1 != null ? var1.method_33571() : null);
         return true;
      } else {
         return false;
      }
   }

   public static void onMobVictoryChecked(class_3218 var0, class_3222 var1, class_1309 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         if (!(Math.abs(var2.method_23318() - var1.method_23318()) > 6.0)) {
            BoryaDiaryData.onMobVictory(var0, var1);
         }
      }
   }

   public static void tickOffhandTotem(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
         class_1799 var2 = var0.method_6079();
         if (var2 == null || var2.method_7960() || !var2.method_31574(class_1802.field_8288)) {
            boolean var3 = var0.method_6032() <= 6.0F;
            if (var2 == null || var2.method_7960() || var3) {
               class_1263 var4 = var0.bag();
               if (var4 != null) {
                  int var5 = -1;

                  for (int var6 = 0; var6 < var4.method_5439(); var6++) {
                     class_1799 var7 = var4.method_5438(var6);
                     if (!var7.method_7960() && var7.method_31574(class_1802.field_8288)) {
                        var5 = var6;
                        break;
                     }
                  }

                  if (var5 >= 0) {
                     class_1799 var9 = var4.method_5438(var5);
                     if (var2 != null && !var2.method_7960()) {
                        if (var9.method_7947() == 1) {
                           var4.method_5447(var5, var2.method_7972());
                           var0.method_6122(class_1268.field_5810, var9);
                        } else {
                           int var11 = -1;

                           for (int var8 = 0; var8 < var4.method_5439(); var8++) {
                              if (var4.method_5438(var8).method_7960()) {
                                 var11 = var8;
                                 break;
                              }
                           }

                           if (var11 < 0) {
                              return;
                           }

                           var4.method_5447(var11, var2.method_7972());
                           class_1799 var12 = var9.method_7971(1);
                           if (var9.method_7960()) {
                              var4.method_5447(var5, class_1799.field_8037);
                           }

                           var0.method_6122(class_1268.field_5810, var12);
                        }
                     } else {
                        class_1799 var10 = var9.method_7971(1);
                        if (var9.method_7960()) {
                           var4.method_5447(var5, class_1799.field_8037);
                        }

                        var0.method_6122(class_1268.field_5810, var10);
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean alreadyHasAmulet(Map<String, ?> var0, class_3222 var1) {
      if (var0 != null && var0.containsKey("amulet_gift")) {
         return true;
      }

      if (var1 == null) {
         return false;
      }

      class_1661 var2 = var1.method_31548();

      for (int var3 = 0; var3 < var2.method_5439(); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (!var4.method_7960() && var4.method_31574(class_1802.field_27063) && var4.method_7964().getString().contains("Талисман дружбы Бори")) {
            return true;
         }
      }

      return false;
   }
}
