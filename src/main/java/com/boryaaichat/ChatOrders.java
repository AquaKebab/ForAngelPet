package com.boryaaichat;

import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.FieldOrders;
import com.boryaaichat.voice.BoryaSmartBuildTask;
import com.boryaaichat.voice.BoryaSmartOrders;
import com.boryaaichat.voice.BoryaTaskQueue;
import com.boryaaichat.voice.BoryaVoiceNetwork;
import java.util.List;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class ChatOrders {
   private static final boolean FIELD_ORDERS = present();
   private static final ThreadLocal<String> CUSTOM_FAILURE = new ThreadLocal<>();

   private ChatOrders() {
   }

   private static boolean present() {
      try {
         Class.forName("com.boryaaddon.ai.FieldOrders", false, ChatOrders.class.getClassLoader());
         return true;
      } catch (ClassNotFoundException var1) {
         return false;
      }
   }

   private static boolean action(String var0) {
      return var0 != null && !var0.isBlank() && !"none".equals(var0);
   }

   private static String failed(String var0) {
      String var1 = CUSTOM_FAILURE.get();
      CUSTOM_FAILURE.remove();
      if (var1 != null && !var1.isBlank()) {
         return var1;
      }

      return switch (var0) {
         case "attack" -> "Рядом нет подходящей цели для атаки.";
         case "come" -> "Пока не нашёл проход к тебе. Подойди ближе или освободи дорогу.";
         case "fish" -> "Не получилось порыбачить. Проверь навык рыбалки, удочку и воду рядом.";
         case "mine" -> "Не получилось пойти в шахту. Проверь навык «Шахта» и кирку у Бори.";
         case "wood" -> "Тут вокруг нет деревьев — отойдём ближе к лесу?";
         case "loot" -> "На земле рядом ничего не валяется.";
         case "give" -> "У меня в мешке этого нет.";
         case "portal" -> "Не вижу портал рядом — подведи меня ближе!";
         case "build" -> "Блоков в мешке нет и копнуть рядом нечего — скинь хоть земли или булыжника!";
         case "garden", "herd", "hunt" -> "Не получилось начать. Проверь навык этой работы и доступ к цели.";
         default -> "Не получилось выполнить команду. Проверь цель и нужные предметы.";
      };
   }

   private static boolean run(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, String var4, BoryaActionBridge.AimSnapshot var5) {
      CUSTOM_FAILURE.remove();
      if (var0 != null && var0.isAlive() && var0.level() == var1 && var2.level() == var1) {
         if (!BoryaActionBridge.hasAddon() || !BoryaCombatHelper.isUnavailable(var0) && BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
            if (var3.equals("stop") || var3.equals("stay") || var3.equals("come") || var3.equals("follow") || var3.equals("home") || var3.equals("portal")) {
               BoryaSmartBuildTask.cancel(var0);
               BoryaSmartOrders.cancel(var0);
               if (var3.equals("stop") || var3.equals("stay")) {
                  BoryaTaskQueue.cancel(var0);
               }
            }

            if (var3.equals("look_sky")) {
               BoryaVoiceNetwork.holdSkyGaze(var0, var1, 38);
               return true;
            }

            if (var3.equals("look_around")) {
               return BoryaActionBridge.hasAddon() ? BoryaAddonBridge.executeAction(var0, var1, var2, "emote", "look", var5) : true;
            }

            if (var3.equals("loot")) {
               if (BoryaSmartOrders.startLootPickup(var0, var1, var2)) {
                  return true;
               }

               CUSTOM_FAILURE.set("На земле рядом ничего не валяется.");
               return false;
            } else if (!var3.equals("dig") || var4 == null || !var4.startsWith("pit") && !var4.contains("ям")) {
               if (var3.equals("break")
                  && var4 != null
                  && (var4.equals("wall") || var4.equals("aim") && (var5 == null || var5.hitPos() == null))
                  && BoryaSmartOrders.startBreakFarAim(var0, var1, var2, var4.equals("wall"))) {
                  return true;
               }

               if (var3.equals("place")
                  && var4 != null
                  && !var4.isBlank()
                  && (var5 == null || var5.hitPos() == null)
                  && BoryaSmartOrders.startPlaceAtAim(var0, var1, var2, var4)) {
                  return true;
               }

               if (var3.equals("give") && BoryaSmartOrders.hasQuantityHint(var4)) {
                  String var6 = BoryaSmartOrders.tryGiveWithQuantity(var0, var1, var2, var4);
                  if ("NONE".equals(var6)) {
                     CUSTOM_FAILURE.set("У меня в мешке этого нет!");
                     return false;
                  }

                  if (var6 != null && var6.startsWith("PARTIAL:")) {
                     BoryaSmartOrders.reportToPlayer(var0, var1, var2.getUUID(), "Было только " + var6.substring(8) + " шт. — скинул всё, что было!");
                     return true;
                  }

                  if (var6 != null && var6.startsWith("OK:")) {
                     return true;
                  }
               }

               if (var3.equals("build") && BoryaSmartBuildTask.isSmartBuildMode(var4)) {
                  BoryaSmartBuildTask.StartStatus var12 = BoryaSmartBuildTask.start(var0, var1, var2, var4);
                  if (var12 == BoryaSmartBuildTask.StartStatus.NO_BLOCKS) {
                     CUSTOM_FAILURE.set("Блоков в мешке нет и копнуть рядом нечего — скинь земли, булыжника или досок!");
                     return false;
                  } else {
                     return var12 == BoryaSmartBuildTask.StartStatus.STARTED;
                  }
               } else if (var3.equals("portal")) {
                  BlockPos var11 = BoryaSmartBuildTask.findNearbyPortal(var1, var0.blockPosition(), var2.blockPosition(), 34);
                  if (var11 != null && var11.getY() >= var0.blockPosition().getY() + 2) {
                     BoryaSmartBuildTask.StartStatus var14 = BoryaSmartBuildTask.startToPos(var0, var1, var2, var11, true);
                     if (var14 == BoryaSmartBuildTask.StartStatus.STARTED) {
                        return true;
                     }
                  }

                  if (BoryaActionBridge.hasAddon()) {
                     boolean var15 = BoryaAddonBridge.executeAction(var0, var1, var2, "portal", var4, var5);
                     if (var15) {
                        return true;
                     }
                  }

                  if (var11 == null) {
                     CUSTOM_FAILURE.set("Я рядом портала не вижу — подведи меня поближе!");
                  }

                  return false;
               } else if (var3.equals("wood")) {
                  if (!BoryaSmartOrders.hasNearbyTrees(var1, var0, 44)) {
                     CUSTOM_FAILURE.set("Тут вокруг нет деревьев ближе 44 блоков — отойдём к лесу?");
                     return false;
                  }

                  int var10 = BoryaSmartOrders.parseRequestedCount(var4);
                  boolean var13 = BoryaActionBridge.hasAddon() && BoryaAddonBridge.executeAction(var0, var1, var2, "wood", "", var5);
                  if (var13 && var10 > 0) {
                     BoryaSmartOrders.startWoodCountWatcher(var0, var1, var2, var10);
                  }

                  return var13;
               } else {
                  if (var3.equals("mine")
                     && BoryaActionBridge.hasAddon()
                     && !BoryaSmartOrders.hasPickaxe(var0)
                     && BoryaSmartOrders.canCraftPickaxeFromBag(var0)) {
                     boolean var8 = BoryaAddonBridge.executeAction(var0, var1, var2, "craft", "кирка", var5);
                     if (var8) {
                        BoryaTaskQueue.enqueueRemaining(
                           var0,
                           var1,
                           var2,
                           "craft",
                           List.of(new BoryaTaskQueue.Step("mine", var4 == null ? "" : var4)),
                           (var0x, var1x, var2x, var3x, var4x) -> run(var0x, var1x, var2x, var3x, var4x, null)
                        );
                        BoryaSmartOrders.reportToPlayer(var0, var1, var2.getUUID(), "Кирки не было, но ресы есть — крафчу кирку и сразу в шахту!");
                        return true;
                     }
                  }

                  if (var3.equals("dragon") && FIELD_ORDERS) {
                     return FieldOrders.dragon(var0, var1, var2);
                  }

                  if (var3.equals("attack")) {
                     if (var4 != null && !var4.isBlank() && BoryaSmartOrders.trySmartAttack(var0, var1, var2, var4)) {
                        return true;
                     } else {
                        return BoryaActionBridge.tryAttackTarget(var0, var1, var2) ? true : BoryaSmartOrders.trySmartAttack(var0, var1, var2, var4);
                     }
                  } else if ((!var3.equals("jump") || var0.onGround()) && (!var3.equals("dismount") || var0.isPassenger())) {
                     if (BoryaActionBridge.hasAddon()) {
                        return BoryaAddonBridge.executeAction(var0, var1, var2, var3, var4, var5);
                     }

                     switch (var3) {
                        case "come":
                           return var0.sendTo(var2.blockPosition());
                        case "jump":
                        case "follow":
                        case "stay":
                        case "stop":
                        case "dismount":
                           BoryaActionBridge.executeAction(var0, var1, var2, var3, var4, var5);
                           return true;
                        default:
                           return false;
                     }
                  } else {
                     return false;
                  }
               }
            } else {
               if (BoryaSmartOrders.startDigPit(var0, var1, var2, var4)) {
                  return true;
               }

               CUSTOM_FAILURE.set("Здесь нечего безопасно копать для ямы.");
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean direct(ServerPlayer var0, ServerLevel var1, BoryaEntity var2, String var3, BoryaAiConfig var4) {
      if (!FIELD_ORDERS) {
         return false;
      }

      String var5 = FieldOrders.directAction(var3);
      if (var5.isEmpty()) {
         return false;
      }

      String var6;
      if (!var4.allowActions) {
         var6 = "В настройках AI-чата выключено выполнение команд.";
      } else if (!run(var2, var1, var0, var5, "", null)) {
         var6 = failed(var5);
      } else {
         var6 = switch (var5) {
            case "dragon" -> null;
            case "follow" -> "Иду за тобой.";
            case "come" -> "Иду к тебе.";
            case "fish" -> "Иду рыбачить.";
            case "mine" -> null;
            case "garden" -> "Начинаю осматривать грядки.";
            case "herd" -> "Пойду проверю животных.";
            default -> "Останавливаюсь.";
         };
      }

      if (var6 != null) {
         var0.sendSystemMessage(Component.literal("Боря » " + var6));
      }

      return true;
   }

   public static String perform(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BoryaAiClient.AiReply var3, BoryaActionBridge.AimSnapshot var4, boolean var5, String var6
   ) {
      String var7 = var3.action();
      String var8 = var3.secondAction();
      List var9 = BoryaTaskQueue.consumeStagedPlan(var0);
      if (!action(var7) && !action(var8)) {
         return var6 != null
               && var6.trim()
                  .toLowerCase(Locale.ROOT)
                  .matches(
                     "(?:боря[, ]+)?(?:добудь|принеси|сломай|поставь|построй|скрафти|копай|сруби|атакуй|бей|покорми|собери|порыбачь|рыбачь|полови|сходи|иди в шахту)\\b[^?]*"
                  )
            ? "Понял, что это просьба, но не разобрал действие. Уточни, что сделать и с чем."
            : var3.text();
      }

      if (!var5) {
         return "В настройках AI-чата выключено выполнение команд.";
      }

      BoryaActionBridge.clearAddonSuppression(var0);
      BoryaTaskQueue.cancel(var0);
      if (var9 != null && var9.size() >= 2) {
         BoryaTaskQueue.Step var10 = (BoryaTaskQueue.Step)var9.get(0);
         if (!run(var0, var1, var2, var10.action(), var10.param(), var4)) {
            return failed(var10.action());
         }

         List var11 = var9.subList(1, var9.size());
         BoryaTaskQueue.enqueueRemaining(
            var0, var1, var2, var10.action(), var11, (var0x, var1x, var2x, var3x, var4x) -> run(var0x, var1x, var2x, var3x, var4x, null)
         );
         return var3.text();
      } else {
         if (action(var7) && !run(var0, var1, var2, var7, var3.actionParam(), var4)) {
            return failed(var7);
         }

         if (action(var8) && !var8.equals(var7)) {
            BoryaTaskQueue.enqueueRemaining(
               var0,
               var1,
               var2,
               var7,
               List.of(new BoryaTaskQueue.Step(var8, var3.secondActionParam() == null ? "" : var3.secondActionParam())),
               (var0x, var1x, var2x, var3x, var4x) -> run(var0x, var1x, var2x, var3x, var4x, null)
            );
         }

         return var3.text();
      }
   }

   public static void cooldown(ServerPlayer var0) {
      var0.sendSystemMessage(Component.literal("Боря » Секунду, я ещё не готов к новому запросу. Повтори команду чуть позже."));
   }
}
