package com.boryaaichat;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaAfkAnimHelper;
import com.boryaaddon.ai.BoryaCampHelper;
import com.boryaaddon.ai.BoryaChatCommands;
import com.boryaaddon.ai.BoryaChatTriggers;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaFriendAnimHelper;
import com.boryaaddon.ai.BoryaHuntConfirmHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaPetHelper;
import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import com.boryaaddon.ai.BoryaReactionAnimHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.BoryaSocialChatHelper;
import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.BoryaVehicleHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.ai.GhastAndCommandFixes;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.ai.TargetedMineLogic;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1569;
import net.minecraft.class_1690;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;

public final class BoryaAddonBridge {
   private static volatile Field cachedLastChatCmdField;
   private static volatile boolean lastChatCmdChecked;
   private static final Map<UUID, class_2350> LAST_DIG_DIR = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_DIG_MODE = new ConcurrentHashMap<>();

   private BoryaAddonBridge() {
   }

   private static Map<UUID, Long> getGhastChatCmdMap() {
      try {
         if (!lastChatCmdChecked) {
            lastChatCmdChecked = true;
            Field var0 = GhastAndCommandFixes.class.getDeclaredField("LAST_CHAT_CMD_TICK");
            var0.setAccessible(true);
            cachedLastChatCmdField = var0;
         }

         Field var4 = cachedLastChatCmdField;
         if (var4 != null && var4.get(null) instanceof Map var1) {
            return var1;
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   public static BoryaEntity findOwnedBorya(class_3218 var0, class_3222 var1, double var2) {
      return BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
   }

   public static boolean isPendingHuntConfirm(class_3218 var0, class_3222 var1, String var2) {
      return BoryaHuntConfirmHelper.isPendingChatReply(var0, var1, var2);
   }

   public static boolean isSuppressed(BoryaEntity var0, long var1) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
      return var3 != null && var1 < var3.nextChatTriggerTick;
   }

   public static void suppressTriggers(BoryaEntity var0, long var1, long var3) {
      AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
      if (var5 != null) {
         var5.nextChatTriggerTick = Math.max(var5.nextChatTriggerTick, var1 + var3);
      }

      Map var6 = getGhastChatCmdMap();
      if (var6 != null) {
         var6.put(var0.method_5667(), var1);
      }
   }

   public static void setSuppression(BoryaEntity var0, long var1, long var3) {
      AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
      if (var5 != null) {
         var5.nextChatTriggerTick = var1 + var3;
      }
   }

   public static void clearSuppression(BoryaEntity var0) {
      AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
      if (var1 != null) {
         var1.nextChatTriggerTick = 0L;
      }

      Map var2 = getGhastChatCmdMap();
      if (var2 != null) {
         var2.remove(var0.method_5667());
      }
   }

   public static void fallbackToAddonChat(class_3222 var0, String var1) {
      BoryaChatTriggers.onPlayerChat(var0, var1);
   }

   public static void setAiMuteScriptedSpeech(boolean var0) {
      CoreBugFixHooks.setAiChatMuteScriptedSpeech(var0);
   }

   public static void speak(BoryaEntity var0, String var1, String var2, int var3, class_243 var4) {
      CoreBugFixHooks.runWithAiSpeechAllowed(() -> AddonSpeech.speakExact(var0, var1, var2, var3, null, var4));
   }

   public static void playThinkingCue(BoryaEntity var0) {
      try {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 8, 1.4F);
      } catch (Throwable var2) {
      }
   }

   public static void playMoodEmote(BoryaEntity var0, class_3218 var1, String var2, String var3, String var4) {
      if (var0 != null && var1 != null && !var0.method_6113() && !var0.method_5765() && var0.method_5968() == null) {
         if (!BoryaFriendAnimHelper.isActive(var0) && !BoryaPetHelper.isAnyPetSessionActive(var0)) {
            if (!"dance".equals(var3) && !"emote".equals(var3) && !"hug".equals(var3) && !"highfive".equals(var3) && !"pet".equals(var3)) {
               try {
                  if (var3 != null && !var3.isBlank() && !"none".equals(var3) && !"stay".equals(var3) && !"stop".equals(var3)) {
                     var0.method_6104(class_1268.field_5808);
                     if (("follow".equals(var3) || "come".equals(var3) || "wood".equals(var3) || "mine".equals(var3))
                        && var0.method_24828()
                        && var1.method_8409().method_43048(3) == 0) {
                        var0.method_5993().method_6233();
                     }
                  }

                  if (var4 != null) {
                     String var5 = var4.toLowerCase(Locale.ROOT);
                     if (var5.startsWith("привет")
                        || var5.startsWith("здаров")
                        || var5.startsWith("хай")
                        || var5.startsWith("ку ")
                        || var5.equals("ку")
                        || var5.contains("доброе утро")) {
                        var0.method_6104(class_1268.field_5808);
                        if (var0.method_24828()) {
                           var0.method_5993().method_6233();
                        }

                        BoryaReactionAnimHelper.playEmote(var0, var1, 6, 38);
                        return;
                     }
                  }

                  if (var2 == null) {
                     return;
                  }

                  switch (var2) {
                     case "радость":
                        if (var0.method_24828() && var1.method_8409().method_43048(3) == 0) {
                           var0.method_5993().method_6233();
                        }

                        BoryaReactionAnimHelper.playEmote(var0, var1, 15, 32);
                        break;
                     case "вопрос":
                        BoryaReactionAnimHelper.playEmote(var0, var1, 7, 36);
                        break;
                     case "испуг":
                        BoryaReactionAnimHelper.playEmote(var0, var1, 5, 36);
                        break;
                     case "злой":
                        BoryaReactionAnimHelper.playEmote(var0, var1, 25, 36);
                  }
               } catch (Throwable var7) {
               }
            }
         }
      }
   }

   public static boolean isBusyWithSceneOrExclusive(BoryaEntity var0) {
      return var0 == null
         ? true
         : BoryaFriendAnimHelper.isActive(var0) || BoryaPetHelper.isAnyPetSessionActive(var0) || CoreBugFixHooks.isPhase8ExclusiveActive(var0);
   }

   public static String describeUnlockedSkills() {
      ArrayList var0 = new ArrayList();
      ArrayList var1 = new ArrayList();

      try {
         if (OpenSkills.шахта()) {
            var0.add("шахта");
         } else {
            var1.add("шахта");
         }
      } catch (Throwable var4) {
      }

      try {
         if (AddonSkillsData.has(AddonSkill.FISH_CAST)) {
            var0.add("рыбалка");
         } else {
            var1.add("рыбалка");
         }

         if (AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) {
            var0.add("огород");
         } else {
            var1.add("огород");
         }

         if (AddonSkillsData.has(AddonSkill.HERD_FEED)) {
            var0.add("животноводство");
         } else {
            var1.add("животноводство");
         }

         if (BoryaFriendAnimHelper.hasHugHighFiveUnlocked()) {
            var0.add("объятия/дай пять");
         }

         if (BoryaPetHelper.hasSkillUnlocked()) {
            var0.add("поглаживание");
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE)) {
            var0.add("чутьё на руду");
         }
      } catch (Throwable var3) {
      }

      StringBuilder var2 = new StringBuilder();
      if (!var0.isEmpty()) {
         var2.append("Открыты навыки: ").append(String.join(", ", var0)).append(". ");
      }

      if (!var1.isEmpty()) {
         var2.append("Ещё закрыты (открываются на K): ").append(String.join(", ", var1)).append(". ");
      }

      return var2.toString();
   }

