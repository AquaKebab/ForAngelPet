package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.server.MinecraftServer;

public final class BoryaSocialChatHelper {
   private static final double MEET_RANGE_SQ = 72.25;
   private static final double KEEP_RANGE_SQ = 144.0;
   private static final long TURN_INTERVAL_TICKS = 76L;
   private static final long PAIR_COOLDOWN_MIN = 2600L;
   private static final long PAIR_COOLDOWN_EXTRA = 1600L;
   private static final long FATIGUE_REST_MIN = 7200L;
   private static final long FATIGUE_REST_EXTRA = 3600L;
   private static final int NORMAL_SCRIPT_COUNT = 34;
   private static final Random RNG = new Random();
   private static final Map<String, BoryaSocialChatHelper.ConvoSession> ACTIVE_CONVOS = new ConcurrentHashMap<>();
   private static final Map<String, Long> PAIR_NEXT_ALLOWED = new ConcurrentHashMap<>();
   private static final Map<String, List<Integer>> PAIR_SHUFFLE_BAG = new ConcurrentHashMap<>();
   private static final Map<String, Integer> PAIR_CHAT_STREAK = new ConcurrentHashMap<>();
   private static final Set<String> PAIR_EXHAUSTED = ConcurrentHashMap.newKeySet();
   private static final Set<String> PAIR_GRUDGE = ConcurrentHashMap.newKeySet();
   private static final Set<String> SESSION_MET_FALLBACK = ConcurrentHashMap.newKeySet();
   private static final List<BoryaSocialChatHelper.OneOffReply> PENDING_ONE_OFFS = Collections.synchronizedList(new ArrayList<>());

   private BoryaSocialChatHelper() {
   }

   public static void clearAll() {
      ACTIVE_CONVOS.clear();
      PAIR_NEXT_ALLOWED.clear();
      PAIR_SHUFFLE_BAG.clear();
      PAIR_CHAT_STREAK.clear();
      PAIR_EXHAUSTED.clear();
      PAIR_GRUDGE.clear();
      SESSION_MET_FALLBACK.clear();
      PENDING_ONE_OFFS.clear();
   }

   public static boolean isPairInGrudge(UUID var0, UUID var1) {
      return var0 != null && var1 != null ? PAIR_GRUDGE.contains(makePairKey(var0, var1)) : false;
   }

   public static void scheduleOneOffReply(class_3218 var0, UUID var1, UUID var2, String var3, String var4, int var5, int var6, boolean var7, long var8) {
      if (var0 != null && var1 != null && var3 != null && !var3.isBlank()) {
         PENDING_ONE_OFFS.add(new BoryaSocialChatHelper.OneOffReply(var0, var1, var2, var3, var4, var5, var6, var7, var8));
      }
   }

   public static boolean isInConversation(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      UUID var1 = var0.method_5667();

      for (BoryaSocialChatHelper.ConvoSession var3 : ACTIVE_CONVOS.values()) {
         if (var1.equals(var3.boryaA) || var1.equals(var3.boryaB)) {
            return true;
         }
      }

      return false;
   }

