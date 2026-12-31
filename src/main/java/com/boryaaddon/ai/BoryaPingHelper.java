package com.boryaaddon.ai;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1472;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2398;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class BoryaPingHelper {
   public static final int TARGET_BLOCK = 0;
   public static final int TARGET_ENTITY = 1;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaPingHelper.PingOrder> ACTIVE_ORDERS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPingHelper.PingMarker> ACTIVE_MARKERS = new ConcurrentHashMap<>();

   private BoryaPingHelper() {
   }

   public static void clearAll() {
      ACTIVE_ORDERS.clear();
      ACTIVE_MARKERS.clear();
   }

   public static boolean hasActivePingOrder(BoryaEntity var0) {
      return var0 != null && ACTIVE_ORDERS.containsKey(var0.method_5667());
   }

   public static boolean isAttackingAny(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaPingHelper.PingOrder var1 = ACTIVE_ORDERS.get(var0.method_5667());
      return var1 != null && "attack".equals(var1.actionId);
   }

   public static boolean isInCloseCombat(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.method_5667());
         if (var2 != null && "attack".equals(var2.actionId) && var2.entityUuid != null) {
            class_1297 var3 = var1.method_14190(var2.entityUuid);
            return var3 != null && var3.method_5805() && var0.method_5858(var3) <= 12.25;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isAttackingEntity(BoryaEntity var0, class_1297 var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.method_5667());
         return var2 != null && "attack".equals(var2.actionId) && var2.entityUuid != null && var2.entityUuid.equals(var1.method_5667());
      } else {
         return false;
      }
   }

   public static void cancelPingOrder(BoryaEntity var0) {
      CoreBugFixHooks.onPingOrderCancelling(var0);
      if (var0 != null) {
         BoryaPingHelper.PingOrder var1 = ACTIVE_ORDERS.remove(var0.method_5667());
         if (var1 != null) {
            var0.method_5728(false);
            if (var1.funStarted) {
               var0.method_5660(false);
            }
         }
      }
   }

   public static void performMeleeStrike(BoryaEntity var0, class_3218 var1, class_1309 var2) {
      BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var2, 42.0F);
   }

   public static class_243 getActivePingTargetVec(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         BoryaPingHelper.PingOrder var2 = ACTIVE_ORDERS.get(var0.method_5667());
         if (var2 == null) {
            return null;
         } else if (var2.targetKind == 1 && var2.entityUuid != null) {
            class_1297 var3 = var1.method_14190(var2.entityUuid);
            return var3 != null && var3.method_5805() ? var3.method_19538() : null;
         } else {
            return var2.blockPos != null ? class_243.method_24953(var2.blockPos) : null;
         }
      } else {
         return null;
      }
   }

   public static void handlePingAction(class_3222 var0, int var1, int var2, class_2338 var3, String var4) {
      if (CoreBugFixHooks.validatePingPacket(var0, var1, var3)) {
         if (!CoreBugFixHooks.handleCustomPingAction(var0, var1, var3, var4)) {
            if (var0 != null && var4 != null && !var4.isEmpty()) {
               if (var0.method_37908() instanceof class_3218 var5) {
                  BoryaEntity var15 = findNearbyBorya(var5, var0, 36.0);
                  if (var15 != null) {
                     long var7 = var5.method_8510();
                     class_1297 var9 = var1 == 1 ? var5.method_8469(var2) : null;
                     if (var1 != 1 || var9 != null && var9.method_5805()) {
                        if (var1 != 0 || var3 != null && !(var3.method_10262(var0.method_24515()) > 676.0)) {
                           if (var9 == null || !(var0.method_5858(var9) > 676.0)) {
                              BoryaPingHelper.PingMarker var10 = new BoryaPingHelper.PingMarker();
                              var10.targetKind = var1;
                              var10.entityUuid = var9 != null ? var9.method_5667() : null;
                              var10.blockPos = var3;
                              var10.untilTick = var7 + 70L;
                              ACTIVE_MARKERS.put(var15.method_5667(), var10);
                              class_243 var11 = var9 != null
                                 ? var9.method_19538().method_1031(0.0, var9.method_17682() * 0.65, 0.0)
                                 : class_243.method_24953(var3).method_1031(0.0, 0.55, 0.0);
                              spawnPingParticles(var5, var11, true);
                              var5.method_8396(null, class_2338.method_49638(var11), class_3417.field_14627, class_3419.field_15248, 0.45F, 1.48F);
                              PortalAndDimensionHelper.facePointSmoothly(var15, var11);
                              var15.eyes().разглядывать(var11, 65);
                              switch (var4) {
                                 case "inspect":
                                    handleInspect(var15, var5, var0, var1, var9, var3);
                                    break;
                                 case "come_here":
                                    cancelPingOrder(var15);
                                    CoreBugFixHooks.handleComeHerePingDispatch(var15, var5, var0, var1, var3);
                                    return;
                                 case "barter":
                                    cancelPingOrder(var15);
                                    PiglinBarterHelper.requestBarter(var15, var5, var0);
                                    break;
                                 case "board_boat":
                                    cancelPingOrder(var15);
                                    BoryaSmartBrain.toggleBoatCommand(var15, var5, var0);
                                    break;
                                 case "enter_portal":
                                    cancelPingOrder(var15);
                                    boolean var16 = var3 != null && var5.method_8320(var3).method_26204() == class_2246.field_10027;
                                    PortalAndDimensionHelper.requestEnterPortal(var15, var5, var0, !var16, var16);
                                    break;
                                 case "sort_chest":
                                    cancelPingOrder(var15);
                                    if (var3 != null) {
                                       AddonBoryaState.Data var14 = AddonBoryaState.of(var15);
                                       var14.sortSpecificChestPos = var3;
                                       AddonBoryaState.startOrder(var15, AddonBoryaState.Order.SORT_CHESTS, var7 + 2400L);
                                       AddonSpeech.speakExact(var15, "Понял, сейчас наведу порядок в этом сундуке!", "радость", 9, null, var11);
                                    }
                                    break;
                                 case "smelt_ore":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "ore");
                                    break;
                                 case "smelt_food":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "food");
                                    break;
                                 case "smelt_collect":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "collect");
                                    break;
                                 case "smelt_fuel":
                                    cancelPingOrder(var15);
                                    BoryaSmeltHelper.requestSmeltOrder(var15, var5, var0, var3, "fuel");
                                    break;
                                 case "attack":
                                 case "shear":
                                 case "milk":
                                 case "feed":
                                 case "pickup_item":
                                 case "mine_block":
                                 case "toggle_block":
                                 case "stash_chest":
                                 case "fun_bed_jump":
                                 case "fun_ring_bell":
                                 case "fun_play_note":
                                 case "fun_dance":
                                 case "fun_warm_paws":
                                 case "fun_slime_bounce":
                                 case "fun_sniff_cake":
                                 case "fun_chime_amethyst":
                                 case "fun_pumpkin_face":
                                 case "fun_greet_pet":
                                 case "fun_wave_villager":
                                    if (!preCheckActionPossible(var15, var5, var0, var4, var9, var3, var11)) {
                                       return;
                                    }

                                    startTimedPingOrder(var15, var5, var0, var4, var1, var9, var3, var11, var7);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void handleInspect(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3, class_1297 var4, class_2338 var5) {
      BoryaInspectDialogueHelper.handlePingInspect(var0, var1, var2, var3, var4, var5);
   }

   private static boolean preCheckActionPossible(
      BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, class_1297 var4, class_2338 var5, class_243 var6
   ) {
      if (CoreBugFixHooks.rejectImpossiblePingAction(var0, var1, var2, var3, var5)) {
         return false;
      }

      if (CoreBugFixHooks.rejectImpossibleEntityPingAction(var0, var1, var2, var3, var4)) {
         return false;
      }

      if ("attack".equals(var3)) {
         if (!(var4 instanceof class_1309) || var4 instanceof class_1657 || var4 instanceof BoryaEntity || var4 instanceof class_1531) {
            return false;
         }
      } else if ("shear".equals(var3)) {
         if (!(var4 instanceof class_1472 var13) || !var13.method_27072()) {
            AddonSpeech.speakExact(var0, "Эту овечку сейчас не подстричь — шерсть ещё не отросла!", "вопрос", 8, null, var6);
            return false;
         }

         if (!hasItemInHandOrBag(var0, class_1802.field_8868)) {
            AddonSpeech.speakExact(var0, "Рад бы подстричь, но у меня нет ножниц! Кинь ножницы — сразу сделаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("milk".equals(var3)) {
         if (!(var4 instanceof class_1430)) {
            return false;
         }

         if (!hasItemInHandOrBag(var0, class_1802.field_8550)) {
            AddonSpeech.speakExact(var0, "Чтобы подоить, мне нужно пустое ведро! Кинь ведро — и сразу сделаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("feed".equals(var3)) {
         if (!(var4 instanceof class_1429 var12)) {
            return false;
         }

         if (!hasBreedingFoodFor(var0, var12)) {
            AddonSpeech.speakExact(var0, "У меня в мешке нет подходящего корма для неё! Поделишься едой для зверушки?", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("mine_block".equals(var3) && var5 != null) {
         class_2680 var11 = var1.method_8320(var5);
         float var14 = var11.method_26214(var1, var5);
         if (var11.method_26215() || var14 < 0.0F) {
            AddonSpeech.speakExact(var0, "Этот блок вообще неразрушимый — даже пытаться бесполезно!", "вопрос", 6, null, var6);
            return false;
         }

         String var15 = class_7923.field_41175.method_10221(var11.method_26204()).method_12832();
         boolean var10 = var11.method_29291() || var15.contains("ore") || var15.contains("stone") || var15.contains("deepslate") || var15.contains("obsidian");
         if (var10 && !BoryaSmartBrain.hasRealPickaxe(var0)) {
            AddonSpeech.speakExact(var0, "Чтобы добыть это, нужна кирка, а у меня её нет! Кинь кирку — сразу раскопаю!", "вопрос", 8, null, var6);
            return false;
         }
      } else if ("toggle_block".equals(var3) && var5 != null) {
         class_2680 var7 = var1.method_8320(var5);
         if (var7.method_26204() instanceof class_2323 var8 && !var8.method_51169().comp_1471()) {
            AddonSpeech.speakExact(var0, "Это железная дверь — руками её не открыть, нужен рычаг или кнопка!", "вопрос", 8, null, var6);
            return false;
         }
      }

      return true;
   }

   private static void startTimedPingOrder(
      BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, int var4, class_1297 var5, class_2338 var6, class_243 var7, long var8
   ) {
      CoreBugFixHooks.onStartingPingOrder(var0, var1, var2);
      PortalAndDimensionHelper.cancelActiveOrders(var0);
      PiglinBarterHelper.stopBarter(var0, null, false);
      DragonFightHelper.stopManualFocus(var0);
      BoryaSmeltHelper.cancelSmelt(var0);
      CoopHuntHelper.cancelHunt(var0);
      AddonBoryaState.stopOrder(var0);
      GhastAndCommandFixes.clearComeHereSpot(var0);
      PortalAndDimensionHelper.interruptCompetingTasks(var0);
      var0.stop();
      BoryaSmartBrain.setExplicitStayMode(var0, false);
      PortalAndDimensionHelper.markPlayerCommandPriority(var0, var8, 360L);
      BoryaPingHelper.PingOrder var10 = new BoryaPingHelper.PingOrder();
      var10.actionId = var3;
      var10.targetKind = var4;
      var10.entityUuid = var5 != null ? var5.method_5667() : null;
      var10.blockPos = var6;
      var10.playerUuid = var2.method_5667();
      var10.startedTick = var8;
      var10.untilTick = "attack".equals(var3) ? var8 + 480L : var8 + 340L;
      ACTIVE_ORDERS.put(var0.method_5667(), var10);
      String var11;
      byte var12;
      String var13;
      switch (var3) {
         case "attack":
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            var11 = !(var5 instanceof class_1588) && !(var5 instanceof class_1569) ? "Понял, сейчас разберусь с целью!" : "Понял, беру этого врага на себя!";
            var12 = 17;
            var13 = "радость";
            break;
         case "shear":
            var11 = "Бегу стричь овечку! Ножницы наготове!";
            var12 = 4;
            var13 = "радость";
            break;
         case "milk":
            var11 = "Сейчас надою свежего молока!";
            var12 = 9;
            var13 = "радость";
            break;
         case "feed":
            var11 = "Угощу зверушку вкусняшкой, уже иду!";
            var12 = 4;
            var13 = "радость";
            break;
         case "pickup_item":
            var11 = "Вижу добычу — сейчас подберу!";
            var12 = 9;
            var13 = "радость";
            break;
         case "mine_block":
            var11 = "Вижу блок, бегу добывать!";
            var12 = 3;
            var13 = "радость";
            break;
         case "toggle_block":
            var11 = "Сейчас открою / нажму!";
            var12 = 3;
            var13 = "спокойно";
            break;
         case "stash_chest":
            var11 = "Сбегаю скину лишнее в этот сундук!";
            var12 = 9;
            var13 = "спокойно";
            break;
         case "fun_bed_jump":
            var11 = "О, на кровати попрыгать?! Бегу!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_ring_bell":
            var11 = "Сейчас как звякну в колокол!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_play_note":
            var11 = "Сейчас сыграю маленькую песенку!";
            var12 = 4;
            var13 = "радость";
            break;
         case "fun_dance":
            var11 = "О, время танцев!! Бегу к проигрывателю!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_warm_paws":
            var11 = "О, у костра погреться — с удовольствием!";
            var12 = 4;
            var13 = "спокойно";
            break;
         case "fun_slime_bounce":
            var11 = "Батут из слизи!! Бегу прыгать!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_sniff_cake":
            var11 = "ТОРТ?! Бегу поближе посмотреть!!";
            var12 = 9;
            var13 = "радость";
            break;
         case "fun_chime_amethyst":
            var11 = "Обожаю, как аметист звенит — сейчас постучу!";
            var12 = 6;
            var13 = "радость";
            break;
         case "fun_pumpkin_face":
            var11 = "Хех, сейчас проверю, кто страшнее — я или тыква!";
            var12 = 4;
            var13 = "радость";
            break;
         case "fun_greet_pet":
         case "fun_wave_villager":
            var11 = "Сейчас подойду поздороваюсь!";
            var12 = 4;
            var13 = "радость";
            break;
         default:
            var11 = "Понял, уже иду!";
            var12 = 9;
            var13 = "радость";
      }

      AddonSpeech.speakExact(var0, var11, var13, var12, null, var7);
      if ("attack".equals(var3) && var5 != null) {
         var10.attackCooldown = 8;
         var10.lastRepathTick = var8;
         var10.lastPathX = var5.method_23317();
         var10.lastPathZ = var5.method_23321();
         var0.method_5728(false);
         var0.method_5942().method_6335(var5, 1.05);
      } else {
         var0.method_5942().method_6337(var7.field_1352, var7.field_1351, var7.field_1350, 1.05);
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null) {
         if (BoryaCombatHelper.isIncapacitated(var0)) {
            cancelPingOrder(var0);
         } else {
            UUID var4 = var0.method_5667();
            BoryaPingHelper.PingMarker var5 = ACTIVE_MARKERS.get(var4);
            if (var5 != null) {
               if (var2 > var5.untilTick) {
                  ACTIVE_MARKERS.remove(var4);
               } else if (var2 % 6L == 0L) {
                  class_243 var6 = null;
                  if (var5.targetKind == 1 && var5.entityUuid != null) {
                     class_1297 var7 = var1.method_14190(var5.entityUuid);
                     if (var7 != null && var7.method_5805()) {
                        var6 = var7.method_19538().method_1031(0.0, var7.method_17682() + 0.35, 0.0);
                     }
                  } else if (var5.blockPos != null) {
                     var6 = class_243.method_24953(var5.blockPos).method_1031(0.0, 0.65, 0.0);
                  }

                  if (var6 != null) {
                     spawnPingParticles(var1, var6, false);
                  }
               }
            }

            BoryaPingHelper.PingOrder var10 = ACTIVE_ORDERS.get(var4);
            if (var10 != null) {
               if (var2 > var10.untilTick) {
                  cancelPingOrder(var0);
                  var0.method_5942().method_6340();
                  if (!var10.funStarted) {
                     AddonSpeech.speakExact(var0, "Не успел добраться до метки — покажи ещё раз поближе!", "вопрос", 8, null, null);
                  }
               } else {
                  class_3222 var11 = var10.playerUuid != null && var1.method_14190(var10.playerUuid) instanceof class_3222 var8 ? var8 : null;
                  if (var10.targetKind == 1) {
                     tickEntityPingOrder(var0, var1, var11, var10, var2);
                  } else {
                     tickBlockPingOrder(var0, var1, var11, var10, var2);
                  }
               }
            }
         }
      }
   }

   private static void tickEntityPingOrder(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaPingHelper.PingOrder var3, long var4) {
      class_1297 var6 = var3.entityUuid != null ? var1.method_14190(var3.entityUuid) : null;
      if (var6 != null && var6.method_5805()) {
         double var7 = var0.method_5858(var6);
         if ("attack".equals(var3.actionId)) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            var0.method_5728(false);
            double var24 = 2.3 + var6.method_17681() * 0.45;
            double var26 = Math.max(1.85, var24 - 0.35);
            double var27 = var24 + 0.45;
            double var15 = Math.abs(var0.method_23318() - var6.method_23318());
            double var17 = Math.max(2.3, var6.method_17682() + 1.0);
            if (var7 <= 25.0) {
               BoryaCombatHelper.turnSmoothlyToward(var0, var6.method_33571(), 14.0F);
            }

            if (var3.attackCooldown > 0) {
               var3.attackCooldown--;
            }

            if (var7 <= var24 * var24 && var15 <= var17) {
               if (!var3.enteredMelee) {
                  var3.enteredMelee = true;
                  var3.attackCooldown = Math.max(var3.attackCooldown, 7);
               }

               if (var7 <= var26 * var26) {
                  var0.method_5942().method_6340();
               }

               if (var3.attackCooldown <= 0 && var6 instanceof class_1309 var28 && BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var28, 36.0F)) {
                  var3.attackCooldown = BoryaCombatHelper.getMeleeCooldownTicks(var0);
                  var3.untilTick = Math.max(var3.untilTick, var4 + 260L);
               }
            } else {
               if (var7 > var27 * var27) {
                  var3.enteredMelee = false;
               }

               double var19 = (var6.method_23317() - var3.lastPathX) * (var6.method_23317() - var3.lastPathX)
                  + (var6.method_23321() - var3.lastPathZ) * (var6.method_23321() - var3.lastPathZ);
               if (var0.method_5942().method_6357() || var19 >= 4.84 || var4 - var3.lastRepathTick >= 18L) {
                  var3.lastRepathTick = var4;
                  var3.lastPathX = var6.method_23317();
                  var3.lastPathZ = var6.method_23321();
                  double var21 = var7 > 25.0 ? 1.08 : 0.98;
                  var0.method_5942().method_6335(var6, var21);
               }
            }
         } else {
            if (var7 <= 20.25) {
               BoryaCombatHelper.turnSmoothlyToward(var0, var6.method_33571(), 18.0F);
            }

            if (var7 > 9.6) {
               if (var0.method_5942().method_6357() || var4 % 12L == 0L) {
                  var0.method_5942().method_6335(var6, 1.06);
               }
            } else {
               var0.stop();
               var0.method_5942().method_6340();
               if (!"fun_greet_pet".equals(var3.actionId) && !"fun_wave_villager".equals(var3.actionId)) {
                  ACTIVE_ORDERS.remove(var0.method_5667());
                  if ("shear".equals(var3.actionId) && var6 instanceof class_1472 var23 && var23.method_27072()) {
                     if (damageShearsInHandOrBag(var0)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var23.method_6636(class_3419.field_15248);
                        AddonSpeech.speakExact(var0, "Подстриг овечку! Мягкая шерсть готова!", "радость", 4, null, var23.method_33571());
                     }
                  } else if ("milk".equals(var3.actionId) && var6 instanceof class_1430 var25) {
                     if (swapEmptyBucketForMilk(var0)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var1.method_8396(null, var25.method_24515(), class_3417.field_15048, class_3419.field_15248, 0.9F, 1.0F);
                        AddonSpeech.speakExact(var0, "Надоил ведро молока! Лежит у меня в мешке!", "радость", 9, null, var25.method_33571());
                     }
                  } else if ("feed".equals(var3.actionId) && var6 instanceof class_1429 var11) {
                     if (consumeBreedingFoodFor(var0, var11)) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        var11.method_6480(var2);
                        AddonSpeech.speakExact(var0, "Покормил зверушку — довольная какая!", "радость", 4, null, var11.method_33571());
                     }
                  } else if ("pickup_item".equals(var3.actionId) && var6 instanceof class_1542 var12) {
                     class_1799 var13 = var12.method_6983().method_7972();
                     if (!var13.method_7960()) {
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        AddonBoryaState.stowOrDrop(var0, var13);
                        var12.method_31472();
                        AddonSpeech.speakExact(var0, "Подобрал и убрал в мешок!", "радость", 9, null, var2 != null ? var2.method_33571() : null);
                     }
                  }
               } else {
                  if (!var3.funStarted) {
                     var3.funStarted = true;
                     var3.funTicks = 0;
                     var3.untilTick = var4 + 50L;
                     String var9 = class_7923.field_41177.method_10221(var6.method_5864()).method_12832();
                     String var10;
                     if ("fun_wave_villager".equals(var3.actionId)) {
                        var10 = "Хеей, привет! Как торговля, изумруды ещё есть?";
                     } else if ("cat".equals(var9) || "ocelot".equals(var9)) {
                        var10 = "Мяу-привет, пушистый коллега!";
                     } else if ("wolf".equals(var9)) {
                        var10 = "Привет, пёсель! Только за мной не гоняйся, ладно?";
                     } else if ("iron_golem".equals(var9)) {
                        var10 = "Ого, какой здоровяк! Уважаю, начальник!";
                     } else {
                        var10 = "Привет, снежный! Главное не растай тут!";
                     }

                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     var0.eyes().лицоРеплики(4, 3.0F);
                     var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.01);
                     var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.55F, 1.15F);
                     AddonSpeech.speakExact(var0, var10, "радость", 4, null, var6.method_33571());
                  }

                  var3.funTicks++;
                  if ("fun_greet_pet".equals(var3.actionId)) {
                     var0.method_5660(var3.funTicks < 28);
                  } else if (var3.funTicks == 12 || var3.funTicks == 24) {
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  }

                  if (var3.funTicks >= 34) {
                     var0.method_5660(false);
                     ACTIVE_ORDERS.remove(var0.method_5667());
                  }
               }
            }
         }
      } else {
         ACTIVE_ORDERS.remove(var0.method_5667());
         var0.method_5728(false);
         if ("attack".equals(var3.actionId)) {
            AddonSpeech.speakExact(var0, "Готово! Разобрался с целью!", "радость", 9, null, var2 != null ? var2.method_33571() : null);
         }
      }
   }

   private static void tickBlockPingOrder(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaPingHelper.PingOrder var3, long var4) {
      if (var3.blockPos == null) {
         ACTIVE_ORDERS.remove(var0.method_5667());
      } else {
         class_243 var6 = class_243.method_24953(var3.blockPos);
         double var7 = var0.method_23317() - var6.field_1352;
         double var9 = var0.method_23321() - var6.field_1350;
         double var11 = Math.abs(var0.method_23318() - var3.blockPos.method_10264());
         double var13 = var7 * var7 + var9 * var9;
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         boolean var15 = "fun_bed_jump".equals(var3.actionId) || "fun_slime_bounce".equals(var3.actionId);
         double var16 = var15 ? 5.76 : 11.559999999999999;
         if (var3.funStarted || !(var13 > var16) && !(var11 > 2.6) && CoreBugFixHooks.hasDirectPingBlockReach(var0, var1, var3.blockPos)) {
            var0.stop();
            var0.method_5942().method_6340();
            if (var3.actionId != null && var3.actionId.startsWith("fun_")) {
               tickFunBlockOrder(var0, var1, var2, var3, var6, var4);
            } else if ("mine_block".equals(var3.actionId)) {
               class_2680 var26 = var1.method_8320(var3.blockPos);
               if (var26.method_26215()) {
                  ACTIVE_ORDERS.remove(var0.method_5667());
               } else {
                  String var28 = class_7923.field_41175.method_10221(var26.method_26204()).method_12832();
                  if (var26.method_29291() || var28.contains("ore") || var28.contains("stone") || var28.contains("deepslate") || var28.contains("obsidian")) {
                     BoryaSmartBrain.equipPickaxeFromBag(var0);
                  }

                  BoryaSmartBrain.forceVisibleSwing(var0, var1, false);
                  var3.mineProgressTicks++;
                  int var29 = Math.max(8, Math.min(36, (int)(var26.method_26214(var1, var3.blockPos) * 7.0F) + 6));
                  int var30 = Math.min(9, var3.mineProgressTicks * 9 / var29);
                  var1.method_8517(var0.method_5628(), var3.blockPos, var30);
                  if (var3.mineProgressTicks >= var29) {
                     var1.method_8517(var0.method_5628(), var3.blockPos, -1);
                     CoreBugFixHooks.breakPingBlockWithRealTool(var1, var3.blockPos, true, var0);
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     ACTIVE_ORDERS.remove(var0.method_5667());
                     AddonSpeech.speakExact(var0, "Готово, добыл!", "радость", 9, null, var6);
                  }
               }
            } else {
               ACTIVE_ORDERS.remove(var0.method_5667());
               if ("toggle_block".equals(var3.actionId)) {
                  class_2680 var24 = var1.method_8320(var3.blockPos);
                  class_2248 var19 = var24.method_26204();
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  if (var19 instanceof class_2323 var20 && var20.method_51169().comp_1471()) {
                     boolean var32 = Boolean.TRUE.equals(var24.method_11654(class_2323.field_10945));
                     var20.method_10033(var0, var1, var24, var3.blockPos, !var32);
                     AddonSpeech.speakExact(var0, var32 ? "Закрыл дверь!" : "Открыл дверь!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof class_2533) {
                     boolean var23 = Boolean.TRUE.equals(var24.method_11654(class_2533.field_11631));
                     var1.method_8652(var3.blockPos, (class_2680)var24.method_11657(class_2533.field_11631, !var23), 10);
                     AddonSpeech.speakExact(var0, var23 ? "Закрыл люк!" : "Открыл люк!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof class_2349) {
                     boolean var31 = Boolean.TRUE.equals(var24.method_11654(class_2349.field_11026));
                     var1.method_8652(var3.blockPos, (class_2680)var24.method_11657(class_2349.field_11026, !var31), 10);
                     AddonSpeech.speakExact(var0, var31 ? "Закрыл калитку!" : "Открыл калитку!", "спокойно", 9, null, var6);
                  } else if (var19 instanceof class_2401 var21) {
                     var21.method_21846(var24, var1, var3.blockPos, var2);
                     AddonSpeech.speakExact(var0, "Щёлкнул рычагом!", "радость", 4, null, var6);
                  } else if (var19 instanceof class_2269 var22) {
                     var22.method_21845(var24, var1, var3.blockPos, var2);
                     AddonSpeech.speakExact(var0, "Нажал кнопку!", "радость", 4, null, var6);
                  }
               } else if ("stash_chest".equals(var3.actionId)) {
                  class_1263 var25 = ChestSortLogic.resolveContainer(var1, var3.blockPos);
                  if (var25 != null) {
                     int var27 = depositSurplusToChest(var0, var25);
                     BoryaSmeltHelper.rememberSortedChest(var0, var1, var3.blockPos, var25);
                     BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     if (var27 > 0) {
                        AddonSpeech.speakExact(var0, "Сложил " + var27 + " стак(а) в сундук и запомнил его!", "радость", 9, null, var6);
                     } else {
                        AddonSpeech.speakExact(var0, "Лишнего в мешке нет или сундук уже полон!", "вопрос", 8, null, var6);
                     }
                  }
               }
            }
         } else {
            if (var0.method_5942().method_6357() || var4 % 14L == 0L) {
               double var18 = var15 ? var3.blockPos.method_10264() + 1.0 : var6.field_1351;
               var0.method_5942().method_6337(var6.field_1352, var18, var6.field_1350, 1.08);
            }
         }
      }
   }

   private static void tickFunBlockOrder(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaPingHelper.PingOrder var3, class_243 var4, long var5) {
      if (!var3.funStarted) {
         var3.funStarted = true;
         var3.funTicks = 0;
         var3.untilTick = var5 + 80L;
      }

      var3.funTicks++;
      switch (var3.actionId) {
         case "fun_bed_jump":
            if (var3.funTicks == 1) {
               var0.method_5814(var3.blockPos.method_10263() + 0.5, var3.blockPos.method_10264() + 0.65, var3.blockPos.method_10260() + 0.5);
               var0.eyes().лицоРеплики(9, 3.5F);
               AddonSpeech.speakExact(var0, "Уиии!! Пружинит как настоящий батут!!", "радость", 9, null, var2 != null ? var2.method_33571() : var4);
            }

            if (var3.funTicks == 2 || var3.funTicks == 16 || var3.funTicks == 30 || var3.funTicks == 44) {
               var0.method_18800(0.0, 0.46, 0.0);
               var0.field_6037 = true;
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.method_14199(class_2398.field_11207, var0.method_23317(), var0.method_23318() + 0.3, var0.method_23321(), 4, 0.25, 0.1, 0.25, 0.02);
            }

            if (var3.funTicks >= 56) {
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_slime_bounce":
            if (var3.funTicks == 1) {
               var0.method_5814(var3.blockPos.method_10263() + 0.5, var3.blockPos.method_10264() + 1.05, var3.blockPos.method_10260() + 0.5);
               var0.eyes().лицоРеплики(9, 3.5F);
               AddonSpeech.speakExact(var0, "Боинг-боинг!! Липко, но улётно!!", "радость", 9, null, var2 != null ? var2.method_33571() : var4);
            }

            if (var3.funTicks == 2 || var3.funTicks == 18 || var3.funTicks == 34) {
               var0.method_18800(0.0, 0.58, 0.0);
               var0.field_6037 = true;
               var1.method_8396(null, var3.blockPos, class_3417.field_14560, class_3419.field_15245, 0.8F, 1.15F);
               var1.method_14199(class_2398.field_11246, var0.method_23317(), var0.method_23318() + 0.2, var0.method_23321(), 5, 0.25, 0.1, 0.25, 0.02);
            }

            if (var3.funTicks >= 50) {
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_ring_bell":
            if (var3.funTicks == 1 || var3.funTicks == 14) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.method_8396(null, var3.blockPos, class_3417.field_17265, class_3419.field_15245, 1.3F, var3.funTicks == 1 ? 1.0F : 1.08F);
               var1.method_14199(class_2398.field_11224, var4.field_1352, var4.field_1351 + 0.4, var4.field_1350, 6, 0.25, 0.25, 0.25, 0.02);
            }

            if (var3.funTicks == 15) {
               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "ДИНЬ-ДОН!! Аж уши зазвенели — но классно!", "радость", 6, null, var4);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_play_note":
            if (var3.funTicks == 1 || var3.funTicks == 9 || var3.funTicks == 17) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               float var9 = var3.funTicks == 1 ? 0.89F : (var3.funTicks == 9 ? 1.06F : 1.26F);
               var1.method_8396(null, var3.blockPos, (class_3414)class_3417.field_15114.comp_349(), class_3419.field_15247, 1.0F, var9);
               var1.method_14199(class_2398.field_11224, var4.field_1352, var4.field_1351 + 0.8, var4.field_1350, 4, 0.2, 0.15, 0.2, 0.02);
            }

            if (var3.funTicks == 22) {
               var0.eyes().лицоРеплики(4, 3.0F);
               AddonSpeech.speakExact(var0, "Динь-динь-динь! Я почти композитор!", "радость", 4, null, var4);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_dance":
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(9, 3.8F);
               AddonSpeech.speakExact(var0, "О, танцуем!! *пританцовывает* Давай со мной!", "радость", 9, null, var2 != null ? var2.method_33571() : var4);
            }

            var0.method_5660(var3.funTicks / 6 % 2 == 0);
            if (var3.funTicks == 12 || var3.funTicks == 30 || var3.funTicks == 48) {
               if (var0.method_24828()) {
                  var0.method_18800(0.0, 0.36, 0.0);
                  var0.field_6037 = true;
               }

               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.3, var0.method_23321(), 3, 0.25, 0.2, 0.25, 0.02);
            }

            if (var3.funTicks >= 58) {
               var0.method_5660(false);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_warm_paws":
            var0.method_5660(true);
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(4, 4.0F);
               var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.65F, 1.05F);
               var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.1, var0.method_23321(), 3, 0.25, 0.2, 0.25, 0.01);
               AddonSpeech.speakExact(var0, "Мрр... так тепло лапкам у огня... минутку погреюсь!", "спокойно", 4, null, var4);
            }

            if (var3.funTicks == 30) {
               var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.55F, 1.0F);
            }

            if (var3.funTicks >= 56) {
               var0.method_5660(false);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_sniff_cake":
            var0.method_5660(var3.funTicks < 24);
            if (var3.funTicks == 1) {
               var0.eyes().лицоРеплики(9, 3.5F);
               var1.method_14199(class_2398.field_11201, var4.field_1352, var4.field_1351 + 0.5, var4.field_1350, 4, 0.2, 0.15, 0.2, 0.01);
               AddonSpeech.speakExact(var0, "Ммм, ягодками пахнет!! Можно я хоть краешек?.. ладно, просто полюбуюсь!", "радость", 9, null, var4);
            }

            if (var3.funTicks == 26 && var0.method_24828()) {
               var0.method_18800(0.0, 0.34, 0.0);
               var0.field_6037 = true;
            }

            if (var3.funTicks >= 38) {
               var0.method_5660(false);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_chime_amethyst":
            if (var3.funTicks == 1 || var3.funTicks == 12) {
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var1.method_8396(null, var3.blockPos, class_3417.field_26980, class_3419.field_15245, 1.0F, var3.funTicks == 1 ? 1.0F : 1.25F);
               var1.method_14199(class_2398.field_11207, var4.field_1352, var4.field_1351 + 0.5, var4.field_1350, 6, 0.25, 0.25, 0.25, 0.02);
            }

            if (var3.funTicks == 16) {
               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "Дзинь-дзинь... обожаю этот хрустальный звон!", "радость", 6, null, var4);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         case "fun_pumpkin_face":
            if (var3.funTicks == 1) {
               var0.method_5660(true);
               var0.eyes().лицоРеплики(7, 2.0F);
            }

            if (var3.funTicks == 16) {
               var0.method_5660(false);
               if (var0.method_24828()) {
                  var0.method_18800(0.0, 0.38, 0.0);
                  var0.field_6037 = true;
               }

               var0.eyes().лицоРеплики(6, 3.0F);
               AddonSpeech.speakExact(var0, "Бу!! Кто из нас страшнее — я или тыква?!", "радость", 6, null, var4);
            }

            if (var3.funTicks >= 34) {
               var0.method_5660(false);
               ACTIVE_ORDERS.remove(var0.method_5667());
            }
            break;
         default:
            var0.method_5660(false);
            ACTIVE_ORDERS.remove(var0.method_5667());
      }
   }

   private static void spawnPingParticles(class_3218 var0, class_243 var1, boolean var2) {
      int var3 = var2 ? 10 : 3;
      double var4 = var2 ? 0.28 : 0.16;
      var0.method_14199(class_2398.field_11207, var1.field_1352, var1.field_1351, var1.field_1350, var3, var4, var4, var4, 0.015);
   }

   private static BoryaEntity findNearbyBorya(class_3218 var0, class_3222 var1, double var2) {
      return BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
   }

   private static boolean hasItemInHandOrBag(BoryaEntity var0, class_1792 var1) {
      if (!var0.method_6047().method_7960() && var0.method_6047().method_31574(var1)) {
         return true;
      }

      if (!var0.method_6079().method_7960() && var0.method_6079().method_31574(var1)) {
         return true;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (!var4.method_7960() && var4.method_31574(var1)) {
            return true;
         }
      }

      return false;
   }

   private static boolean damageShearsInHandOrBag(BoryaEntity var0) {
      class_1799 var1 = var0.method_6047();
      if (!var1.method_7960() && var1.method_31574(class_1802.field_8868)) {
         var1.method_7974(var1.method_7919() + 1);
         if (var1.method_7919() >= var1.method_7936()) {
            var1.method_7934(1);
         }

         return true;
      } else {
         class_1263 var2 = var0.bag();
         if (var2 == null) {
            return CoreBugFixHooks.damageShearsInOffhand(var0);
         }

         for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
            class_1799 var4 = var2.method_5438(var3);
            if (!var4.method_7960() && var4.method_31574(class_1802.field_8868)) {
               var4.method_7974(var4.method_7919() + 1);
               if (var4.method_7919() >= var4.method_7936()) {
                  var2.method_5447(var3, class_1799.field_8037);
               }

               return true;
            }
         }

         return CoreBugFixHooks.damageShearsInOffhand(var0);
      }
   }

   private static boolean swapEmptyBucketForMilk(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (!var0.method_6047().method_7960() && var0.method_6047().method_31574(class_1802.field_8550)) {
         var0.method_6047().method_7934(1);
         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8103, 1));
         return true;
      }

      if (var1 == null) {
         return CoreBugFixHooks.swapEmptyBucketInOffhand(var0);
      }

      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var1); var2++) {
         class_1799 var3 = var1.method_5438(var2);
         if (!var3.method_7960() && var3.method_31574(class_1802.field_8550)) {
            var3.method_7934(1);
            if (var3.method_7960()) {
               var1.method_5447(var2, class_1799.field_8037);
            }

            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8103, 1));
            return true;
         }
      }

      return CoreBugFixHooks.swapEmptyBucketInOffhand(var0);
   }

   private static boolean hasBreedingFoodFor(BoryaEntity var0, class_1429 var1) {
      if (!var0.method_6047().method_7960() && var1.method_6481(var0.method_6047())) {
         return true;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (!var4.method_7960() && var1.method_6481(var4)) {
            return true;
         }
      }

      return false;
   }

   private static boolean consumeBreedingFoodFor(BoryaEntity var0, class_1429 var1) {
      if (!var0.method_6047().method_7960() && var1.method_6481(var0.method_6047())) {
         var0.method_6047().method_7934(1);
         return true;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var2); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (!var4.method_7960() && var1.method_6481(var4)) {
            var4.method_7934(1);
            if (var4.method_7960()) {
               var2.method_5447(var3, class_1799.field_8037);
            }

            return true;
         }
      }

      return false;
   }

   private static int depositSurplusToChest(BoryaEntity var0, class_1263 var1) {
      return CoreBugFixHooks.safeDepositSurplusToChest(var0, var1);
   }

   private static final class PingMarker {
      int targetKind;
      UUID entityUuid;
      class_2338 blockPos;
      long untilTick;
   }

   private static final class PingOrder {
      String actionId;
      int targetKind;
      UUID entityUuid;
      class_2338 blockPos;
      UUID playerUuid;
      long startedTick;
      long untilTick;
      int mineProgressTicks;
      int attackCooldown;
      long lastRepathTick;
      double lastPathX;
      double lastPathZ;
      boolean enteredMelee;
      boolean funStarted;
      int funTicks;
   }
}