   public static String describeHomeInfo(BoryaEntity var0) {
      try {
         HomeMemory.Дом var1 = var0.дом() != null ? var0.дом().дом() : null;
         if (var1 == null) {
            return "Дом ещё не задан. ";
         }

         double var2 = var0.method_23317() - var1.x();
         double var4 = var0.method_23321() - var1.z();
         int var6 = (int)Math.round(Math.hypot(var2, var4));
         return var6 <= 18 ? "Боря сейчас дома. " : "До дома " + var6 + " блоков. ";
      } catch (Throwable var7) {
         return "";
      }
   }

   public static String ruDirName(class_2350 var0) {
      if (var0 == null) {
         return "неизвестно";
      }

      return switch (var0) {
         case field_11043 -> "север (-Z)";
         case field_11035 -> "юг (+Z)";
         case field_11039 -> "запад (-X)";
         case field_11034 -> "восток (+X)";
         case field_11036 -> "вверх";
         case field_11033 -> "вниз";
         default -> throw new MatchException(null, null);
      };
   }

   public static String describeDigDirection(BoryaEntity var0) {
      if (var0 == null) {
         return "";
      }

      class_2350 var1 = LAST_DIG_DIR.get(var0.method_5667());
      if (var1 == null) {
         return "";
      }

      String var2 = LAST_DIG_MODE.get(var0.method_5667());
      boolean var3 = AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET);
      String var4 = var3 ? "Сейчас копает в сторону: " : "Прошлое направление копки: ";
      return var4 + ruDirName(var1) + (var2 != null && !var2.isBlank() ? " (" + var2 + ")" : "") + ". ";
   }

   public static String describeNearbyHazardsAndStations(class_3218 var0, BoryaEntity var1) {
      if (var0 != null && var1 != null) {
         class_2338 var2 = var1.method_24515();
         boolean var3 = false;
         boolean var4 = false;
         boolean var5 = false;
         boolean var6 = false;
         boolean var7 = false;
         boolean var8 = false;
         class_2339 var9 = new class_2339();

         for (int var10 = -6; var10 <= 6; var10++) {
            for (int var11 = -3; var11 <= 3; var11++) {
               for (int var12 = -6; var12 <= 6; var12++) {
                  var9.method_10103(var2.method_10263() + var10, var2.method_10264() + var11, var2.method_10260() + var12);
                  if (var0.method_8477(var9)) {
                     class_2680 var13 = var0.method_8320(var9);
                     if (!var13.method_26215()) {
                        class_2248 var14 = var13.method_26204();
                        if (var14 == class_2246.field_10164) {
                           var3 = true;
                        } else if (var14 == class_2246.field_10382) {
                           var4 = true;
                        } else if (var14 == class_2246.field_9980) {
                           var7 = true;
                        } else {
                           String var15 = class_7923.field_41175.method_10221(var14).method_12832();
                           if (var15.contains("chest") || var15.contains("barrel") || var15.contains("shulker")) {
                              var5 = true;
                           } else if (var15.contains("furnace") || var14 == class_2246.field_16334) {
                              var6 = true;
                           } else if (var15.endsWith("_bed")) {
                              var8 = true;
                           }
                        }
                     }
                  }
               }
            }
         }

         ArrayList var16 = new ArrayList(6);
         if (var3) {
            var16.add("ЛАВА рядом");
         }

         if (var4) {
            var16.add("вода");
         }

         if (var7) {
            var16.add("верстак");
         }

         if (var6) {
            var16.add("печка");
         }

         if (var5) {
            var16.add("сундук");
         }

         if (var8) {
            var16.add("кровать");
         }

         return var16.isEmpty() ? "" : "Рядом (6м): " + String.join(", ", var16) + ". ";
      } else {
         return "";
      }
   }

   public static String describeAddonOrder(BoryaEntity var0) {
      if (BoryaCookingHelper.isCookingActive(var0)) {
         return "готовит еду";
      }

      if (BoryaSmartChestHelper.isActive(var0)) {
         return "сортирует сундуки";
      }

      if (BoryaCampHelper.isActive(var0)) {
         return BoryaCampHelper.isResting(var0) ? "отдыхает у походного костра" : "ставит лагерь";
      }

      AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
      if (var1 != null && var1.activeOrder != null && var1.activeOrder != AddonBoryaState.Order.NONE) {
         return switch (var1.activeOrder) {
            case FISH -> "рыбалка";
            case GARDEN -> "огород";
            case HERD -> "уход за животными";
            case MINE_TARGET -> "ломает/добывает " + (var1.targetedMineLabel != null ? var1.targetedMineLabel : "блоки");
            default -> var1.activeOrder.name().toLowerCase(Locale.ROOT);
         };
      } else if (BoryaFollowHelper.isStayMode(var0)) {
         return "ждёт на месте";
      } else {
         return BoryaFollowHelper.isFollowingPlayer(var0) ? "идёт за игроком" : "";
      }
   }

   private static void stopCurrentTasks(BoryaEntity var0) {
      BoryaPetHelper.cancelForBorya(var0);
      BoryaFriendAnimHelper.cancel(var0);
      PortalAndDimensionHelper.cancelActiveOrders(var0);
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      CoreBugFixHooks.stopActiveTasksSafely(var0);
      AddonBoryaState.stopOrder(var0);
   }

   private static void queueBlocksToBreak(BoryaEntity var0, class_3222 var1, List<class_2338> var2, String var3) {
      stopCurrentTasks(var0);
      var0.flip("ходить за мной", false);
      BoryaFollowHelper.onSentHome(var0);
      BoryaFollowHelper.onClearedStayMode(var0);
      AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
      if (!var4.targetedMineCollected.isEmpty()) {
         for (class_1799 var6 : var4.targetedMineCollected) {
            if (var6 != null && !var6.method_7960()) {
               AddonBoryaState.stowOrDrop(var0, var6.method_7972());
            }
         }

         var4.targetedMineCollected.clear();
      }

      var4.targetedMineQueue.clear();
      var4.targetedMineQueue.addAll(var2);
      var4.targetedMineLabel = var3;
      var4.targetedMineDeliverTo = var1.method_5667();
      AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, 3600L);
   }

   private static boolean isSafelyBreakable(class_3218 var0, class_2338 var1) {
      if (var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         if (!var2.method_26215() && !var2.method_51176()) {
            return var2.method_26214(var0, var1) < 0.0F ? false : !BoryaSmartChestHelper.isChestProtected(var0, var1);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean executeBreakAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      String var5 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      if (var5.equals("under") || var5.equals("down") || var5.contains("вниз") || var5.contains("под соб")) {
         String var13 = "копай под собой";
         return BoryaChatCommands.tryExecute(var0, var1, var2, var13, var13.split("\\s+"));
      }

      if (!var5.equals("above") && !var5.equals("up") && !var5.contains("над соб") && !var5.contains("потолок") && !var5.contains("сверх")) {
         boolean var12 = var5.contains("пес")
            || var5.contains("sand")
            || var5.contains("грави")
            || var5.contains("gravel")
            || var5.contains("глин")
            || var5.contains("clay")
            || var5.contains("земл")
            || var5.contains("dirt")
            || var5.contains("снег")
            || var5.contains("snow")
            || var5.contains("камен")
            || var5.contains("булыж")
            || var5.contains("stone");
         boolean var7 = !var12
            && var4 != null
            && var4.hitPos() != null
            && isSafelyBreakable(var1, var4.hitPos())
            && var4.hitPos().method_10262(var0.method_24515()) <= 576.0
            && (
               var5.isEmpty()
                  || var5.equals("aim")
                  || var5.equals("this")
                  || var5.equals("это")
                  || var5.equals("блок")
                  || var5.equals("перед")
                  || var5.equals("штук")
                  || matchesBlockQuery(var1.method_8320(var4.hitPos()), var5)
            );
         if (var7) {
            class_2680 var15 = var1.method_8320(var4.hitPos());
            String var16 = var15.method_26204().method_9518().getString();
            queueBlocksToBreak(var0, var2, List.of(var4.hitPos().method_10062()), var16);
            return true;
         }

         if (!var5.isEmpty() && !var5.equals("aim") && !var5.equals("this") && !var5.equals("это") && !var5.equals("блок") && !var5.equals("перед")) {
            String var14 = "добудь " + var5;
            if (BoryaChatCommands.tryExecute(var0, var1, var2, var14, var14.split("\\s+"))) {
               return true;
            }

            int var9 = var12 ? 36 : 12;
            int var10 = var12 ? 12 : 3;
            List var11 = TargetedMineLogic.findSafeResourceBlocks(var1, var0, var2.method_24515(), var9, var1x -> matchesBlockQuery(var1x, var5), var10, false);
            if (!var11.isEmpty()) {
               queueBlocksToBreak(var0, var2, var11, var5);
               return true;
            }

            if (var4 == null
               || var4.hitPos() == null
               || !isSafelyBreakable(var1, var4.hitPos())
               || var12 && !matchesBlockQuery(var1.method_8320(var4.hitPos()), var5)) {
               return false;
            }

            queueBlocksToBreak(var0, var2, List.of(var4.hitPos().method_10062()), var5);
            return true;
         } else {
            String var8 = "сломай это";
            return BoryaChatCommands.tryExecute(var0, var1, var2, var8, var8.split("\\s+"));
         }
      } else {
         String var6 = "копай над собой";
         return BoryaChatCommands.tryExecute(var0, var1, var2, var6, var6.split("\\s+"));
      }
   }

   private static boolean matchesBlockQuery(class_2680 var0, String var1) {
      if (var0 != null && !var0.method_26215() && !var0.method_51176()) {
         class_2248 var2 = var0.method_26204();
         String var3 = var2.method_9518().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
         String var4 = class_7923.field_41175.method_10221(var2).method_12832().toLowerCase(Locale.ROOT);
         if (!var3.contains(var1) && !var4.contains(var1)) {
            if ((var1.contains("доск") || var1.contains("plank")) && var0.method_26164(class_3481.field_15471)) {
               return true;
            }

            if ((var1.contains("дерев") || var1.contains("брев")) && var0.method_26164(class_3481.field_15475)) {
               return true;
            }

            if ((var1.contains("листв") || var1.contains("листь")) && var0.method_26164(class_3481.field_15503)) {
               return true;
            }

            if (!var1.contains("стекл") && !var1.contains("окн") || !var4.contains("glass") && !var3.contains("стекл")) {
               if ((var1.contains("земл") || var1.contains("дерн") || var1.contains("трав")) && var0.method_26164(class_3481.field_29822)) {
                  return true;
               }

               if ((var1.contains("пес") || var1.contains("sand")) && var0.method_26164(class_3481.field_15466)) {
                  return true;
               }

               if ((var1.contains("грави") || var1.contains("gravel")) && var0.method_27852(class_2246.field_10255)) {
                  return true;
               }

               if (!var1.contains("камен") && !var1.contains("булыж") || !var4.contains("stone") && !var4.contains("cobble")) {
                  if ((var1.contains("верстак") || var1.contains("craft")) && var0.method_27852(class_2246.field_9980)) {
                     return true;
                  } else if ((var1.contains("печк") || var1.contains("furnace")) && var4.contains("furnace")) {
                     return true;
                  } else if ((var1.contains("факел") || var1.contains("torch")) && var4.contains("torch")) {
                     return true;
                  } else if ((var1.contains("цвет") || var1.contains("flower")) && var0.method_26164(class_3481.field_20339)) {
                     return true;
                  } else if ((var1.contains("снег") || var1.contains("snow")) && var4.contains("snow")) {
                     return true;
                  } else {
                     return (var1.contains("глин") || var1.contains("clay")) && var4.contains("clay")
                        ? true
                        : (var1.contains("шерст") || var1.contains("wool")) && var0.method_26164(class_3481.field_15481);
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
      } else {
         return false;
      }
   }

   private static boolean executePlaceAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      String var5 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      class_1263 var6 = var0.bag();
      if (var6 == null) {
         return false;
      }

      int var7 = findPlaceableBlockSlot(var6, var5);
      if (var7 < 0) {
         return false;
      }

      class_1799 var8 = var6.method_5438(var7);
      if (var8.method_7909() instanceof class_1747 var9) {
         class_2338 var12 = choosePlacePos(var1, var0, var2, var4, var8.method_31574(class_1802.field_8810));
         if (var12 == null) {
            return false;
         }

         class_2680 var11 = var9.method_7711().method_9564();
         if (!var11.method_26184(var1, var12)) {
            return false;
         }

         var8.method_7934(1);
         if (var8.method_7960()) {
            var6.method_5447(var7, class_1799.field_8037);
         }

         var6.method_5431();
         var1.method_8652(var12, var11, 3);
         var0.method_6104(class_1268.field_5808);
         var0.method_5988().method_6230(var12.method_10263() + 0.5, var12.method_10264() + 0.5, var12.method_10260() + 0.5, 45.0F, 45.0F);
         var1.method_8396(null, var12, class_3417.field_14718, class_3419.field_15245, 0.8F, 1.0F);
         return true;
      } else {
         return false;
      }
   }

   private static int findPlaceableBlockSlot(class_1263 var0, String var1) {
      int var2 = -1;
      int var3 = Math.min(27, var0.method_5439());

      for (int var4 = 0; var4 < var3; var4++) {
         class_1799 var5 = var0.method_5438(var4);
         if (!var5.method_7960() && var5.method_7909() instanceof class_1747 var6) {
            if (var2 < 0 && !var5.method_31574(class_1802.field_8810)) {
               var2 = var4;
            }

            if (!var1.isEmpty() && !var1.equals("block") && !var1.equals("блок") && !var1.equals("сюда")) {
               String var9 = var5.method_7964().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
               String var8 = class_7923.field_41178.method_10221(var5.method_7909()).method_12832().toLowerCase(Locale.ROOT);
               if (var9.contains(var1) || var8.contains(var1)) {
                  return var4;
               }

               if (var1.contains("факел") && var5.method_31574(class_1802.field_8810)) {
                  return var4;
               }

               if (var1.contains("верстак") && var6.method_7711() == class_2246.field_9980) {
                  return var4;
               }

               if (var1.contains("печк") && var8.contains("furnace")) {
                  return var4;
               }

               if (var1.contains("сундук") && var8.contains("chest")) {
                  return var4;
               }

               if (var1.contains("кроват") && var8.contains("_bed")) {
                  return var4;
               }

               if (var1.contains("костер") && var8.contains("campfire")) {
                  return var4;
               }

               if ((var1.contains("доск") || var1.contains("дерев")) && var8.contains("planks")) {
                  return var4;
               }

               if ((var1.contains("камен") || var1.contains("булыж")) && (var8.contains("cobble") || var8.contains("stone"))) {
                  return var4;
               }

               if (var1.contains("земл") && var8.contains("dirt")) {
                  return var4;
               }

               if (var1.contains("стекл") && var8.contains("glass")) {
                  return var4;
               }
            } else if (!var5.method_31574(class_1802.field_8810)) {
               return var4;
            }
         }
      }

      return !var1.isEmpty() && !var1.equals("block") && !var1.equals("блок") && !var1.equals("сюда") ? -1 : var2;
   }

   private static class_2338 choosePlacePos(class_3218 var0, BoryaEntity var1, class_3222 var2, BoryaActionBridge.AimSnapshot var3, boolean var4) {
      ArrayList var5 = new ArrayList();
      if (var3 != null && var3.hitPos() != null && var3.hitFace() != null) {
         class_2338 var6 = var3.hitPos().method_10093(var3.hitFace());
         if (var6.method_10262(var1.method_24515()) <= 49.0) {
            var5.add(var6);
         }
      }

      class_2338 var11 = var1.method_24515();
      if (var4) {
         var5.add(var11);
         var5.add(var2.method_24515());
      } else {
         class_2350 var7 = var1.method_5735();
         var5.add(var11.method_10093(var7));
         var5.add(var11.method_10093(var7.method_10170()));
         var5.add(var11.method_10093(var7.method_10160()));
         var5.add(var2.method_24515().method_10093(var2.method_5735()));
      }

      Iterator var12 = var5.iterator();

      class_2338 var8;
      while (true) {
         if (!var12.hasNext()) {
            return null;
         }

         var8 = (class_2338)var12.next();
         if (var0.method_8477(var8)) {
            class_2680 var9 = var0.method_8320(var8);
            if ((var9.method_26215() || var9.method_45474())
               && var0.method_8320(var8.method_10074()).method_26206(var0, var8.method_10074(), class_2350.field_11036)) {
               if (var4) {
                  break;
               }

               class_238 var10 = new class_238(var8);
               if (!var1.method_5829().method_994(var10) && !var2.method_5829().method_994(var10)) {
                  break;
               }
            }
         }
      }

      return var8.method_10062();
   }

   private static boolean executeRideAction(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (BoryaTaczCompatHelper.tryBoardModdedVehicle(var0, var1, var2)) {
         return true;
      } else if (BoryaVehicleHelper.hasNearbyFreeMinecart(var0, var2, var1)) {
         return BoryaVehicleHelper.requestBoardMinecart(var0, var1, var2);
      } else {
         List var3 = var1.method_8390(
            class_1690.class, var0.method_5829().method_1014(10.0), var0x -> var0x != null && var0x.method_5805() && var0x.method_5685().size() < 2
         );
         class_1690 var4 = var3.stream().min(Comparator.comparingDouble(var1x -> var1x.method_5858(var0))).orElse(null);
         if (var4 != null) {
            stopCurrentTasks(var0);
            var0.method_5873(var4, true);
            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean executeEmoteAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      if (var4.contains("train") || var4.contains("sword") || var4.contains("ката") || var4.contains("меч") || var4.contains("тренир")) {
         return BoryaAfkAnimHelper.tryHandleChat(var0, var1, var2, "покажи тренировку с мечом");
      } else if (var4.contains("stretch") || var4.contains("потян") || var4.contains("потяг")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 18, 65);
         return true;
      } else if (var4.contains("groom") || var4.contains("умой") || var4.contains("умыв") || var4.contains("лапк")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 19, 65);
         return true;
      } else if (var4.contains("dance") || var4.contains("танц") || var4.contains("пляш")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 12, 75);
         return true;
      } else if (var4.contains("wave") || var4.contains("помаш") || var4.contains("привет")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 6, 45);
         return true;
      } else if (var4.contains("cheer") || var4.contains("ура") || var4.contains("радост") || var4.contains("праздн")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 4, 50);
         return true;
      } else if (var4.contains("point") || var4.contains("покаж") || var4.contains("укаж")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 8, 45);
         return true;
      } else if (!var4.contains("look") && !var4.contains("осмотр")) {
         BoryaReactionAnimHelper.playEmote(var0, var1, 15, 40);
         return true;
      } else {
         BoryaReactionAnimHelper.playEmote(var0, var1, 20, 60);
         return true;
      }
   }

   private static boolean isDigBlockSafe(class_3218 var0, class_2338 var1) {
      if (!isSafelyBreakable(var0, var1)) {
         return false;
      }

      class_2680 var2 = var0.method_8320(var1);
      class_2248 var3 = var2.method_26204();
      String var4 = class_7923.field_41175.method_10221(var3).method_12832();
      if (var3 != class_2246.field_9980
         && var3 != class_2246.field_10485
         && var3 != class_2246.field_10260
         && var3 != class_2246.field_16334
         && !var4.contains("chest")
         && !var4.contains("barrel")
         && !var4.contains("shulker")
         && !var4.contains("furnace")
         && !var4.contains("anvil")
         && !var4.endsWith("_bed")) {
         for (class_2350 var8 : class_2350.values()) {
            class_2338 var9 = var1.method_10093(var8);
            if (var0.method_8477(var9)) {
               if (!var0.method_8316(var9).method_15769()) {
                  return false;
               }

               class_2680 var10 = var0.method_8320(var9);
               if (var10.method_27852(class_2246.field_10164) || var10.method_27852(class_2246.field_10382)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static class_2350 resolveDigDirection(BoryaEntity var0, class_3222 var1, BoryaActionBridge.AimSnapshot var2, String var3) {
      class_2350 var4 = var2 != null && var2.lookDir() != null && var2.lookDir().method_10166().method_10179()
         ? var2.lookDir()
         : (var1.method_5735().method_10166().method_10179() ? var1.method_5735() : class_2350.field_11043);
      class_2350 var5 = LAST_DIG_DIR.get(var0.method_5667());
      class_2350 var6 = var5 != null ? var5 : var4;
      if (var3.contains("north") || var3.contains("север")) {
         return class_2350.field_11043;
      } else if (var3.contains("south") || var3.contains("юг")) {
         return class_2350.field_11035;
      } else if (var3.contains("east") || var3.contains("восток")) {
         return class_2350.field_11034;
      } else if (var3.contains("west") || var3.contains("запад")) {
         return class_2350.field_11039;
      } else if (var3.contains("opposite")
         || var3.contains("reverse")
         || var3.contains("back")
         || var3.contains("не в эту")
         || var3.contains("не туда")
         || var3.contains("в другую")
         || var3.contains("обрат")
         || var3.contains("назад")) {
         return var6.method_10153();
      } else if (var3.contains("left") || var3.contains("влев") || var3.contains("налев") || var3.contains("слев")) {
         return var4.method_10160();
      } else if (var3.contains("right") || var3.contains("вправ") || var3.contains("направ") || var3.contains("справ")) {
         return var4.method_10170();
      } else {
         return !var3.contains("forward")
               && !var3.contains("прям")
               && !var3.contains("вперед")
               && !var3.contains("aim")
               && !var3.contains("туда")
               && !var3.contains("сюда")
            ? var4
            : var4;
      }
   }

   private static boolean executeDigAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      String var5 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      class_2350 var6 = resolveDigDirection(var0, var2, var4, var5);
      ArrayList var7 = new ArrayList();
      if (!var5.contains("clear") && !var5.contains("расчист") && !var5.contains("площад") && !var5.contains("комнат")) {
         boolean var16 = var5.contains("stair_down") || var5.contains("лестниц") && !var5.contains("верх") || var5.contains("вниз");
         boolean var17 = var5.contains("stair_up") || var5.contains("лестниц") && var5.contains("верх") || var5.contains("наверх");
         boolean var18 = var4 != null
            && var4.hitPos() != null
            && var4.hitPos().method_10262(var0.method_24515()) <= 49.0
            && !var5.contains("opposite")
            && !var5.contains("reverse")
            && !var5.contains("back")
            && !var5.contains("left")
            && !var5.contains("right")
            && !var5.contains("назад")
            && !var5.contains("влев")
            && !var5.contains("вправ");
         class_2338 var19 = var18
            ? new class_2338(
               var4.hitPos().method_10263(), Math.min(var4.hitPos().method_10264(), var0.method_24515().method_10264()), var4.hitPos().method_10260()
            )
            : var0.method_24515().method_10093(var6);
         if (var16) {
            for (int var22 = 0; var22 < 6 && var7.size() < 16; var22++) {
               class_2338 var25 = var19.method_10079(var6, var22).method_10087(var22);

               for (int var27 = 0; var27 <= 2; var27++) {
                  class_2338 var29 = var25.method_10086(var27);
                  if (isDigBlockSafe(var1, var29)) {
                     var7.add(var29.method_10062());
                  }
               }
            }

            if (var7.isEmpty()) {
               return false;
            }

            LAST_DIG_DIR.put(var0.method_5667(), var6);
            LAST_DIG_MODE.put(var0.method_5667(), "лестница вниз");
            queueBlocksToBreak(var0, var2, var7, "лестница вниз");
            return true;
         } else if (var17) {
            for (int var21 = 0; var21 < 6 && var7.size() < 16; var21++) {
               class_2338 var24 = var19.method_10079(var6, var21).method_10086(var21);

               for (int var26 = 1; var26 <= 3; var26++) {
                  class_2338 var28 = var24.method_10086(var26);
                  if (isDigBlockSafe(var1, var28)) {
                     var7.add(var28.method_10062());
                  }
               }
            }

            if (var7.isEmpty()) {
               return false;
            }

            LAST_DIG_DIR.put(var0.method_5667(), var6);
            LAST_DIG_MODE.put(var0.method_5667(), "лестница вверх");
            queueBlocksToBreak(var0, var2, var7, "лестница вверх");
            return true;
         } else {
            for (int var20 = 0; var20 < 8 && var7.size() < 12; var20++) {
               class_2338 var23 = var19.method_10079(var6, var20);
               class_2338 var14 = var23;
               class_2338 var15 = var23.method_10084();
               if (isDigBlockSafe(var1, var15)) {
                  var7.add(var15.method_10062());
               }

               if (isDigBlockSafe(var1, var14)) {
                  var7.add(var14.method_10062());
               }
            }

            if (var7.isEmpty()) {
               return false;
            }

            LAST_DIG_DIR.put(var0.method_5667(), var6);
            LAST_DIG_MODE.put(var0.method_5667(), "тоннель");
            queueBlocksToBreak(var0, var2, var7, "копка (" + ruDirName(var6) + ")");
            return true;
         }
      } else {
         class_2338 var8 = var4 != null && var4.hitPos() != null && var4.hitPos().method_10262(var0.method_24515()) <= 64.0
            ? var4.hitPos()
            : var0.method_24515().method_10079(var6, 2);
         int var9 = var0.method_24515().method_10264();
         class_2339 var10 = new class_2339();

         for (int var11 = 0; var11 <= 2; var11++) {
            for (int var12 = -1; var12 <= 1; var12++) {
               for (int var13 = -1; var13 <= 1; var13++) {
                  var10.method_10103(var8.method_10263() + var12, Math.max(var9, var8.method_10264()) + var11, var8.method_10260() + var13);
                  if (isDigBlockSafe(var1, var10)) {
                     var7.add(var10.method_10062());
                  }
               }
            }
         }

         var7.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var0.method_24515())));
         if (var7.size() > 24) {
            var7 = new ArrayList(var7.subList(0, 24));
         }

         if (var7.isEmpty()) {
            return false;
         }

         LAST_DIG_DIR.put(var0.method_5667(), var6);
         LAST_DIG_MODE.put(var0.method_5667(), "расчистка 3x3");
         queueBlocksToBreak(var0, var2, var7, "расчистка");
         return true;
      }
   }

   private static int findAnySolidBuildingSlot(class_1263 var0) {
      int var1 = -1;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (!var3.method_7960() && var3.method_7909() instanceof class_1747 var4) {
            class_2248 var7 = var4.method_7711();
            String var6 = class_7923.field_41175.method_10221(var7).method_12832();
            if (var7 != class_2246.field_10336
               && var7 != class_2246.field_10099
               && var7 != class_2246.field_9980
               && !var6.contains("chest")
               && !var6.contains("furnace")
               && !var6.endsWith("_bed")
               && !var6.contains("door")
               && !var6.contains("sapling")
               && !var6.contains("flower")) {
               if (!var6.contains("sand") && !var6.contains("gravel") && !var6.contains("leaves")) {
                  return var2;
               }

               if (var1 < 0) {
                  var1 = var2;
               }
            }
         }
      }

      return var1;
   }

   private static boolean tryPlaceSingleBlock(class_3218 var0, BoryaEntity var1, class_3222 var2, class_2338 var3, boolean var4) {
      class_1263 var5 = var1.bag();
      if (var5 != null && var0.method_8477(var3)) {
         class_2680 var6 = var0.method_8320(var3);
         boolean var7 = var6.method_26215() || var6.method_45474() || var4 && var6.method_51176();
         if (!var7) {
            return false;
         }

         class_238 var8 = new class_238(var3);
         if (!var1.method_5829().method_994(var8) && !var2.method_5829().method_994(var8)) {
            int var9 = findAnySolidBuildingSlot(var5);
            if (var9 < 0) {
               return false;
            }

            class_1799 var10 = var5.method_5438(var9);
            if (var10.method_7909() instanceof class_1747 var11) {
               class_2680 var13 = var11.method_7711().method_9564();
               if (!var13.method_26184(var0, var3)) {
                  return false;
               }

               var10.method_7934(1);
               var5.method_5431();
               var0.method_8652(var3, var13, 3);
               var0.method_8396(null, var3, var13.method_26231().method_10598(), class_3419.field_15245, 0.85F, 1.0F);
               var1.method_6104(class_1268.field_5808);
               return true;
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

   private static boolean executeBuildAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      String var5 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      class_1263 var6 = var0.bag();
      if (var6 != null && findAnySolidBuildingSlot(var6) >= 0) {
         class_2350 var7 = var4 != null && var4.lookDir() != null && var4.lookDir().method_10166().method_10179()
            ? var4.lookDir()
            : (var2.method_5735().method_10166().method_10179() ? var2.method_5735() : class_2350.field_11043);
         stopCurrentTasks(var0);
         var0.flip("ходить за мной", false);
         BoryaFollowHelper.onSentHome(var0);
         BoryaFollowHelper.onClearedStayMode(var0);
         int var8 = 0;
         if (!var5.contains("bridge") && !var5.contains("мост")) {
            if (!var5.contains("pillar") && !var5.contains("столб") && !var5.contains("башн")) {
               if (!var5.contains("shelter") && !var5.contains("укрыт") && !var5.contains("дом") && !var5.contains("короб") && !var5.contains("шалаш")) {
                  class_2338 var15 = var0.method_24515().method_10079(var7, 2);
                  class_2350 var19 = var7.method_10170();

                  for (int var22 = -1; var22 <= 1; var22++) {
                     for (int var23 = 0; var23 <= 1; var23++) {
                        if (tryPlaceSingleBlock(var1, var0, var2, var15.method_10079(var19, var22).method_10086(var23), true)) {
                           var8++;
                        }
                     }
                  }

                  return var8 > 0;
               } else {
                  class_2338 var14 = var0.method_24515().method_10079(var7, 2);

                  for (int var17 = -1; var17 <= 1; var17++) {
                     for (int var20 = -1; var20 <= 1; var20++) {
                        if ((var17 != 0 || var20 != 0) && (var17 != -var7.method_10148() || var20 != -var7.method_10165())) {
                           for (int var12 = 0; var12 <= 1; var12++) {
                              if (tryPlaceSingleBlock(var1, var0, var2, var14.method_10069(var17, var12, var20), true)) {
                                 var8++;
                              }
                           }
                        }
                     }
                  }

                  for (int var18 = -1; var18 <= 1; var18++) {
                     for (int var21 = -1; var21 <= 1; var21++) {
                        if (tryPlaceSingleBlock(var1, var0, var2, var14.method_10069(var18, 2, var21), false)) {
                           var8++;
                        }
                     }
                  }

                  return var8 > 0;
               }
            } else {
               class_2338 var13 = var4 != null && var4.hitPos() != null && var4.hitPos().method_10262(var0.method_24515()) <= 36.0
                  ? var4.hitPos().method_10084()
                  : var0.method_24515().method_10079(var7, 2);

               for (int var16 = 0; var16 < 3; var16++) {
                  if (tryPlaceSingleBlock(var1, var0, var2, var13.method_10086(var16), true)) {
                     var8++;
                  }
               }

               return var8 > 0;
            }
         } else {
            class_2338 var9 = var2.method_5858(var0) <= 25.0 ? var2.method_24515() : var0.method_24515();

            for (int var10 = 1; var10 <= 5; var10++) {
               class_2338 var11 = var9.method_10079(var7, var10).method_10074();
               if (tryPlaceSingleBlock(var1, var0, var2, var11, true)) {
                  var8++;
               }
            }

            if (var8 > 0) {
               var0.method_5942()
                  .method_6337(
                     var9.method_10263() + 0.5 + var7.method_10148() * 2.0, var9.method_10264(), var9.method_10260() + 0.5 + var7.method_10165() * 2.0, 1.0
                  );
            }

            return var8 > 0;
         }
      } else {
         return false;
      }
   }

   private static int countBagItems(class_1263 var0, Predicate<class_1799> var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var1.test(var4)) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static class_1799 consumeBagItems(class_1263 var0, Predicate<class_1799> var1, int var2) {
      int var3 = var2;
      class_1799 var4 = class_1799.field_8037;

      for (int var5 = 0; var5 < var0.method_5439() && var3 > 0; var5++) {
         class_1799 var6 = var0.method_5438(var5);
         if (!var6.method_7960() && var1.test(var6)) {
            if (var4.method_7960()) {
               var4 = var6.method_7972();
            }

            int var7 = Math.min(var3, var6.method_7947());
            var6.method_7934(var7);
            var3 -= var7;
         }
      }

      if (var3 < var2) {
         var0.method_5431();
      }

      return var4;
   }

   private static boolean isLogStack(class_1799 var0) {
      if (var0.method_31573(class_3489.field_15539)) {
         return true;
      }

      String var1 = class_7923.field_41178.method_10221(var0.method_7909()).method_12832();
      return var1.endsWith("_log") || var1.endsWith("_stem") || var1.endsWith("_wood");
   }

   private static boolean isPlankStack(class_1799 var0) {
      return var0.method_31573(class_3489.field_15537) || class_7923.field_41178.method_10221(var0.method_7909()).method_12832().endsWith("_planks");
   }

   private static boolean isStoneMaterialStack(class_1799 var0) {
      return var0.method_31574(class_1802.field_20412) || var0.method_31574(class_1802.field_29025) || var0.method_31574(class_1802.field_23843);
   }

   private static class_1792 planksForLog(class_1799 var0) {
      if (var0.method_7960()) {
         return class_1802.field_8118;
      } else {
         String var1 = class_7923.field_41178.method_10221(var0.method_7909()).method_12832();
         if (var1.contains("birch")) {
            return class_1802.field_8191;
         } else if (var1.contains("spruce")) {
            return class_1802.field_8113;
         } else if (var1.contains("dark_oak")) {
            return class_1802.field_8404;
         } else if (var1.contains("jungle")) {
            return class_1802.field_8842;
         } else if (var1.contains("acacia")) {
            return class_1802.field_8651;
         } else if (var1.contains("cherry")) {
            return class_1802.field_42687;
         } else {
            return var1.contains("mangrove") ? class_1802.field_37507 : class_1802.field_8118;
         }
      }
   }

   private static boolean ensurePlanks(BoryaEntity var0, class_1263 var1, int var2) {
      while (countBagItems(var1, BoryaAddonBridge::isPlankStack) < var2 && countBagItems(var1, BoryaAddonBridge::isLogStack) >= 1) {
         class_1799 var3 = consumeBagItems(var1, BoryaAddonBridge::isLogStack, 1);
         AddonBoryaState.stowOrDrop(var0, new class_1799(planksForLog(var3), 4));
      }

      return countBagItems(var1, BoryaAddonBridge::isPlankStack) >= var2;
   }

   private static boolean ensureSticks(BoryaEntity var0, class_1263 var1, int var2) {
      while (countBagItems(var1, var0x -> var0x.method_31574(class_1802.field_8600)) < var2 && ensurePlanks(var0, var1, 2)) {
         consumeBagItems(var1, BoryaAddonBridge::isPlankStack, 2);
         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, 4));
      }

      return countBagItems(var1, var0x -> var0x.method_31574(class_1802.field_8600)) >= var2;
   }

   private static boolean executeCraftAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      class_1263 var5 = var0.bag();
      if (var5 == null) {
         return false;
      }

      boolean var6 = false;
      String var7 = "";
      if (var4.contains("факел") || var4.contains("torch")) {
         int var14;
         for (var14 = 0;
            var14 < 4
               && countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665)) >= 1
               && ensureSticks(var0, var5, 1);
            var6 = true
         ) {
            consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665), 1);
            consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8600), 1);
            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8810, 4));
            var14++;
         }

         var7 = "факелы x" + var14 * 4;
      } else if (!var4.contains("верстак") && !var4.contains("table") && !var4.contains("workbench")) {
         if (!var4.contains("сундук") && !var4.contains("chest")) {
            if (var4.contains("печк") || var4.contains("furnace")) {
               if (countBagItems(var5, BoryaAddonBridge::isStoneMaterialStack) >= 8) {
                  consumeBagItems(var5, BoryaAddonBridge::isStoneMaterialStack, 8);
                  AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8732, 1));
                  var6 = true;
                  var7 = "печка";
               }
            } else if (!var4.contains("кирк") && !var4.contains("pick")) {
               if (!var4.contains("меч") && !var4.contains("sword")) {
                  if (!var4.contains("топор") && !var4.contains("axe")) {
                     if (var4.contains("хлеб") || var4.contains("bread")) {
                        int var13;
                        for (var13 = 0; var13 < 4 && countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8861)) >= 3; var6 = true) {
                           consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8861), 3);
                           AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8229, 1));
                           var13++;
                        }

                        var7 = "хлеб x" + var13;
                     } else if (!var4.contains("палк") && !var4.contains("stick")) {
                        if (var4.contains("доск") || var4.contains("plank")) {
                           int var12;
                           for (var12 = 0; var12 < 2 && countBagItems(var5, BoryaAddonBridge::isLogStack) >= 1; var6 = true) {
                              class_1799 var9 = consumeBagItems(var5, BoryaAddonBridge::isLogStack, 1);
                              AddonBoryaState.stowOrDrop(var0, new class_1799(planksForLog(var9), 4));
                              var12++;
                           }

                           var7 = "доски x" + var12 * 4;
                        }
                     } else if (ensurePlanks(var0, var5, 2)) {
                        consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 2);
                        AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, 4));
                        var6 = true;
                        var7 = "палки x4";
                     }
                  } else if (ensureSticks(var0, var5, 2)) {
                     class_1792 var11 = null;
                     if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477)) >= 3) {
                        consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477), 3);
                        var11 = class_1802.field_8556;
                     } else if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620)) >= 3) {
                        consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620), 3);
                        var11 = class_1802.field_8475;
                     } else if (countBagItems(var5, BoryaAddonBridge::isStoneMaterialStack) >= 3) {
                        consumeBagItems(var5, BoryaAddonBridge::isStoneMaterialStack, 3);
                        var11 = class_1802.field_8062;
                     } else if (ensurePlanks(var0, var5, 3)) {
                        consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 3);
                        var11 = class_1802.field_8406;
                     }

                     if (var11 != null) {
                        consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8600), 2);
                        AddonBoryaState.stowOrDrop(var0, new class_1799(var11, 1));
                        var6 = true;
                        var7 = "топор";
                     }
                  }
               } else if (ensureSticks(var0, var5, 1)) {
                  class_1792 var10 = null;
                  if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477)) >= 2) {
                     consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477), 2);
                     var10 = class_1802.field_8802;
                  } else if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620)) >= 2) {
                     consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620), 2);
                     var10 = class_1802.field_8371;
                  } else if (countBagItems(var5, BoryaAddonBridge::isStoneMaterialStack) >= 2) {
                     consumeBagItems(var5, BoryaAddonBridge::isStoneMaterialStack, 2);
                     var10 = class_1802.field_8528;
                  } else if (ensurePlanks(var0, var5, 2)) {
                     consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 2);
                     var10 = class_1802.field_8091;
                  }

                  if (var10 != null) {
                     consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8600), 1);
                     AddonBoryaState.stowOrDrop(var0, new class_1799(var10, 1));
                     var6 = true;
                     var7 = "меч";
                  }
               }
            } else if (ensureSticks(var0, var5, 2)) {
               class_1792 var8 = null;
               if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477)) >= 3) {
                  consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8477), 3);
                  var8 = class_1802.field_8377;
               } else if (countBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620)) >= 3) {
                  consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8620), 3);
                  var8 = class_1802.field_8403;
               } else if (countBagItems(var5, BoryaAddonBridge::isStoneMaterialStack) >= 3) {
                  consumeBagItems(var5, BoryaAddonBridge::isStoneMaterialStack, 3);
                  var8 = class_1802.field_8387;
               } else if (ensurePlanks(var0, var5, 3)) {
                  consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 3);
                  var8 = class_1802.field_8647;
               }

               if (var8 != null) {
                  consumeBagItems(var5, var0x -> var0x.method_31574(class_1802.field_8600), 2);
                  AddonBoryaState.stowOrDrop(var0, new class_1799(var8, 1));
                  var6 = true;
                  var7 = "кирка";
               }
            }
         } else if (ensurePlanks(var0, var5, 8)) {
            consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 8);
            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8106, 1));
            var6 = true;
            var7 = "сундук";
         }
      } else if (ensurePlanks(var0, var5, 4)) {
         consumeBagItems(var5, BoryaAddonBridge::isPlankStack, 4);
         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8465, 1));
         var6 = true;
         var7 = "верстак";
      }

      if (var6) {
         var1.method_8396(null, var0.method_24515(), class_3417.field_17710, class_3419.field_15254, 0.7F, 1.1F);
         var0.method_6104(class_1268.field_5808);
         BoryaAiMemory.recordEvent(BoryaAiMemory.key(var2.method_5667(), var0.method_5667()), "Скрафтил: " + var7);
      }

      return var6;
   }

   private static boolean executeGuardAction(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      stopCurrentTasks(var0);
      BoryaFollowHelper.startFollowReliably(var0, var1, var2, false);
      class_1799 var3 = var0.method_6047();
      if (var3 == null
         || var3.method_7960()
         || !class_7923.field_41178.method_10221(var3.method_7909()).method_12832().contains("sword")
            && !class_7923.field_41178.method_10221(var3.method_7909()).method_12832().contains("axe")) {
         BoryaChatCommands.tryExecute(var0, var1, var2, "возьми меч", new String[]{"возьми", "меч"});
      }

      class_238 var4 = var2.method_5829().method_1014(14.0);
      class_1309 var5 = var1.method_8390(class_1309.class, var4, var1x -> var1x != null && var1x.method_5805() && var1x != var0 && var1x instanceof class_1569)
         .stream()
         .min(Comparator.comparingDouble(var1x -> var1x.method_5858(var2)))
         .orElse(null);
      if (var5 != null) {
         var0.method_5980(var5);
      }

      return true;
   }

   private static boolean executeScoutAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      String var5 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
      class_2350 var6 = resolveDigDirection(var0, var2, var4, var5);
      stopCurrentTasks(var0);
      BoryaPortalAndSleepHelper.cancelSleep(var0);
      BoryaFollowHelper.onSentHome(var0);
      BoryaFollowHelper.onClearedStayMode(var0);
      class_2338 var7 = var2.method_24515().method_10079(var6, 10);
      class_2338 var8 = var7;

      for (int var9 = 4; var9 >= -4; var9--) {
         class_2338 var10 = var7.method_10086(var9);
         if (var1.method_8477(var10)
            && var1.method_8320(var10).method_26215()
            && var1.method_8320(var10.method_10084()).method_26215()
            && var1.method_8320(var10.method_10074()).method_26206(var1, var10.method_10074(), class_2350.field_11036)) {
            var8 = var10.method_10062();
            break;
         }
      }

      var0.method_5942().method_6337(var8.method_10263() + 0.5, var8.method_10264(), var8.method_10260() + 0.5, 1.25);
      int var20 = var1.method_8390(
            class_1309.class, new class_238(var8).method_1014(12.0), var0x -> var0x != null && var0x.method_5805() && var0x instanceof class_1569
         )
         .size();
      int var21 = 0;
      boolean var11 = false;
      boolean var12 = false;
      class_2339 var13 = new class_2339();

      for (byte var14 = -8; var14 <= 8; var14 += 2) {
         for (byte var15 = -4; var15 <= 4; var15 += 2) {
            for (byte var16 = -8; var16 <= 8; var16 += 2) {
               var13.method_10103(var8.method_10263() + var14, var8.method_10264() + var15, var8.method_10260() + var16);
               if (var1.method_8477(var13)) {
                  class_2680 var17 = var1.method_8320(var13);
                  if (!var17.method_26215()) {
                     class_2248 var18 = var17.method_26204();
                     if (var18 == class_2246.field_10164) {
                        var11 = true;
                     } else {
                        String var19 = class_7923.field_41175.method_10221(var18).method_12832();
                        if (var19.endsWith("_ore") || var19.equals("ancient_debris")) {
                           var21++;
                        } else if (var19.contains("chest")) {
                           var12 = true;
                        }
                     }
                  }
               }
            }
         }
      }

      ArrayList var22 = new ArrayList();
      var22.add(var20 > 0 ? "врагов: " + var20 : "врагов нет");
      if (var21 > 0) {
         var22.add("руд заметно: " + var21);
      }

      if (var12) {
         var22.add("есть сундук");
      }

      if (var11) {
         var22.add("осторожно: лава");
      }

      String var23 = "Разведка (" + ruDirName(var6) + "): " + String.join(", ", var22);
      BoryaAiMemory.recordEvent(BoryaAiMemory.key(var2.method_5667(), var0.method_5667()), var23);
      BoryaReactionAnimHelper.playEmote(var0, var1, 20, 45);
      return true;
   }

   public static boolean executeAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String var4, BoryaActionBridge.AimSnapshot var5) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         String var6 = var4 != null ? var4.trim() : "";
         switch (var3) {
            case "follow":
               stopCurrentTasks(var0);
               BoryaFollowHelper.startFollowReliably(var0, var1, var2, false);
               return true;
            case "come":
               stopCurrentTasks(var0);
               BoryaPortalAndSleepHelper.cancelSleep(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               if (var0.method_5765()) {
                  var0.method_5848();
               }

               var0.method_5942().method_6340();
               var0.sendTo(var2.method_24515());
               var0.method_5942().method_6335(var2, 1.22);
               return true;
            case "stay":
               stopCurrentTasks(var0);
               BoryaFollowHelper.stopFollowing(var0, var1, var2, false);
               return true;
            case "stop":
               stopCurrentTasks(var0);
               var0.stop();
               var0.method_5942().method_6340();
               return true;
            case "home":
               stopCurrentTasks(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               var0.method_5942().method_6340();
               HomeMemory.Дом var20 = var0.дом() != null ? var0.дом().дом() : null;
               if (var20 != null) {
                  var0.sendTo(class_2338.method_49637(var20.x(), var20.низ() + 1, var20.z()));
               } else {
                  var0.stop();
               }

               return true;
            case "break":
               return executeBreakAction(var0, var1, var2, var6, var5);
            case "place":
               return executePlaceAction(var0, var1, var2, var6, var5);
            case "torch":
               if (executePlaceAction(var0, var1, var2, "факел", var5)) {
                  return true;
               }

               return BoryaChatCommands.tryExecute(var0, var1, var2, "поставь факел", new String[]{"поставь", "факел"});
            case "fish":
               if (!AddonSkillsData.has(AddonSkill.FISH_CAST)) {
                  return false;
               }

               stopCurrentTasks(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               AddonBoryaState.startOrder(var0, AddonBoryaState.Order.FISH, 9600L);
               return true;
            case "garden":
               if (!AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) {
                  return false;
               }

               stopCurrentTasks(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               AddonBoryaState.startOrder(var0, AddonBoryaState.Order.GARDEN, 4800L);
               return true;
            case "herd":
               if (!AddonSkillsData.has(AddonSkill.HERD_FEED)) {
                  return false;
               }

               stopCurrentTasks(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               AddonBoryaState.startOrder(var0, AddonBoryaState.Order.HERD, 4800L);
               return true;
            case "forage":
               String var19 = "добудь еды";
               return BoryaChatCommands.tryExecute(var0, var1, var2, var19, var19.split("\\s+"));
            case "mine":
               String var18 = var6.toLowerCase(Locale.ROOT).replace('ё', 'е');
               boolean var23 = var18.contains("пес")
                  || var18.contains("sand")
                  || var18.contains("грави")
                  || var18.contains("gravel")
                  || var18.contains("глин")
                  || var18.contains("clay")
                  || var18.contains("земл")
                  || var18.contains("dirt")
                  || var18.contains("снег")
                  || var18.contains("snow")
                  || var18.contains("камен")
                  || var18.contains("булыж")
                  || var18.contains("stone");
               if (var23) {
                  return executeBreakAction(var0, var1, var2, var6, var5);
               } else if (!OpenSkills.шахта()) {
                  return false;
               } else {
                  String var24 = var6.isEmpty() ? "сходи в шахту" : "сходи в шахту и накопай " + var6;
                  String var12 = var24.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
                  boolean var13 = BoryaChatCommands.tryExecute(var0, var1, var2, var12, var12.split("\\s+"));
                  if (!var13) {
                     stopCurrentTasks(var0);
                     var0.flip("ходить за мной", true);
                     BoryaFollowHelper.onFollowStarted(var0);
                  }

                  return true;
               }
            case "wood":
               stopCurrentTasks(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               BoryaFollowHelper.onClearedStayMode(var0);
               String var17 = "добудь дерева";
               BoryaChatCommands.tryExecute(var0, var1, var2, var17, var17.split("\\s+"));
               if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)) {
                  return true;
               }

               List var22 = TargetedMineLogic.findSafeResourceBlocks(
                  var1, var0, var2.method_24515(), 48, var0x -> var0x.method_26164(class_3481.field_15475), 12, true
               );
               if (var22.isEmpty()) {
                  var22 = TargetedMineLogic.findSafeResourceBlocks(
                     var1, var0, var0.method_24515(), 48, var0x -> var0x.method_26164(class_3481.field_15475), 12, true
                  );
               }

               if (!var22.isEmpty()) {
                  queueBlocksToBreak(var0, var2, var22, "дерево");
               }

               return true;
            case "sort":
               stopCurrentTasks(var0);
               BoryaSmartChestHelper.requestSmartStashOrder(var0, var1, var2, true);
               return true;
            case "stash":
               stopCurrentTasks(var0);
               BoryaSmartChestHelper.requestSmartStashOrder(var0, var1, var2, false);
               return true;
            case "eat":
               return BoryaChatCommands.tryExecute(var0, var1, var2, "поешь боря", new String[]{"поешь", "боря"});
            case "sleep":
               BoryaPortalAndSleepHelper.requestSleep(var0, var1, var2);
               return true;
            case "cook":
               BoryaCookingHelper.tryHandleChat(var1, var2, "приготовь еду");
               return true;
            case "give":
               String var16 = var6.isEmpty() ? "еду" : var6;
               String var21 = !var16.equals("all") && !var16.equals("все") && !var16.equals("всё")
                  ? ("дай " + var16).toLowerCase(Locale.ROOT).replace('ё', 'е').trim()
                  : "отдай все";
               return BoryaChatCommands.tryExecute(var0, var1, var2, var21, var21.split("\\s+"));
            case "equip":
               if (var6.isEmpty()) {
                  return false;
               }

               String var15 = ("возьми " + var6).toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
               return BoryaChatCommands.tryExecute(var0, var1, var2, var15, var15.split("\\s+"));
            case "unequip":
               String var14 = "освободи руки";
               return BoryaChatCommands.tryExecute(var0, var1, var2, var14, var14.split("\\s+"));
            case "scan_ores":
               if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE)) {
                  return FriendshipPerks.scanAndAnnounceOre(var0, var1, true);
               }

               return false;
            case "camp":
               BoryaCampHelper.toggleCampOrder(var0, var1, var2);
               return true;
            case "portal":
               String var9 = var6.toLowerCase(Locale.ROOT).replace('ё', 'е');
               boolean var10 = var9.contains("guide")
                  || var9.contains("вед")
                  || var9.contains("покаж")
                  || var9.contains("где")
                  || var9.contains("дорог")
                  || var9.contains("найди");
               if (var10) {
                  return PortalAndDimensionHelper.startPortalGuide(var0, var1, var2);
               }

               String var11 = "пошли в портал";
               return PortalAndDimensionHelper.tryHandlePortalChat(var0, var1, var2, var11, var11.split("\\s+"));
            case "ride":
               return executeRideAction(var0, var1, var2);
            case "dismount":
               if (BoryaVehicleHelper.isRidingMinecart(var0)) {
                  return BoryaVehicleHelper.requestDismountMinecart(var0, var1, var2);
               } else {
                  if (var0.method_5765()) {
                     var0.method_5848();
                     return true;
                  }

                  return false;
               }
            case "jump":
               if (var0.method_24828() && !var0.method_5765() && !var0.method_6113()) {
                  var0.method_5993().method_6233();
                  var0.method_6104(class_1268.field_5808);
               }

               return true;
            case "pet":
               return BoryaPetHelper.tryStartPet(var0, var1, var2, false);
            case "hug":
               return BoryaFriendAnimHelper.tryStart(var0, var1, var2, BoryaFriendAnimHelper.Kind.HUG, false);
            case "highfive":
               return BoryaFriendAnimHelper.tryStart(var0, var1, var2, BoryaFriendAnimHelper.Kind.HIGH_FIVE, false);
            case "dance":
               BoryaReactionAnimHelper.playEmote(var0, var1, 12, 75);
               return true;
            case "dig":
               return executeDigAction(var0, var1, var2, var6, var5);
            case "build":
               return executeBuildAction(var0, var1, var2, var6, var5);
            case "craft":
               return executeCraftAction(var0, var1, var2, var6);
            case "guard":
               return executeGuardAction(var0, var1, var2);
            case "scout":
               return executeScoutAction(var0, var1, var2, var6, var5);
            case "emote":
               return executeEmoteAction(var0, var1, var2, var6);
            case "talk_borya":
               return BoryaSocialChatHelper.tryTriggerPairChatNow(var1, var2);
            default:
               return false;
         }
      } else {
         return false;
      }
   }
}