   public static void cancelForBorya(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         ACTIVE_CONVOS.values().removeIf(var1x -> var1.equals(var1x.boryaA) || var1.equals(var1x.boryaB));
      }
   }

   public static boolean isPromptTalkCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.contains("поболтайте")
            || var0.contains("поговорите")
            || var0.contains("познакомьтесь")
            || var0.contains("боря поговори с")
            || var0.contains("пообщайтесь")
         : false;
   }

   public static boolean tryTriggerPairChatNow(class_3218 var0, class_3222 var1) {
      if (var0 != null && var1 != null) {
         List var2 = var0.method_8390(BoryaEntity.class, var1.method_5829().method_1014(18.0), var0x -> isAvailableForChat(var0x, false));
         if (var2.size() < 2) {
            return false;
         }

         BoryaEntity var3 = (BoryaEntity)var2.get(0);
         BoryaEntity var4 = (BoryaEntity)var2.get(1);
         String var5 = makePairKey(var3.method_5667(), var4.method_5667());
         ACTIVE_CONVOS.remove(var5);
         startConversation(var0.method_8503(), var0, var3, var4, var0.method_8510(), true);
         return true;
      } else {
         return false;
      }
   }

   public static void onServerTick(MinecraftServer var0, long var1) {
      if (var0 != null) {
         if (!PENDING_ONE_OFFS.isEmpty()) {
            synchronized (PENDING_ONE_OFFS) {
               Iterator var4 = PENDING_ONE_OFFS.iterator();

               while (var4.hasNext()) {
                  BoryaSocialChatHelper.OneOffReply var5 = (BoryaSocialChatHelper.OneOffReply)var4.next();
                  if (var1 >= var5.runAtTick()) {
                     var4.remove();
                     if (var5.level().method_14190(var5.speakerUuid()) instanceof BoryaEntity var7 && var7.method_5805() && !var7.погиб() && !var7.вОбмороке()) {
                        class_1297 var8 = var5.listenerUuid() != null ? var5.level().method_14190(var5.listenerUuid()) : null;
                        class_243 var9 = var8 != null ? var8.method_33571() : var7.method_33571();
                        if (var8 != null) {
                           PortalAndDimensionHelper.facePointSmoothly(var7, var9);
                        }

                        if (var5.emoteId() > 0) {
                           BoryaReactionAnimHelper.playEmote(var7, var5.level(), var5.emoteId(), 48);
                        }

                        if (var5.hearts()) {
                           var5.level()
                              .method_14199(
                                 class_2398.field_11201, var7.method_23317(), var7.method_23318() + 1.45, var7.method_23321(), 5, 0.35, 0.2, 0.35, 0.02
                              );
                        }

                        var5.level()
                           .method_8396(
                              null,
                              var7.method_24515(),
                              var5.hearts() ? class_3417.field_14589 : class_3417.field_15051,
                              class_3419.field_15254,
                              0.55F,
                              1.04F + RNG.nextFloat() * 0.14F
                           );
                        if (var8 instanceof BoryaEntity var10 && var10.bubble() != null) {
                           try {
                              var10.bubble().замолчать();
                           } catch (Throwable var20) {
                           }
                        }

                        AddonSpeech.speakExact(var7, var5.text(), var5.mood(), var5.eyeTrick(), null, var9);
                     }
                  }
               }
            }
         }

         if (!ACTIVE_CONVOS.isEmpty()) {
            Iterator var22 = ACTIVE_CONVOS.entrySet().iterator();

            while (var22.hasNext()) {
               BoryaSocialChatHelper.ConvoSession var24 = (BoryaSocialChatHelper.ConvoSession)((Entry)var22.next()).getValue();
               class_1297 var26 = var24.level.method_14190(var24.boryaA);
               class_1297 var28 = var24.level.method_14190(var24.boryaB);
               if (var26 instanceof BoryaEntity var30
                  && var28 instanceof BoryaEntity var33
                  && isAvailableForChat(var30, true)
                  && isAvailableForChat(var33, true)
                  && !(var30.method_5858(var33) > 144.0)) {
                  if (var1 % 10L == 0L && var24.nextTurnIndex < var24.turns.size()) {
                     double var36 = var30.method_5858(var33);
                     if (var36 > 0.04 && var36 < 4.41 && var33.method_24828() && !var33.method_5765()) {
                        class_243 var11 = var33.method_19538().method_1020(var30.method_19538());
                        double var12 = Math.hypot(var11.field_1352, var11.field_1350);
                        if (var12 > 0.05) {
                           double var10001 = var11.field_1352 / var12 * 0.14;
                           double var10003 = var11.field_1350 / var12;
                           var33.method_18800(var10001, var33.method_18798().field_1351, var10003 * 0.14);
                           var33.field_6037 = true;
                        }
                     }

                     PortalAndDimensionHelper.facePointSmoothly(var30, var33.method_33571());
                     PortalAndDimensionHelper.facePointSmoothly(var33, var30.method_33571());

                     try {
                        var30.eyes().смотреть(var33.method_33571(), true);
                        var33.eyes().смотреть(var30.method_33571(), true);
                     } catch (Throwable var19) {
                     }
                  }

                  if (var1 >= var24.nextTurnTick) {
                     if (var24.nextTurnIndex >= var24.turns.size()) {
                        if (var24.endsWithGrudge) {
                           PAIR_GRUDGE.add(var24.pairKey);
                        } else {
                           if (var24.isReconcile) {
                              PAIR_GRUDGE.remove(var24.pairKey);
                           }

                           BoryaCoopSocialHelper.awardCoopXp(var0, var24.level, var30, var33, var24.isReconcile ? 16 : 10);
                        }

                        var22.remove();
                     } else {
                        BoryaSocialChatHelper.Turn var37 = var24.turns.get(var24.nextTurnIndex++);
                        BoryaEntity var39 = var37.speakerIsA() ? var30 : var33;
                        BoryaEntity var41 = var37.speakerIsA() ? var33 : var30;
                        var39.stop();
                        var39.method_5942().method_6340();
                        if (var37.turnAwayAngry()) {
                           class_243 var43 = var39.method_19538().method_1020(var41.method_19538());
                           class_243 var13 = var39.method_33571().method_1031(var43.field_1352, 0.0, var43.field_1350);
                           PortalAndDimensionHelper.facePointSmoothly(var39, var13);

                           try {
                              var39.eyes().смотреть(var13, true);
                           } catch (Throwable var18) {
                           }

                           var24.level
                              .method_14199(
                                 class_2398.field_11231, var39.method_23317(), var39.method_23318() + 1.5, var39.method_23321(), 3, 0.25, 0.15, 0.25, 0.02
                              );
                        } else {
                           PortalAndDimensionHelper.facePointSmoothly(var39, var41.method_33571());
                           PortalAndDimensionHelper.facePointSmoothly(var41, var39.method_33571());

                           try {
                              var39.eyes().смотреть(var41.method_33571(), true);
                              var41.eyes().смотреть(var39.method_33571(), true);
                           } catch (Throwable var17) {
                           }
                        }

                        if (var37.emoteId() > 0) {
                           BoryaReactionAnimHelper.playEmote(var39, var24.level, var37.emoteId(), 48);
                        }

                        if (var37.hearts()) {
                           var24.level
                              .method_14199(
                                 class_2398.field_11201,
                                 (var30.method_23317() + var33.method_23317()) * 0.5,
                                 Math.max(var30.method_23318(), var33.method_23318()) + 1.45,
                                 (var30.method_23321() + var33.method_23321()) * 0.5,
                                 4,
                                 0.35,
                                 0.2,
                                 0.35,
                                 0.02
                              );
                        }

                        var24.level
                           .method_8396(
                              null,
                              var39.method_24515(),
                              var37.turnAwayAngry() ? class_3417.field_14938 : (var37.hearts() ? class_3417.field_14589 : class_3417.field_15051),
                              class_3419.field_15254,
                              0.5F,
                              1.0F + RNG.nextFloat() * 0.16F
                           );
                        if (var41.bubble() != null) {
                           try {
                              var41.bubble().замолчать();
                           } catch (Throwable var16) {
                           }
                        }

                        AddonSpeech.speakExact(
                           var39, var37.text(), var37.mood(), var37.eyeTrick(), null, var37.turnAwayAngry() ? var39.method_33571() : var41.method_33571()
                        );
                        long var44 = Math.max(76L, Math.min(130L, 48L + (long)(var37.text().length() * 1.15)));
                        var24.nextTurnTick = var1 + (var24.nextTurnIndex >= var24.turns.size() ? Math.max(65L, var44 - 10L) : var44);
                     }
                  }
               } else {
                  var22.remove();
               }
            }
         }

         if (var1 % 25L == 13L && CoreBugFixHooks.getLiveBoryaCount() >= 2) {
            for (class_3218 var25 : var0.method_3738()) {
               List var27 = CoreBugFixHooks.getLiveBoryasInLevel(var25);
               if (var27.size() >= 2) {
                  ArrayList var29 = new ArrayList(var27.size());

                  for (BoryaEntity var34 : var27) {
                     if (isAvailableForChat(var34, false)) {
                        var29.add(var34);
                     }
                  }

                  if (var29.size() >= 2) {
                     for (int var32 = 0; var32 < var29.size(); var32++) {
                        BoryaEntity var35 = (BoryaEntity)var29.get(var32);
                        if (!isInConversation(var35)) {
                           for (int var38 = var32 + 1; var38 < var29.size(); var38++) {
                              BoryaEntity var40 = (BoryaEntity)var29.get(var38);
                              if (!isInConversation(var40)) {
                                 double var42 = var35.method_5858(var40);
                                 String var45 = makePairKey(var35.method_5667(), var40.method_5667());
                                 if (var42 > 400.0) {
                                    PAIR_CHAT_STREAK.remove(var45);
                                 } else if (!(var42 > 72.25)
                                    && !(Math.abs(var35.method_23318() - var40.method_23318()) > 3.0)
                                    && var35.method_6057(var40)
                                    && !PAIR_EXHAUSTED.contains(var45)) {
                                    long var14 = PAIR_NEXT_ALLOWED.getOrDefault(var45, 0L);
                                    if (var1 >= var14) {
                                       startConversation(var0, var25, var35, var40, var1, false);
                                       break;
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
      }
   }

   private static boolean isAvailableForChat(BoryaEntity var0, boolean var1) {
      if (var0 == null || !var0.method_5805() || var0.method_31481() || var0.погиб() || var0.вОбмороке()) {
         return false;
      } else if (var0.method_6113() || var0.method_5765() || var0.method_5799() || var0.method_5968() != null) {
         return false;
      } else if (!var1 && !var0.method_24828()) {
         return false;
      } else if (PortalAndDimensionHelper.isEnteringPortal(var0) || BoryaPortalAndSleepHelper.isSleepActive(var0)) {
         return false;
      } else {
         return CoreBugFixHooks.isPhase8ExclusiveActive(var0) ? false : var1 || !isInConversation(var0);
      }
   }

   private static void startConversation(MinecraftServer var0, class_3218 var1, BoryaEntity var2, BoryaEntity var3, long var4, boolean var6) {
      String var7 = makePairKey(var2.method_5667(), var3.method_5667());
      int var8 = PAIR_CHAT_STREAK.getOrDefault(var7, 0) + 1;
      PAIR_CHAT_STREAK.put(var7, var8);
      long var9;
      if (var8 >= 3) {
         PAIR_CHAT_STREAK.put(var7, 0);
         var9 = 7200L + RNG.nextInt(3600);
      } else {
         var9 = 2600L + RNG.nextInt(1600);
      }

      PAIR_NEXT_ALLOWED.put(var7, var4 + var9);
      BoryaMultiplayerData var11 = BoryaMultiplayerData.get(var0);
      BoryaMultiplayerData.Profile var12 = BoryaMultiplayerHelper.getProfile(var2, var0);
      BoryaMultiplayerData.Profile var13 = BoryaMultiplayerHelper.getProfile(var3, var0);
      boolean var14 = var12 != null;
      boolean var15 = var13 != null;
      boolean var16 = var14 && var15;
      String var17 = var14 ? var12.ownerName : "хозяин";
      String var18 = var15 ? var13.ownerName : "хозяин";
      String var19 = var12 != null ? var12.personalityName() : "Смельчак";
      String var20 = var13 != null ? var13.personalityName() : "Любопытный";
      String var21 = var12 != null ? var12.foodDisplayNom() : "жареный лосось";
      String var22 = var13 != null ? var13.foodDisplayNom() : "сочный стейк";
      String var23 = var12 != null ? var12.foodDisplayGen() : "жареного лосося";
      String var24 = var13 != null ? var13.foodDisplayGen() : "сочного стейка";
      String var25 = var12 != null ? var12.hobbyName() : "рыбалку на тихом берегу";
      String var26 = var13 != null ? var13.hobbyName() : "походы в шахты за блестящей рудой";
      int var27 = BoryaMultiplayerHelper.resolveFurColor(var2, var0);
      int var28 = BoryaMultiplayerHelper.resolveFurColor(var3, var0);
      String var29 = BoryaMultiplayerHelper.getDisplayNick(var2, var0);
      String var30 = BoryaMultiplayerHelper.getDisplayNick(var3, var0);
      String var31 = BoryaMultiplayerData.FUR_COLOR_NAMES[var27].toLowerCase();
      String var32 = BoryaMultiplayerData.FUR_COLOR_NAMES[var28].toLowerCase();
      boolean var33 = var11 != null && var11.hasPairMet(var7) || SESSION_MET_FALLBACK.contains(var7);
      if (!var33) {
         if (var11 != null) {
            var11.markPairMet(var7);
         }

         SESSION_MET_FALLBACK.add(var7);
         List var41 = buildFirstMeetScript(var27 == var28, var14, var15, var17, var18, var31, var32, var29, var30);
         ACTIVE_CONVOS.put(var7, new BoryaSocialChatHelper.ConvoSession(var7, var1, var2.method_5667(), var3.method_5667(), var41, var4 + 4L, false, false));
      } else if (PAIR_GRUDGE.contains(var7)) {
         int var40 = var16 ? RNG.nextInt(3) : RNG.nextInt(2);
         List var42 = buildReconcileScript(var40, var17, var18, var21, var22, var31, var32);
         ACTIVE_CONVOS.put(var7, new BoryaSocialChatHelper.ConvoSession(var7, var1, var2.method_5667(), var3.method_5667(), var42, var4 + 4L, false, true));
      } else {
         int[] var34 = new int[]{2, 6, 10, 14, 16, 17, 18, 24, 26, 29, 32, 33};
         List var35 = PAIR_SHUFFLE_BAG.get(var7);
         if (var35 == null) {
            var35 = new ArrayList();
            if (var16) {
               for (int var43 = 0; var43 < 34; var43++) {
                  var35.add(var43);
               }
            } else {
               for (int var39 : var34) {
                  var35.add(var39);
               }
            }

            Collections.shuffle(var35, RNG);
            PAIR_SHUFFLE_BAG.put(var7, var35);
         }

         if (var35.isEmpty()) {
            if (!var6) {
               PAIR_EXHAUSTED.add(var7);
               return;
            }

            if (var16) {
               for (int var45 = 0; var45 < 34; var45++) {
                  var35.add(var45);
               }
            } else {
               for (int var51 : var34) {
                  var35.add(var51);
               }
            }

            Collections.shuffle(var35, RNG);
            PAIR_EXHAUSTED.remove(var7);
         }

         int var46 = (Integer)var35.remove(var35.size() - 1);
         boolean var48 = var46 >= 29;
         List var50 = buildScript(var46, var17, var18, var19, var20, var21, var22, var23, var24, var25, var26, var31, var32);
         ACTIVE_CONVOS.put(var7, new BoryaSocialChatHelper.ConvoSession(var7, var1, var2.method_5667(), var3.method_5667(), var50, var4 + 4L, var48, false));
      }
   }

   private static String makePairKey(UUID var0, UUID var1) {
      String var2 = var0.toString();
      String var3 = var1.toString();
      return var2.compareTo(var3) <= 0 ? var2 + "|" + var3 : var3 + "|" + var2;
   }

   private static List<BoryaSocialChatHelper.Turn> buildFirstMeetScript(
      boolean var0, boolean var1, boolean var2, String var3, String var4, String var5, String var6, String var7, String var8
   ) {
      String var9 = var2 ? "Я " + var8 + ", мой хозяин " + var4 + "!" : "Я " + var8 + ", гуляю сам по себе!";
      String var10 = var1 ? "Ничего себе, а я " + var7 + ", мой хозяин " + var3 + "!" : "Ничего себе, а я " + var7 + "!";
      if (var0) {
         return List.of(
            new BoryaSocialChatHelper.Turn(true, "СТОП! Ты кто такой?! Ты вообще-то моя точная копия, ты из зеркала вылез?!", "испуг", 6, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Эй, это ты на меня похож! " + var9, "ворчит", 15, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, var10 + " Получается мы с тобой два брата-близнеца!", "радость", 9, 6, true, false),
            new BoryaSocialChatHelper.Turn(false, "Ну надо же! Рад знакомству, " + var7 + "!", "радость", 4, 4, true, false)
         );
      }

      String var11 = var1
         ? "А я " + var7 + "! Ну вообще-то " + var5 + " это самый стильный кошачий цвет! Мой хозяин " + var3 + " так говорит!"
         : "А я " + var7 + "! Ну вообще-то " + var5 + " это самый стильный кошачий цвет на свете!";
      String var12 = var2
         ? "Ха, а " + var4 + " говорит что " + var6 + " круче всех! Ладно, будем знакомы, " + var7 + "!"
         : "Ха, а я сам считаю что " + var6 + " круче всех! Ладно, будем знакомы, " + var7 + "!";
      return List.of(
         new BoryaSocialChatHelper.Turn(true, "СТОП! Подожди, ты тоже такой кот как я?! А почему ты " + var6 + "?!", "вопрос", 6, 7, false, false),
         new BoryaSocialChatHelper.Turn(false, "Эй, а сам-то! Почему ты тогда " + var5 + "?! Кстати я " + var8 + "!", "вопрос", 8, 7, false, false),
         new BoryaSocialChatHelper.Turn(true, var11, "радость", 4, 15, false, false),
         new BoryaSocialChatHelper.Turn(false, var12, "радость", 9, 6, true, false)
      );
   }

   private static List<BoryaSocialChatHelper.Turn> buildReconcileScript(int var0, String var1, String var2, String var3, String var4, String var5, String var6) {
      return switch (var0) {
         case 0 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, ты еще обижаешься на меня? Прости, я тогда правда погорячился!", "грусть", 12, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Хмф, ну ладно! На такого же пушистого кота долго дуться невозможно!", "спокойно", 2, 15, false, false),
            new BoryaSocialChatHelper.Turn(
               true, "Ура, мир! Если хочешь, как-нибудь угощу тебя такой вкуснятиной как " + var3 + "!", "радость", 9, 6, true, false
            )
         );
         case 1 -> List.of(
            new BoryaSocialChatHelper.Turn(false, "Слушай, давай мириться? Без наших болталок тут как-то скучновато стало!", "грусть", 12, 6, false, false),
            new BoryaSocialChatHelper.Turn(
               true, "Да я уже сам хотел подойти! Твой " + var6 + " окрас на самом деле правда классный!", "радость", 4, 15, true, false
            ),
            new BoryaSocialChatHelper.Turn(false, "И твой " + var5 + " супер! Мир, дружба и вкусная рыбка!", "радость", 9, 4, true, false)
         );
         default -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Мяу, мир? " + var1 + " говорит, что друзья должны держаться вместе!", "спокойно", 2, 6, false, false),
            new BoryaSocialChatHelper.Turn(false, "Согласен! " + var2 + " тоже так считает! Забыли старую ссору, лапу жму!", "радость", 9, 4, true, false)
         );
      };
   }

   private static List<BoryaSocialChatHelper.Turn> buildScript(
      int var0,
      String var1,
      String var2,
      String var3,
      String var4,
      String var5,
      String var6,
      String var7,
      String var8,
      String var9,
      String var10,
      String var11,
      String var12
   ) {
      return switch (var0) {
         case 0 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, привет! Знакомься, мой хозяин " + var1 + ", самый крутой на сервере!", "радость", 9, 6, false, false),
            new BoryaSocialChatHelper.Turn(false, "Хехе, не спорю, но мой хозяин " + var2 + " тоже настоящая легенда!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Ладно, боевая ничья! Главное что оба нас кормят и в воду не толкают!", "радость", 9, 4, true, false)
         );
         case 1 -> List.of(
            new BoryaSocialChatHelper.Turn(
               true, "Слушай, ты что больше всего любишь покушать? Я вот без ума от такой вкуснятины как " + var5 + "!", "радость", 4, 7, false, false
            ),
            new BoryaSocialChatHelper.Turn(
               false, "Ммм, звучит аппетитно! А мне " + var2 + " иногда приносит " + var6 + ", вот где кайф!", "радость", 9, 4, false, false
            ),
            new BoryaSocialChatHelper.Turn(
               true, "Ого, надо намекнуть чтобы " + var1 + " тоже раздобыл мне кусочек " + var8 + "!", "радость", 6, 15, true, false
            )
         );
         case 2 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Я вообще по характеру " + var3 + ", больше всего обожаю " + var9 + "!", "радость", 9, 15, false, false),
            new BoryaSocialChatHelper.Turn(false, "А я " + var4 + "! Мне куда ближе " + var10 + ", там душа отдыхает!", "радость", 4, 7, false, false),
            new BoryaSocialChatHelper.Turn(true, "Круто что мы такие разные! Вместе наши хозяева точно не пропадут!", "радость", 9, 4, true, false)
         );
         case 3 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Твой хозяин " + var2 + " много булыжника тебе в мешок складывает?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ой, не говори! Иногда мешок тяжелее наковальни! А " + var1 + " как?", "ворчит", 3, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Тоже бывает, но мы же самые надежные коты-носильщики в майнкрафте!", "радость", 9, 4, true, false)
         );
         case 4 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, признавайся, ты криперов тоже терпеть не можешь?!", "злой", 15, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Еще бы! Вечно подкрадутся к " + var2 + " и шипят как чайник!", "ворчит", 11, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Если увидишь зеленую бочку рядом с " + var1 + ", свисти, вместе их разгоним!", "радость", 10, 4, true, false)
         );
         case 5 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Тебя " + var2 + " часто за ушком гладит?", "вопрос", 8, 6, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ага! Как погладит, я сразу мурчу как трактор! А " + var1 + "?", "радость", 4, 4, true, false),
            new BoryaSocialChatHelper.Turn(true, "У меня от ласки аж лапки подгибаются! Хорошие у нас хозяева попались!", "радость", 9, 15, true, false)
         );
         case 6 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Слушай, ты когда-нибудь задумывался, почему мы оба Боря?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Хмм, наверное потому что это самое лучшее имя для кота на свете!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Логично! Клуб элитных Борь официально открыт!", "радость", 9, 4, true, false)
         );
         case 7 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Как же я не люблю дождь и глубокую воду, вся шерсть сразу дыбом!", "ворчит", 14, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Понимаю тебя на все сто! Я в воду ни одной лапой не полезу, даже если " + var2 + " позовет!", "ворчит", 3, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Правильно! Сухие лапки и теплая печка вот наш девиз!", "радость", 4, 4, true, false)
         );
         case 8 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Спорим, мы с " + var1 + " найдем больше алмазов чем вы?!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ха, да щас! У " + var2 + " чутье на руду ого-го, еще посмотрим кто кого!", "радость", 17, 4, false, false),
            new BoryaSocialChatHelper.Turn(true, "Договорились! Проигравший делится порцией " + var7 + "!", "радость", 9, 6, true, false)
         );
         case 9 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Тихо, не оборачивайся, кажется " + var1 + " и " + var2 + " на нас смотрят!", "вопрос", 6, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Делай серьезный вид, как будто мы обсуждаем важную стратегию выживания!", "спокойно", 3, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Точно, да-да, полностью согласен насчет добычи угля и защиты базы, коллега!", "радость", 4, 6, true, false)
         );
         case 10 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "У тебя классные ушки! Сразу видно, породистый боевой кот!", "радость", 9, 6, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ой, спасибо! У тебя тоже усы что надо, ветер чуют за километр!", "радость", 4, 4, true, false),
            new BoryaSocialChatHelper.Turn(true, "Мурр, приятно пообщаться с понимающим котом!", "радость", 9, 15, true, false)
         );
         case 11 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Ты уже катался с " + var2 + " в вагонетке или на лодке?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ага, ветер в уши свистит, скорость бешеная, аж дух захватывает!", "радость", 6, 4, false, false),
            new BoryaSocialChatHelper.Turn(true, "Надо устроить гонки на вагонетках вместе с " + var1 + ", вот будет веселуха!", "радость", 9, 6, true, false)
         );
         case 12 -> List.of(
            new BoryaSocialChatHelper.Turn(
               true, "Если мы построим одну огромную базу для " + var1 + " и " + var2 + ", там хватит места для двух печек?", "вопрос", 8, 7, false, false
            ),
            new BoryaSocialChatHelper.Turn(false, "Конечно! На одной будем жарить " + var5 + ", а на другой " + var6 + "!", "радость", 9, 4, false, false),
            new BoryaSocialChatHelper.Turn(true, "Гениальный план! Такого пира этот мир еще не видел!", "радость", 4, 15, true, false)
         );
         case 13 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, а ты в Незере уже бывал? Там жарко и гасты плюются!", "испуг", 6, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Брр, места жуткие, но рядом с " + var2 + " мне ничего не страшно!", "радость", 10, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Вот и я за " + var1 + " хоть в Незер, хоть в Энд пойду без раздумий!", "радость", 9, 4, true, false)
         );
         case 14 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Слушай, у тебя любимое дело это " + var10 + ", да?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "В точку! Я же " + var4 + ", мне это прямо по душе! А ты значит обожаешь " + var9 + "?", "радость", 4, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Да! Как будет свободная минутка, сходим туда вместе с хозяевами!", "радость", 9, 6, true, false)
         );
         case 15 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Вау, у тебя такой красивый " + var12 + " окрас шерсти! Прямо как с обложки!", "радость", 6, 6, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Ой, спасибо! А тебе твой " + var11 + " цвет тоже безумно идет, сразу издалека видно!", "радость", 4, 4, true, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Зато " + var1 + " и " + var2 + " нас теперь точно никогда не перепутают!", "радость", 9, 15, true, false)
         );
         case 16 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Слушай, а что тебе снится когда ты спишь на кровати?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Мне вечно снится целая гора такой вкуснятины как " + var6 + " и ни одного крипера вокруг!", "радость", 4, 4, false, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Мечта любого кота! Пусть сегодня нам обоим приснятся алмазы и теплая печка!", "радость", 9, 15, true, false)
         );
         case 17 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Ты замечал как смешно овечки смотрят когда подходишь к ним с пшеницей?", "радость", 4, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ахаха да! Глаза в разные стороны, а бегут быстрее любого зомби!", "радость", 9, 4, false, false),
            new BoryaSocialChatHelper.Turn(true, "Обожаю нашу ферму, там всегда так весело и уютно!", "радость", 4, 6, true, false)
         );
         case 18 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, признавайся, ты хоть раз смотрел эндермену прямо в глаза?", "вопрос", 6, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Один раз случайно глянул! Он как зашипит, у меня хвост стал как ершик!", "испуг", 16, 5, false, false),
            new BoryaSocialChatHelper.Turn(true, "Правило номер один нашего клуба: смотри эндермену строго на ботинки!", "спокойно", 3, 15, true, false)
         );
         case 19 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Твой хозяин " + var2 + " часто забывает факелы когда идете в пещеру?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Бывает! Но я же хитрый кот, у меня всегда пара факелов припрятана в мешке!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Вот это подготовка! Я тоже стараюсь всегда прикрыть " + var1 + " в темноте!", "радость", 9, 4, true, false)
         );
         case 20 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Как думаешь, если посадить нас двоих в одну лодку на синем льду, мы взлетим?", "вопрос", 6, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Главное чтобы " + var2 + " крепко держал весла, а то уши от ветра завернутся!", "радость", 9, 4, false, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Зато доберемся до любой деревни за три секунды! Надо обязательно попробовать!", "радость", 4, 6, true, false)
         );
         case 21 -> List.of(
            new BoryaSocialChatHelper.Turn(
               true, "Я иногда смотрю на закат и думаю: как же здорово, что мы с " + var1 + " встретились!", "спокойно", 2, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(false, "Прямо в сердечко сказал! Я без " + var2 + " уже и не представляю этот мир!", "радость", 4, 6, true, false),
            new BoryaSocialChatHelper.Turn(true, "Хорошо что у каждого из нас есть свой самый лучший человек!", "радость", 9, 4, true, false)
         );
         case 22 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Спорим я быстрее тебя добегу вон до того дерева?!", "радость", 17, 4, false, false),
            new BoryaSocialChatHelper.Turn(false, "Эй, у меня полный мешок руды от " + var2 + ", так нечестно!", "ворчит", 14, 7, false, false),
            new BoryaSocialChatHelper.Turn(true, "Ладно, разгрузимся в сундуки и устроим честный кошачий забег!", "радость", 9, 6, true, false)
         );
         case 23 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Слушай, ты когда слышишь гром во время грозы, под кровать не прячешься?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Неа, я просто жмусь поближе к " + var2 + " и к теплой печке!", "спокойно", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Мудро! В грозу лучше сидеть дома, слушать дождь и жевать вкусняшку!", "радость", 9, 6, true, false)
         );
         case 24 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Слышал легенду, что где-то глубоко под землей бродит огромный Хранитель?", "испуг", 16, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Тссс! Даже не произноси это вслух, а то у меня лапки дрожат!", "испуг", 15, 5, false, false),
            new BoryaSocialChatHelper.Turn(true, "Точно! Если туда пойдем, крадемся на цыпочках и даже не мурчим!", "спокойно", 3, 15, false, false)
         );
         case 25 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Эй, а ты уже умеешь сам жарить рыбу на костре?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Конечно! Сырое есть это прошлый век, горяченькая рыбка с дымком в сто раз вкуснее!", "радость", 9, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(
               true, "Золотые слова, шеф-повар! Как-нибудь устроим общий пикник для " + var1 + " и " + var2 + "!", "радость", 4, 4, true, false
            )
         );
         case 26 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Ты заметил, какие у нас с тобой классные светящиеся глаза в темноте?", "радость", 4, 6, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ага! Зомби в пещере издалека видят наши желтые фонарики и сразу пугаются!", "радость", 9, 4, false, false),
            new BoryaSocialChatHelper.Turn(
               true, "Особенно когда мы оба рядом: " + var11 + " и " + var12 + " коты, настоящая гроза мобов!", "радость", 10, 15, true, false
            )
         );
         case 27 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Как думаешь, дракон Края реально боится котов или это просто слухи?", "вопрос", 8, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "После того как мы с " + var2 + " туда заглянем, точно начнет бояться!", "радость", 10, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Вот это боевой настрой! Вчетвером с " + var1 + " мы любого босса одолеем!", "радость", 9, 4, true, false)
         );
         case 28 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Мяу! Здорово, когда в мире есть еще один Боря, с кем можно поболтать!", "радость", 9, 6, true, false),
            new BoryaSocialChatHelper.Turn(false, "Согласен на все сто! Передавай привет " + var1 + ", вы отличная команда!", "радость", 4, 15, true, false),
            new BoryaSocialChatHelper.Turn(true, "И ты передавай привет " + var2 + "! Еще поболтаем, дружище!", "радость", 9, 4, true, false)
         );
         case 29 -> List.of(
            new BoryaSocialChatHelper.Turn(
               true, "Слушай, честно говоря " + var11 + " цвет выглядит куда благороднее, чем " + var12 + "!", "радость", 3, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(false, "ЧТО?! Обидно вообще-то! Мой " + var12 + " окрас между прочим идеальный!", "ворчит", 13, 7, false, false),
            new BoryaSocialChatHelper.Turn(true, "Ну я же просто сказал как есть, чего ты сразу фыркаешь?", "вопрос", 8, 0, false, false),
            new BoryaSocialChatHelper.Turn(false, "Хмф! Все, я на тебя обиделся! Отвернусь и не буду с тобой разговаривать!", "ворчит", 13, 0, false, true)
         );
         case 30 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "Признавайся, это ты вчера стащил кусочек " + var7 + " из общего сундука?!", "злой", 11, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Эй! Я чужое никогда не трогаю! Как ты вообще мог про меня такое подумать?!", "ворчит", 13, 5, false, false),
            new BoryaSocialChatHelper.Turn(true, "А усы у тебя тогда почему блестят?!", "ворчит", 3, 0, false, false),
            new BoryaSocialChatHelper.Turn(false, "Вот так значит, да?! Все, иди к своему " + var1 + ", я обиделся!", "ворчит", 14, 0, false, true)
         );
         case 31 -> List.of(
            new BoryaSocialChatHelper.Turn(false, "Мой хозяин " + var2 + " по-любому строит дома красивее чем " + var1 + "!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Эй, не смей так говорить про " + var1 + "! У нас самый уютный дом во всем мире!", "злой", 11, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ха, ну-ну, коробки из булыжника тоже кому-то нравятся!", "радость", 3, 0, false, false),
            new BoryaSocialChatHelper.Turn(true, "Фыр! Все, ты меня реально обидел! Не подходи ко мне пока не извинишься!", "ворчит", 13, 0, false, true)
         );
         case 32 -> List.of(
            new BoryaSocialChatHelper.Turn(true, "А ты чего на рыбалке вечно на одном месте сидишь и ничего не ловишь?", "вопрос", 3, 7, false, false),
            new BoryaSocialChatHelper.Turn(
               false, "Я не просто сижу, я стратегию продумываю! И вообще у меня улов не хуже твоего!", "ворчит", 14, 15, false, false
            ),
            new BoryaSocialChatHelper.Turn(true, "Ага, два старых ботинка и одна палка, вот это улов!", "радость", 4, 0, false, false),
            new BoryaSocialChatHelper.Turn(false, "Сам ты старый ботинок! Все, я надулся, сиди тут один!", "ворчит", 13, 0, false, true)
         );
         default -> List.of(
            new BoryaSocialChatHelper.Turn(false, "Мне кажется ты боишься криперов сильнее меня! Вчера аж подпрыгнул!", "радость", 4, 15, false, false),
            new BoryaSocialChatHelper.Turn(true, "Я не испугался, я просто делал тактический прыжок назад!", "ворчит", 14, 7, false, false),
            new BoryaSocialChatHelper.Turn(false, "Ахаха, тактический прыжок с визгом «мяу»!", "радость", 9, 0, false, false),
            new BoryaSocialChatHelper.Turn(true, "Очень смешно! Все, я обиделся и больше тебе секреты рассказывать не буду!", "ворчит", 13, 0, false, true)
         );
      };
   }

   private static final class ConvoSession {
      final String pairKey;
      final class_3218 level;
      final UUID boryaA;
      final UUID boryaB;
      final List<BoryaSocialChatHelper.Turn> turns;
      final boolean endsWithGrudge;
      final boolean isReconcile;
      int nextTurnIndex;
      long nextTurnTick;

      ConvoSession(String var1, class_3218 var2, UUID var3, UUID var4, List<BoryaSocialChatHelper.Turn> var5, long var6, boolean var8, boolean var9) {
         this.pairKey = var1;
         this.level = var2;
         this.boryaA = var3;
         this.boryaB = var4;
         this.turns = var5;
         this.endsWithGrudge = var8;
         this.isReconcile = var9;
         this.nextTurnIndex = 0;
         this.nextTurnTick = var6;
      }
   }

   private record OneOffReply(
      class_3218 level, UUID speakerUuid, UUID listenerUuid, String text, String mood, int eyeTrick, int emoteId, boolean hearts, long runAtTick
   ) {
   }

   private record Turn(boolean speakerIsA, String text, String mood, int eyeTrick, int emoteId, boolean hearts, boolean turnAwayAngry) {
   }
}
