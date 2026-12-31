package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2609;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3716;
import net.minecraft.class_3865;
import net.minecraft.class_3922;
import net.minecraft.class_3924;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.server.MinecraftServer;

public final class BoryaCoopSocialHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaCoopSocialHelper.CourierJob> COURIER_JOBS = new ConcurrentHashMap<>();
   private static final Map<String, BoryaCoopSocialHelper.GiftJob> GIFT_JOBS = new ConcurrentHashMap<>();
   private static final Map<String, BoryaCoopSocialHelper.TagGame> TAG_GAMES = new ConcurrentHashMap<>();
   private static final Map<String, Long> GIFT_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<String, Long> PLAY_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PVP_DEFEND_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> SECOND_WIND_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCoopSocialHelper.HitRecord> RECENT_BORYA_HITS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> TEAM_LOOT_COOLDOWN = new ConcurrentHashMap<>();
   private static final String[] PVP_DEFEND_LINES = new String[]{
      "Эй, %s, не трогай моего хозяина %s!! Я тут вообще-то на страже!",
      "Руки прочь от %s, а то поцарапаю, фыр-фыр!",
      "Эй! За %s я кому угодно усы накручу, даже не думай!",
      "Хмф! Тронешь %s еще раз, и я на тебя обижусь!",
      "Не обижай моего хозяина %s! Он самый лучший, я его в обиду не дам!",
      "А ну отойди от %s! У меня между прочим когти острые!",
      "Эй, %s, полегче! %s под моей пушистой охраной!",
      "Фыр-фыр! Кто разрешил толкать %s?! Я все вижу!",
      "Не смей бить %s! Лучше давай дружить, а то напугаю своим шипением!",
      "Ой-ой, %s, зря ты задел %s! Сейчас получишь мягкий кошачий тычок!",
      "Я хоть и милый кот, но за %s горой стою! Не трогай!",
      "Хей, %s! %s мой лучший друг, его обижать строго запрещено!"
   };

   private BoryaCoopSocialHelper() {
   }

   public static void clearAll() {
      for (BoryaCoopSocialHelper.CourierJob var1 : COURIER_JOBS.values()) {
         if (var1 != null && var1.parcel != null && !var1.parcel.method_7960() && var1.level != null) {
            if (var1.level.method_14190(var1.boryaUuid) instanceof BoryaEntity var3) {
               returnParcelSafely(var1.level, var3, var1);
            } else {
               returnParcelWithoutBorya(var1.level, var1);
            }
         }
      }

      COURIER_JOBS.clear();
      GIFT_JOBS.clear();
      TAG_GAMES.clear();
      GIFT_COOLDOWN.clear();
      PLAY_COOLDOWN.clear();
      PVP_DEFEND_COOLDOWN.clear();
      SECOND_WIND_COOLDOWN.clear();
      RECENT_BORYA_HITS.clear();
      TEAM_LOOT_COOLDOWN.clear();
   }

   private static void returnParcelWithoutBorya(class_3218 var0, BoryaCoopSocialHelper.CourierJob var1) {
      if (var1 != null && var1.parcel != null && !var1.parcel.method_7960() && var0 != null && var0.method_8503() != null) {
         class_1799 var2 = var1.parcel.method_7972();
         var1.parcel = class_1799.field_8037;
         class_3222 var3 = var0.method_8503().method_3760().method_14602(var1.senderUuid);
         if (var3 != null) {
            if (!var3.method_31548().method_7394(var2) && !var2.method_7960()) {
               var3.method_7328(var2, false);
            }
         } else {
            class_3222 var4 = var1.targetUuid != null ? var0.method_8503().method_3760().method_14602(var1.targetUuid) : null;
            if (var4 != null) {
               if (!var4.method_31548().method_7394(var2) && !var2.method_7960()) {
                  var4.method_7328(var2, false);
               }
            } else {
               class_2338 var5 = var0.method_43126();
               var0.method_8649(new class_1542(var0, var5.method_10263() + 0.5, var5.method_10264() + 0.5, var5.method_10260() + 0.5, var2));
            }
         }
      }
   }

   public static boolean isCoopActivityActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      UUID var1 = var0.method_5667();
      if (COURIER_JOBS.containsKey(var1)) {
         return true;
      }

      for (BoryaCoopSocialHelper.GiftJob var3 : GIFT_JOBS.values()) {
         if (var1.equals(var3.giverUuid) || var1.equals(var3.receiverUuid)) {
            return true;
         }
      }

      for (BoryaCoopSocialHelper.TagGame var5 : TAG_GAMES.values()) {
         if (var1.equals(var5.runnerUuid) || var1.equals(var5.chaserUuid)) {
            return true;
         }
      }

      return false;
   }

   public static void cancelForBorya(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         BoryaCoopSocialHelper.CourierJob var2 = COURIER_JOBS.remove(var1);
         if (var2 != null && var2.parcel != null && !var2.parcel.method_7960() && var0.method_37908() instanceof class_3218 var3) {
            returnParcelSafely(var3, var0, var2);
         }

         GIFT_JOBS.values().removeIf(var1x -> var1.equals(var1x.giverUuid) || var1.equals(var1x.receiverUuid));
         TAG_GAMES.values().removeIf(var1x -> var1.equals(var1x.runnerUuid) || var1.equals(var1x.chaserUuid));
      }
   }

   public static void cancelPlayAndGiftForBorya(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         GIFT_JOBS.values().removeIf(var1x -> var1.equals(var1x.giverUuid) || var1.equals(var1x.receiverUuid));
         TAG_GAMES.values().removeIf(var1x -> var1.equals(var1x.runnerUuid) || var1.equals(var1x.chaserUuid));
      }
   }

   public static class_1269 handleNameTagUse(class_1657 var0, class_3218 var1, class_1268 var2, class_1297 var3) {
      if (var3 instanceof BoryaEntity var4 && var0 != null && var1 != null && !var4.погиб() && !var4.вОбмороке()) {
         class_1799 var5 = var0.method_5998(var2);
         if (!var5.method_31574(class_1802.field_8448)) {
            return class_1269.field_5811;
         }

         class_2561 var6 = (class_2561)var5.method_57824(class_9334.field_49631);
         if (var6 == null) {
            return class_1269.field_5811;
         }

         String var7 = var6.getString().trim();
         if (var7.isEmpty()) {
            return class_1269.field_5811;
         }

         if (BoryaMultiplayerHelper.isOwnedByOther(var4, var0)) {
            String var13 = BoryaMultiplayerHelper.getOwnerName(var4, var1.method_8503());
            String var14 = var13 != null ? var13 : "мой хозяин";
            BoryaReactionAnimHelper.playEmote(var4, var1, 7, 45);
            AddonSpeech.speakExact(
               var4,
               "Эй, " + var0.method_5477().getString() + ", имя мне может менять только мой хозяин " + var14 + "!",
               "ворчит",
               14,
               null,
               var0.method_33571()
            );
            return class_1269.field_5812;
         }

         BoryaMultiplayerData var8 = BoryaMultiplayerData.get(var1.method_8503());
         if (var8 != null) {
            UUID var9 = BoryaMultiplayerHelper.getOwnerUuid(var4);
            if (var9 == null && var0 instanceof class_3222 var10) {
               BoryaMultiplayerData.Profile var11 = var8.getByOwner(var10.method_5667());
               boolean var12 = var11 != null && var11.boryaUuid != null
                  || BoryaMultiplayerHelper.findOwnedBoryaAcrossServer(var1.method_8503(), var10.method_5667()) != null;
               if (!var12) {
                  BoryaMultiplayerHelper.bindEntityToOwner(var4, var10.method_5667(), var10.method_5477().getString(), var8, false);
                  var9 = var10.method_5667();
               }
            }

            if (var9 != null && var9.equals(var0.method_5667())) {
               var8.setCustomNick(var0.method_5667(), var7);
               BoryaMultiplayerHelper.applyNameplateFor(var4, var1.method_8503(), var8);
            } else {
               var4.method_5665(class_2561.method_43470(var7));
               var4.method_5880(false);
            }
         } else {
            var4.method_5665(class_2561.method_43470(var7));
            var4.method_5880(false);
         }

         if (!var0.method_31549().field_7477) {
            var5.method_7934(1);
         }

         var1.method_14199(class_2398.field_11201, var4.method_23317(), var4.method_23318() + 1.4, var4.method_23321(), 10, 0.4, 0.3, 0.4, 0.04);
         var1.method_8396(null, var4.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.9F, 1.15F);
         BoryaReactionAnimHelper.playEmote(var4, var1, 4, 65);
         AddonSpeech.speakExact(
            var4,
            "Ого, теперь меня зовут " + var7 + "! Обожаю это имя, спасибо, " + var0.method_5477().getString() + "!",
            "радость",
            9,
            null,
            var0.method_33571()
         );
         return class_1269.field_5812;
      } else {
         return class_1269.field_5811;
      }
   }

   public static void checkDiscoverCoopBranch(MinecraftServer var0) {
      if (var0 != null) {
         AddonSkillsData var1 = AddonSkillsData.get(var0);
         if (var1 != null && !var1.state(AddonBranch.COOP).discovered) {
            BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0);
            boolean var3 = var0.method_3860() || var0.method_3816() || var0.method_3760().method_14574() >= 2 || var2 != null && var2.profileCount() >= 2;
            if (var3) {
               var1.discoverBranch(var0, AddonBranch.COOP);
            }
         }
      }
   }

   public static void awardCoopXp(MinecraftServer var0, class_3218 var1, BoryaEntity var2, BoryaEntity var3, int var4) {
      if (var0 != null && var4 > 0) {
         checkDiscoverCoopBranch(var0);
         AddonSkillsData var5 = AddonSkillsData.get(var0);
         if (var5 != null && var5.state(AddonBranch.COOP).discovered) {
            var5.addXp(var0, AddonBranch.COOP, var4);
         }
      }
   }

   public static void onLivingDamaged(class_1309 var0, class_1282 var1, float var2) {
      if (var0 != null && !(var2 <= 0.0F) && var0.method_37908() instanceof class_3218 var3) {
         try {
            onLivingDamagedInternal(var0, var1, var2, var3);
         } catch (Throwable var5) {
         }
      }
   }

   private static void onLivingDamagedInternal(class_1309 var0, class_1282 var1, float var2, class_3218 var3) {
      MinecraftServer var4 = var3.method_8503();
      if (var4 != null) {
         long var5 = var3.method_8510();
         class_1297 var7 = var1 != null ? var1.method_5529() : null;
         if (var0 instanceof class_3222 var8 && var7 instanceof class_3222 var9 && !var8.method_5667().equals(var9.method_5667())) {
            BoryaEntity var27 = BoryaMultiplayerHelper.findOwnedBorya(var3, var8, 14.0);
            if (var27 != null && var27.method_5805() && !var27.погиб() && !var27.вОбмороке() && !var27.method_6113()) {
               long var30 = PVP_DEFEND_COOLDOWN.getOrDefault(var27.method_5667(), 0L);
               if (var5 >= var30) {
                  PVP_DEFEND_COOLDOWN.put(var27.method_5667(), var5 + 160L);
                  var27.method_5988().method_6226(var9, 45.0F, 45.0F);
                  var27.method_6104(class_1268.field_5808);
                  class_243 var32 = var9.method_19538().method_1020(var27.method_19538());
                  double var14 = Math.max(0.1, Math.hypot(var32.field_1352, var32.field_1350));
                  var9.method_5762(var32.field_1352 / var14 * 0.45, 0.22, var32.field_1350 / var14 * 0.45);
                  var9.field_6037 = true;
                  var3.method_8396(null, var27.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.75F, 1.15F);
                  var3.method_14199(class_2398.field_11231, var27.method_23317(), var27.method_23318() + 1.45, var27.method_23321(), 4, 0.3, 0.2, 0.3, 0.02);
                  BoryaReactionAnimHelper.playEmote(var27, var3, 15, 45);
                  String var16 = PVP_DEFEND_LINES[RNG.nextInt(PVP_DEFEND_LINES.length)];
                  String var17 = var8.method_5477().getString();
                  String var18 = var9.method_5477().getString();
                  String var19 = var16.contains("%s") ? formatDefenseLine(var16, var18, var17) : var16;
                  AddonSpeech.speakExact(var27, var19, "злой", 11, null, var9.method_33571());
               }
            }
         } else if (CoreBugFixHooks.canBoryaFight() && var0 instanceof BoryaEntity var20 && var7 instanceof class_1309 var23 && var23 instanceof class_1569) {
            for (BoryaEntity var29 : var3.method_8390(
               BoryaEntity.class,
               var20.method_5829().method_1014(16.0),
               var1x -> CombatArbiter.availableBackup(
                  var1x != null
                     && var1x != var20
                     && var1x.method_5805()
                     && !var1x.погиб()
                     && !var1x.вОбмороке()
                     && !var1x.method_6113()
                     && var1x.method_5968() == null,
                  var1x
               )
            )) {
               if (!BoryaSocialChatHelper.isPairInGrudge(var20.method_5667(), var29.method_5667())) {
                  CombatArbiter.propose(var29, var23);
                  if (AddonSkillsData.has(AddonSkill.COOP_GUARD_BUDDY)) {
                     var29.method_6092(new class_1293(class_1294.field_5904, 100, 0, false, true));
                     var29.method_6092(new class_1293(class_1294.field_5907, 100, 0, false, true));
                  }

                  String var31 = BoryaMultiplayerHelper.getDisplayNick(var20, var4);
                  BoryaReactionAnimHelper.playEmote(var29, var3, 15, 45);
                  AddonSpeech.speakExact(var29, "Держись, " + var31 + ", я бегу на подмогу! Наших не трогать!", "злой", 10, null, var23.method_33571());
                  awardCoopXp(var4, var3, var20, var29, 12);
                  break;
               }
            }
         } else if (var0 instanceof class_1569 && var7 instanceof BoryaEntity var22) {
            if (var0.method_5805() && !(var0.method_6032() <= 0.01F)) {
               if (RECENT_BORYA_HITS.size() > 256) {
                  RECENT_BORYA_HITS.entrySet().removeIf(var2x -> var5 - var2x.getValue().tick > 200L);
               }

               BoryaCoopSocialHelper.HitRecord var25 = RECENT_BORYA_HITS.put(var0.method_5667(), new BoryaCoopSocialHelper.HitRecord(var22.method_5667(), var5));
               if (var25 != null && !var25.boryaUuid.equals(var22.method_5667()) && var5 - var25.tick <= 80L) {
                  awardCoopXp(var4, var3, var22, null, 14);
                  if (var0.method_5805() && var0.method_6032() > 0.5F && AddonSkillsData.has(AddonSkill.COOP_COMBO_CRIT)) {
                     float var10 = Math.max(2.0F, var2 * 0.4F);
                     var0.method_6033(Math.max(0.5F, var0.method_6032() - var10));
                     var3.method_14199(class_2398.field_11205, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 14, 0.45, 0.45, 0.45, 0.15);
                     var3.method_8396(null, var0.method_24515(), class_3417.field_15016, class_3419.field_15248, 0.9F, 1.25F);
                     String var12 = var3.method_14190(var25.boryaUuid) instanceof BoryaEntity var13
                        ? BoryaMultiplayerHelper.getDisplayNick(var13, var4)
                        : "братишка";
                     AddonSpeech.speakExact(var22, "КОМБО!! Отличный двойной удар, " + var12 + "!", "радость", 9, null, var0.method_33571());
                  }
               }
            } else {
               RECENT_BORYA_HITS.remove(var0.method_5667());
            }
         } else {
            if (var0 instanceof class_3222 var21
               && var21.method_5805()
               && var21.method_6032() <= var21.method_6063() * 0.3F
               && AddonSkillsData.has(AddonSkill.COOP_SECOND_WIND)) {
               long var24 = SECOND_WIND_COOLDOWN.getOrDefault(var21.method_5667(), 0L);
               if (var5 >= var24) {
                  List var11 = var3.method_8390(
                     BoryaEntity.class,
                     var21.method_5829().method_1014(14.0),
                     var0x -> var0x != null && var0x.method_5805() && !var0x.погиб() && !var0x.вОбмороке()
                  );
                  if (var11.size() >= 2) {
                     SECOND_WIND_COOLDOWN.put(var21.method_5667(), var5 + 1800L);
                     var21.method_6092(new class_1293(class_1294.field_5924, 120, 1, false, true));
                     var21.method_6092(new class_1293(class_1294.field_5907, 120, 0, false, true));
                     var3.method_14199(class_2398.field_11201, var21.method_23317(), var21.method_23318() + 1.2, var21.method_23321(), 10, 0.5, 0.4, 0.5, 0.04);
                     var3.method_8396(null, var21.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.95F, 1.12F);
                     AddonSpeech.speakExact(
                        (BoryaEntity)var11.get(0),
                        "Держись, " + var21.method_5477().getString() + "! Наш кошачий отряд делится вторым дыханием!",
                        "радость",
                        10,
                        null,
                        var21.method_33571()
                     );
                  }
               }
            }
         }
      }
   }

   private static String formatDefenseLine(String var0, String var1, String var2) {
      int var3 = 0;
      int var4 = 0;

      while ((var4 = var0.indexOf("%s", var4)) >= 0) {
         var3++;
         var4 += 2;
      }

      return var3 >= 2 ? String.format(var0, var1, var2) : String.format(var0, var2);
   }

   public static boolean isCoopChatCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.startsWith("отнеси ")
            || var0.startsWith("передай ")
            || var0.contains("поиграйте")
            || var0.contains("играйте в салки")
            || var0.contains("уровень команды")
            || var0.contains("дружба борь")
            || var0.contains("навыки мультиплеера")
            || var0.contains("прокачка команды")
         : false;
   }

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         MinecraftServer var3 = var0.method_8503();
         if (var3 == null) {
            return false;
         }

         if (var2.contains("уровень команды") || var2.contains("дружба борь") || var2.contains("навыки мультиплеера") || var2.contains("прокачка команды")) {
            AddonSkillsData var11 = AddonSkillsData.get(var3);
            AddonSkillsData.BranchState var13 = var11 != null ? var11.state(AddonBranch.COOP) : null;
            BoryaEntity var14 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 24.0);
            if (var13 != null && var13.discovered) {
               var1.method_43496(
                  class_2561.method_43470(
                     "§6[Ветка Друзья]§r Уровень: §a"
                        + var13.level
                        + "/7§r | Свободных очков: §e"
                        + var13.availablePoints()
                        + "§r | Открыто навыков: §b"
                        + var13.unlocked.size()
                        + "/7§r (§7нажми K -> Друзья§r)"
                  )
               );
               if (var14 != null) {
                  BoryaReactionAnimHelper.playEmote(var14, var0, 15, 50);
                  AddonSpeech.speakExact(
                     var14, "Нажми K и открой вкладку Друзья, чтобы прокачать наши командные навыки!", "радость", 9, null, var1.method_33571()
                  );
               }

               return true;
            } else {
               var1.method_43496(class_2561.method_43470("§6[Друзья]§r Ветка откроется автоматически, когда в мир зайдут настоящие друзья по сети!"));
               if (var14 != null) {
                  AddonSpeech.speakExact(
                     var14, "Позови друзей в мир по сети, и в меню навыков (K) откроется ветка Друзья!", "радость", 4, null, var1.method_33571()
                  );
               }

               return true;
            }
         } else if (var2.contains("поиграйте") || var2.contains("играйте в салки")) {
            List var10 = var0.method_8390(BoryaEntity.class, var1.method_5829().method_1014(18.0), BoryaCoopSocialHelper::isFreeForCuteSocial);
            if (var10.size() < 2) {
               BoryaEntity var12 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 18.0);
               if (var12 != null) {
                  AddonSpeech.speakExact(var12, "Для игры в салки нужен еще один Боря рядышком!", "вопрос", 8, null, var1.method_33571());
               }

               return true;
            } else {
               startTagGame(var3, var0, (BoryaEntity)var10.get(0), (BoryaEntity)var10.get(1), var0.method_8510());
               return true;
            }
         } else if (!var2.startsWith("отнеси ") && !var2.startsWith("передай ")) {
            return false;
         } else {
            BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 24.0);
            if (var4 == null) {
               return false;
            } else if (!AddonSkillsData.has(AddonSkill.COOP_MAIL)) {
               BoryaReactionAnimHelper.playEmote(var4, var0, 7, 45);
               AddonSpeech.speakExact(
                  var4,
                  "Открой навык «Пушистая почта» во вкладке Друзья (K), и я с радостью буду носить посылки друзьям!",
                  "вопрос",
                  8,
                  null,
                  var1.method_33571()
               );
               return true;
            } else {
               class_1799 var5 = var1.method_6047();
               if (var5.method_7960()) {
                  AddonSpeech.speakExact(var4, "Возьми в руку предмет, который нужно отнести другу, и напиши снова!", "вопрос", 8, null, var1.method_33571());
                  return true;
               } else {
                  String[] var6 = var2.split(" ");
                  String var7 = var6.length >= 2 ? var6[1] : "";
                  class_3222 var8 = findTargetPlayer(var3, var0, var1, var7);
                  if (var8 == null) {
                     AddonSpeech.speakExact(
                        var4, "Не вижу игрока «" + var7 + "» рядом в этом мире! Он должен быть в пределах 90 блоков!", "грусть", 12, null, var1.method_33571()
                     );
                     return true;
                  } else if (COURIER_JOBS.containsKey(var4.method_5667())) {
                     AddonSpeech.speakExact(var4, "Я уже бегу с другой посылкой, подожди секундочку!", "вопрос", 8, null, var1.method_33571());
                     return true;
                  } else {
                     class_1799 var9 = var5.method_7972();
                     var1.method_6122(class_1268.field_5808, class_1799.field_8037);
                     CoreBugFixHooks.cancelAllPhase8Tasks(var4);
                     BoryaFollowHelper.onClearedStayMode(var4);
                     COURIER_JOBS.put(
                        var4.method_5667(),
                        new BoryaCoopSocialHelper.CourierJob(
                           var0,
                           var4.method_5667(),
                           var1.method_5667(),
                           var1.method_5477().getString(),
                           var8.method_5667(),
                           var8.method_5477().getString(),
                           var9,
                           var0.method_8510()
                        )
                     );
                     BoryaReactionAnimHelper.playEmote(var4, var0, 15, 50);
                     AddonSpeech.speakExact(
                        var4, "Принял посылку! Бегу бегом относить для " + var8.method_5477().getString() + "!", "радость", 9, null, var8.method_33571()
                     );
                     return true;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private static class_3222 findTargetPlayer(MinecraftServer var0, class_3218 var1, class_3222 var2, String var3) {
      if (var3 != null && !var3.isBlank()) {
         String var4 = var3.toLowerCase(Locale.ROOT);

         for (class_3222 var6 : var1.method_18456()) {
            if (var6 != null && var6.method_5805() && !var6.method_5667().equals(var2.method_5667()) && !(var6.method_5858(var2) > 8100.0)) {
               String var7 = var6.method_5477().getString().toLowerCase(Locale.ROOT);
               if (var7.equals(var4) || var7.startsWith(var4)) {
                  return var6;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void onServerTick(MinecraftServer var0, long var1) {
      if (var0 != null) {
         if (var1 % 100L == 0L) {
            checkDiscoverCoopBranch(var0);
         }

         tickCourierJobs(var0, var1);
         tickGiftJobs(var0, var1);
         tickTagGames(var0, var1);
         if (var1 % 40L == 17L && CoreBugFixHooks.getLiveBoryaCount() >= 2) {
            scanForGiftOrPlay(var0, var1);
            tickCoopPerks(var0, var1);
         }
      }
   }

   private static void tickCourierJobs(MinecraftServer var0, long var1) {
      if (!COURIER_JOBS.isEmpty()) {
         Iterator var3 = COURIER_JOBS.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.CourierJob var4 = (BoryaCoopSocialHelper.CourierJob)((Entry)var3.next()).getValue();
            class_1297 var5 = var4.level.method_14190(var4.boryaUuid);
            if (var5 instanceof BoryaEntity var6 && var6.method_5805() && !var6.погиб() && !var6.вОбмороке()) {
               if (!var4.returning) {
                  class_3222 var12 = var0.method_3760().method_14602(var4.targetUuid);
                  if (var12 != null && var12.method_5805() && var12.method_37908() == var4.level && var1 <= var4.expireTick) {
                     double var8 = var6.method_5858(var12);
                     if (var8 <= 6.76) {
                        class_1799 var10 = var4.parcel.method_7972();
                        var4.parcel = class_1799.field_8037;
                        if (!var12.method_31548().method_7394(var10) && !var10.method_7960()) {
                           var12.method_7328(var10, false);
                        }

                        var6.method_6104(class_1268.field_5808);
                        var4.level.method_8396(null, var12.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.85F, 1.15F);
                        var4.level
                           .method_14199(class_2398.field_11201, var6.method_23317(), var6.method_23318() + 1.4, var6.method_23321(), 5, 0.3, 0.2, 0.3, 0.02);
                        AddonSpeech.speakExact(
                           var6, "Мяу, " + var4.targetName + "! Тебе посылка от " + var4.senderName + "!", "радость", 9, null, var12.method_33571()
                        );
                        awardCoopXp(var0, var4.level, var6, null, 15);
                        var4.returning = true;
                        var4.expireTick = var1 + 500L;
                     } else if (var1 % 6L == 0L) {
                        var6.method_5942().method_6335(var12, 1.28);
                     }
                  } else {
                     returnParcelSafely(var4.level, var6, var4);
                     AddonSpeech.speakExact(var6, "Не смог догнать " + var4.targetName + ", вернул посылку обратно!", "грусть", 12, null, var6.method_33571());
                     var3.remove();
                  }
               } else {
                  class_3222 var11 = var0.method_3760().method_14602(var4.senderUuid);
                  if (var11 == null || !var11.method_5805() || var11.method_37908() != var4.level || var1 > var4.expireTick) {
                     var3.remove();
                  } else if (var6.method_5858(var11) <= 9.0) {
                     BoryaReactionAnimHelper.playEmote(var6, var4.level, 6, 45);
                     AddonSpeech.speakExact(
                        var6, "Посылка для " + var4.targetName + " доставлена в целости и сохранности!", "радость", 4, null, var11.method_33571()
                     );
                     var3.remove();
                  } else if (var1 % 8L == 0L) {
                     var6.method_5942().method_6335(var11, 1.22);
                  }
               }
            } else {
               if (var5 instanceof BoryaEntity var7) {
                  returnParcelSafely(var4.level, var7, var4);
               } else {
                  returnParcelWithoutBorya(var4.level, var4);
               }

               var3.remove();
            }
         }
      }
   }

   private static void returnParcelSafely(class_3218 var0, BoryaEntity var1, BoryaCoopSocialHelper.CourierJob var2) {
      if (var2.parcel != null && !var2.parcel.method_7960()) {
         class_1799 var3 = var2.parcel.method_7972();
         var2.parcel = class_1799.field_8037;
         class_3222 var4 = var0.method_8503().method_3760().method_14602(var2.senderUuid);
         if (var4 == null || !var4.method_5805() || var4.method_37908() != var0 || !var4.method_31548().method_7394(var3) && !var3.method_7960()) {
            class_1263 var5 = var1.bag();
            if (var5 == null || !insertIntoContainer(var5, var3)) {
               if (!var3.method_7960()) {
                  var1.method_5775(var3);
               }
            }
         }
      }
   }

   private static void tickGiftJobs(MinecraftServer var0, long var1) {
      if (!GIFT_JOBS.isEmpty()) {
         Iterator var3 = GIFT_JOBS.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.GiftJob var4 = (BoryaCoopSocialHelper.GiftJob)((Entry)var3.next()).getValue();
            class_1297 var5 = var4.level.method_14190(var4.giverUuid);
            class_1297 var6 = var4.level.method_14190(var4.receiverUuid);
            if (!(
               var5 instanceof BoryaEntity var7
                  && var6 instanceof BoryaEntity var8
                  && var7.method_5805()
                  && var8.method_5805()
                  && !var7.погиб()
                  && !var7.вОбмороке()
                  && !var8.погиб()
                  && !var8.вОбмороке()
                  && var1 <= var4.expireTick
            )) {
               var3.remove();
            } else if (var7.method_5858(var8) <= 5.2) {
               class_1263 var9 = var7.bag();
               class_1263 var10 = var8.bag();
               if (var9 != null && var4.giverBagSlot >= 0 && var4.giverBagSlot < var9.method_5439()) {
                  class_1799 var11 = var9.method_5438(var4.giverBagSlot);
                  if (!var11.method_7960() && (var4.expectedItem == null || var11.method_31574(var4.expectedItem))) {
                     class_1799 var12 = var11.method_46651(1);
                     var11.method_7934(1);
                     var9.method_5447(var4.giverBagSlot, var11.method_7960() ? class_1799.field_8037 : var11);
                     if (var10 == null || !insertIntoContainer(var10, var12)) {
                        var8.method_5775(var12);
                     }

                     var7.stop();
                     var8.stop();
                     PortalAndDimensionHelper.facePointSmoothly(var7, var8.method_33571());
                     PortalAndDimensionHelper.facePointSmoothly(var8, var7.method_33571());
                     var7.method_6104(class_1268.field_5808);
                     var4.level
                        .method_14199(
                           class_2398.field_11201,
                           (var7.method_23317() + var8.method_23317()) * 0.5,
                           Math.max(var7.method_23318(), var8.method_23318()) + 1.45,
                           (var7.method_23321() + var8.method_23321()) * 0.5,
                           8,
                           0.4,
                           0.25,
                           0.4,
                           0.03
                        );
                     var4.level.method_8396(null, var8.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.75F, 1.12F);
                     BoryaReactionAnimHelper.playEmote(var7, var4.level, 6, 50);
                     BoryaReactionAnimHelper.playEmote(var8, var4.level, 4, 55);
                     String var13 = BoryaMultiplayerHelper.getDisplayNick(var7, var0);
                     String var14 = BoryaMultiplayerHelper.getDisplayNick(var8, var0);
                     BoryaMultiplayerData.Profile var15 = BoryaMultiplayerHelper.getProfile(var8, var0);
                     class_2960 var16 = class_7923.field_41178.method_10221(var12.method_7909());
                     boolean var17 = var15 != null && var16 != null && var16.method_12832().equals(var15.favoriteFoodId);
                     String var18 = var17
                        ? "Держи, " + var14 + "! Я приберег для тебя " + var15.foodDisplayNom() + ", знал что ты обожаешь!"
                        : "Держи подарочек, " + var14 + "! Делюсь от всей кошачьей души!";
                     AddonSpeech.speakExact(var7, var18, "радость", 9, null, var8.method_33571());
                     BoryaSocialChatHelper.scheduleOneOffReply(
                        var4.level,
                        var8.method_5667(),
                        var7.method_5667(),
                        var17 ? "ВАУ, " + var13 + "!! Моя любимая вкуснятина, ты самый лучший друг!" : "Ой, спасибо, " + var13 + "!! Так приятно, мурр!",
                        "радость",
                        4,
                        4,
                        true,
                        var1 + 64L
                     );
                     awardCoopXp(var0, var4.level, var7, var8, 18);
                  }
               }

               var3.remove();
            } else if (var1 % 6L == 0L) {
               var7.method_5942().method_6335(var8, 1.18);
            }
         }
      }
   }

   private static void startTagGame(MinecraftServer var0, class_3218 var1, BoryaEntity var2, BoryaEntity var3, long var4) {
      String var6 = makePairKey(var2.method_5667(), var3.method_5667());
      PLAY_COOLDOWN.put(var6, var4 + 6600L + RNG.nextInt(3000));
      var2.stop();
      var3.stop();
      BoryaCoopSocialHelper.TagGame var7 = new BoryaCoopSocialHelper.TagGame(var6, var1, var2.method_5667(), var3.method_5667(), var4);
      var7.runTarget = findSafeTagSpot(var1, var2, var3);
      TAG_GAMES.put(var6, var7);
      if (var7.runTarget != null) {
         var2.method_5942().method_6337(var7.runTarget.field_1352, var7.runTarget.field_1351, var7.runTarget.field_1350, 1.32);
      }

      var3.method_5942().method_6335(var2, 1.35);
      String var8 = BoryaMultiplayerHelper.getDisplayNick(var3, var0);
      BoryaReactionAnimHelper.playEmote(var2, var1, 4, 45);
      AddonSpeech.speakExact(var2, "Эй, " + var8 + ", давай в салки! Догоняй, ты водишь!", "радость", 9, null, var3.method_33571());
      BoryaSocialChatHelper.scheduleOneOffReply(
         var1, var3.method_5667(), var2.method_5667(), "Ах так?! Держись, сейчас поймаю!", "радость", 17, 15, false, var4 + 35L
      );
   }

   private static void tickTagGames(MinecraftServer var0, long var1) {
      if (!TAG_GAMES.isEmpty()) {
         Iterator var3 = TAG_GAMES.entrySet().iterator();

         while (var3.hasNext()) {
            BoryaCoopSocialHelper.TagGame var4 = (BoryaCoopSocialHelper.TagGame)((Entry)var3.next()).getValue();
            class_1297 var5 = var4.level.method_14190(var4.runnerUuid);
            class_1297 var6 = var4.level.method_14190(var4.chaserUuid);
            if (!(
               var5 instanceof BoryaEntity var7
                  && var6 instanceof BoryaEntity var8
                  && var7.method_5805()
                  && var8.method_5805()
                  && !var7.погиб()
                  && !var8.погиб()
                  && !var7.вОбмороке()
                  && !var8.вОбмороке()
                  && !var7.method_5765()
                  && !var8.method_5765()
                  && var7.method_5968() == null
                  && var8.method_5968() == null
                  && !var7.method_6113()
                  && !var8.method_6113()
            )) {
               var3.remove();
            } else if (var1 >= var4.endTick) {
               var7.stop();
               var8.stop();
               var4.level
                  .method_14199(
                     class_2398.field_11201,
                     (var7.method_23317() + var8.method_23317()) * 0.5,
                     var7.method_23318() + 1.4,
                     (var7.method_23321() + var8.method_23321()) * 0.5,
                     6,
                     0.4,
                     0.25,
                     0.4,
                     0.03
                  );
               AddonSpeech.speakExact(var7, "Фух, отлично побегали в салки! Лапки аж горят, хехе!", "радость", 4, null, var8.method_33571());
               awardCoopXp(var0, var4.level, var7, var8, 12);
               var3.remove();
            } else if (var7.method_5858(var8) <= 2.9 && var1 - var4.lastSwapTick >= 45L) {
               UUID var9 = var4.runnerUuid;
               var4.runnerUuid = var4.chaserUuid;
               var4.chaserUuid = var9;
               var4.swaps++;
               var4.lastSwapTick = var1;
               var4.nextRunPickTick = var1;
               var4.runTarget = findSafeTagSpot(var4.level, var8, var7);
               var4.level.method_8396(null, var7.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.65F, 1.25F);
               var4.level.method_14199(class_2398.field_11211, var7.method_23317(), var7.method_23318() + 1.3, var7.method_23321(), 5, 0.3, 0.3, 0.3, 0.05);
               if (var4.swaps <= 2) {
                  AddonSpeech.speakExact(var8, "Поймал! Хехе, теперь ты водишь, догоняй!", "радость", 9, null, var7.method_33571());
               }
            } else {
               if (var1 >= var4.nextRunPickTick || var4.runTarget == null || var7.method_19538().method_1025(var4.runTarget) <= 3.5) {
                  var4.runTarget = findSafeTagSpot(var4.level, var7, var8);
                  var4.nextRunPickTick = var1 + 42L;
               }

               if (var1 % 4L == 0L) {
                  if (var4.runTarget != null) {
                     var7.method_5942().method_6337(var4.runTarget.field_1352, var4.runTarget.field_1351, var4.runTarget.field_1350, 1.32);
                  }

                  var8.method_5942().method_6335(var7, 1.35);
               }
            }
         }
      }
   }

   private static class_243 findSafeTagSpot(class_3218 var0, BoryaEntity var1, BoryaEntity var2) {
      double var3 = Math.atan2(var1.method_23321() - var2.method_23321(), var1.method_23317() - var2.method_23317());

      for (int var5 = 0; var5 < 10; var5++) {
         double var6 = var5 < 5 ? (RNG.nextDouble() - 0.5) * 1.6 : RNG.nextDouble() * Math.PI * 2.0;
         double var8 = var3 + var6;
         double var10 = 5.5 + RNG.nextDouble() * 3.5;
         int var12 = (int)Math.floor(var1.method_23317() + Math.cos(var8) * var10);
         int var13 = (int)Math.floor(var1.method_23321() + Math.sin(var8) * var10);
         int var14 = var1.method_24515().method_10264();

         for (int var15 = 2; var15 >= -2; var15--) {
            class_2338 var16 = new class_2338(var12, var14 + var15, var13);
            if (var0.method_8477(var16)) {
               class_2680 var17 = var0.method_8320(var16.method_10074());
               class_2680 var18 = var0.method_8320(var16);
               class_2680 var19 = var0.method_8320(var16.method_10084());
               if (!var17.method_26220(var0, var16.method_10074()).method_1110()
                  && var0.method_8316(var16.method_10074()).method_15769()
                  && var18.method_26220(var0, var16).method_1110()
                  && var0.method_8316(var16).method_15769()
                  && var19.method_26220(var0, var16.method_10084()).method_1110()) {
                  return new class_243(var16.method_10263() + 0.5, var16.method_10264(), var16.method_10260() + 0.5);
               }
            }
         }
      }

      return var1.method_19538().method_1031(Math.cos(var3) * 5.0, 0.0, Math.sin(var3) * 5.0);
   }

   private static void scanForGiftOrPlay(MinecraftServer var0, long var1) {
      for (class_3218 var4 : var0.method_3738()) {
         List var5 = CoreBugFixHooks.getLiveBoryasInLevel(var4);
         if (var5.size() >= 2) {
            ArrayList var6 = new ArrayList(var5.size());

            for (BoryaEntity var8 : var5) {
               if (isFreeForCuteSocial(var8)) {
                  var6.add(var8);
               }
            }

            if (var6.size() >= 2) {
               for (int var14 = 0; var14 < var6.size(); var14++) {
                  BoryaEntity var15 = (BoryaEntity)var6.get(var14);

                  for (int var9 = var14 + 1; var9 < var6.size(); var9++) {
                     BoryaEntity var10 = (BoryaEntity)var6.get(var9);
                     if (!(var15.method_5858(var10) > 81.0)
                        && var15.method_24828()
                        && var10.method_24828()
                        && !(Math.abs(var15.method_23318() - var10.method_23318()) > 2.5)) {
                        String var11 = makePairKey(var15.method_5667(), var10.method_5667());
                        if (!BoryaSocialChatHelper.isPairInGrudge(var15.method_5667(), var10.method_5667())) {
                           if (AddonSkillsData.has(AddonSkill.COOP_GIFTS) && var1 >= GIFT_COOLDOWN.getOrDefault(var11, 0L) && !GIFT_JOBS.containsKey(var11)) {
                              int var12 = findGiftableSlot(var15);
                              if (var12 >= 0 && RNG.nextFloat() < 0.35F) {
                                 class_1792 var17 = var15.bag().method_5438(var12).method_7909();
                                 GIFT_COOLDOWN.put(var11, var1 + 5400L + RNG.nextInt(3000));
                                 GIFT_JOBS.put(
                                    var11, new BoryaCoopSocialHelper.GiftJob(var11, var4, var15.method_5667(), var10.method_5667(), var12, var17, var1)
                                 );
                                 return;
                              }
                           }

                           if (var1 >= PLAY_COOLDOWN.getOrDefault(var11, 0L) && !TAG_GAMES.containsKey(var11)) {
                              class_2338 var16 = findNearbyWarmFire(var4, var15.method_24515(), 6);
                              if (var16 != null && RNG.nextFloat() < 0.45F) {
                                 PLAY_COOLDOWN.put(var11, var1 + 6200L + RNG.nextInt(2800));
                                 class_243 var13 = class_243.method_24953(var16);
                                 var15.method_5942().method_6337(var13.field_1352 + 1.2, var13.field_1351, var13.field_1350, 1.05);
                                 var10.method_5942().method_6337(var13.field_1352 - 1.2, var13.field_1351, var13.field_1350, 1.05);
                                 var4.method_14199(class_2398.field_11201, var13.field_1352, var13.field_1351 + 1.2, var13.field_1350, 5, 0.4, 0.3, 0.4, 0.02);
                                 AddonSpeech.speakExact(var15, "О, давай у костра погреемся вдвоём!", "радость", 9, null, var10.method_33571());
                                 BoryaSocialChatHelper.scheduleOneOffReply(
                                    var4,
                                    var10.method_5667(),
                                    var15.method_5667(),
                                    "Ага, тепло тут, самое то после беготни!",
                                    "радость",
                                    9,
                                    15,
                                    true,
                                    var1 + 60L
                                 );
                                 awardCoopXp(var0, var4, var15, var10, 10);
                                 return;
                              }

                              if (RNG.nextFloat() < 0.28F) {
                                 startTagGame(var0, var4, var15, var10, var1);
                                 return;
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

   private static void tickCoopPerks(MinecraftServer var0, long var1) {
      boolean var3 = AddonSkillsData.has(AddonSkill.COOP_LOOT_ASSIST);
      boolean var4 = AddonSkillsData.has(AddonSkill.COOP_TEAM_AURA);
      boolean var5 = AddonSkillsData.isDiscovered(AddonBranch.COOP);
      Iterator var6 = var0.method_3738().iterator();

      while (true) {
         class_3218 var7;
         ArrayList var9;
         label173:
         while (true) {
            if (!var6.hasNext()) {
               return;
            }

            var7 = (class_3218)var6.next();
            List var8 = CoreBugFixHooks.getLiveBoryasInLevel(var7);
            if (var8.size() >= 2) {
               var9 = new ArrayList(var8.size());

               for (BoryaEntity var11 : var8) {
                  if (var11.method_5805() && !var11.погиб()) {
                     var9.add(var11);
                  }
               }

               if (var9.size() >= 2) {
                  if (var5 && var1 % 400L == 17L && var7.method_18456().size() >= 2 && ((BoryaEntity)var9.get(0)).method_5858((class_1297)var9.get(1)) <= 256.0
                     )
                   {
                     awardCoopXp(var0, var7, (BoryaEntity)var9.get(0), (BoryaEntity)var9.get(1), 4);
                  }

                  if (var3) {
                     for (BoryaEntity var22 : var9) {
                        if (isFreeForCuteSocial(var22) && var22.bag() != null && var1 >= TEAM_LOOT_COOLDOWN.getOrDefault(var22.method_5667(), 0L)) {
                           boolean var12 = false;

                           for (BoryaEntity var14 : var9) {
                              if (var14 != var22 && var14.method_5858(var22) <= 144.0) {
                                 AddonBoryaState.Data var15 = AddonBoryaState.of(var14);
                                 boolean var16 = var15 != null && var15.activeOrder != null && var15.activeOrder != AddonBoryaState.Order.NONE;
                                 if (var16 || var14.method_5968() != null || CreeperRepairHelper.isRepairing(var14)) {
                                    var12 = true;
                                    break;
                                 }
                              }
                           }

                           if (var12) {
                              List var25 = var7.method_8390(
                                 class_1542.class,
                                 var22.method_5829().method_1014(7.0),
                                 var0x -> var0x != null && var0x.method_5805() && !var0x.method_6983().method_7960() && var0x.method_6985() >= 10
                              );
                              int var27 = 0;

                              for (class_1542 var31 : var25) {
                                 class_1799 var17 = var31.method_6983().method_7972();
                                 int var18 = var17.method_7947();
                                 insertIntoContainer(var22.bag(), var17);
                                 int var19 = var18 - var17.method_7947();
                                 if (var19 > 0) {
                                    var27 += var19;
                                    if (var17.method_7960()) {
                                       var31.method_31472();
                                    } else {
                                       var31.method_6979(var17);
                                    }

                                    if (var27 >= 8) {
                                       break;
                                    }
                                 }
                              }

                              if (var27 > 0) {
                                 TEAM_LOOT_COOLDOWN.put(var22.method_5667(), var1 + 300L);
                                 var22.method_6104(class_1268.field_5808);
                                 var7.method_8396(null, var22.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.7F, 1.2F);
                                 AddonSpeech.speakExact(
                                    var22, "Ты добываешь, я собираю (" + var27 + " шт.)! Идеальная команда!", "радость", 9, null, var22.method_33571()
                                 );
                                 awardCoopXp(var0, var7, var22, null, 10);
                              }
                           }
                        }
                     }
                  }

                  if (var4 && var1 % 160L == 17L) {
                     break;
                  }
               }
            }
         }

         for (int var21 = 0; var21 < var9.size(); var21++) {
            for (int var23 = var21 + 1; var23 < var9.size(); var23++) {
               BoryaEntity var24 = (BoryaEntity)var9.get(var21);
               BoryaEntity var26 = (BoryaEntity)var9.get(var23);
               if (var24.method_5858(var26) <= 100.0) {
                  boolean var28 = findNearbyWarmFire(var7, var24.method_24515(), 7) != null;

                  for (class_3222 var32 : var7.method_18456()) {
                     if (var32.method_5858(var24) <= 144.0) {
                        if (var28) {
                           var32.method_6092(new class_1293(class_1294.field_5924, 120, 0, true, false));
                        } else {
                           var32.method_6092(new class_1293(class_1294.field_5904, 160, 0, true, false));
                        }
                     }
                  }
                  break label173;
               }
            }
         }
      }
   }

   private static boolean isFreeForCuteSocial(BoryaEntity var0) {
      if (var0 == null || !var0.method_5805() || var0.method_31481() || var0.погиб() || var0.вОбмороке()) {
         return false;
      } else if (var0.method_6113() || var0.method_5765() || var0.method_5799() || var0.method_5968() != null) {
         return false;
      } else {
         return PortalAndDimensionHelper.isEnteringPortal(var0) || BoryaPortalAndSleepHelper.isSleepActive(var0)
            ? false
            : !CoreBugFixHooks.isPhase8ExclusiveActive(var0) && !BoryaSocialChatHelper.isInConversation(var0) && !isCoopActivityActive(var0);
      }
   }

   private static int findGiftableSlot(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return -1;
      }

      int var2 = 0;
      int var3 = -1;
      int var4 = -1;

      for (int var5 = 0; var5 < var1.method_5439(); var5++) {
         class_1799 var6 = var1.method_5438(var5);
         if (!var6.method_7960()) {
            class_1792 var7 = var6.method_7909();
            if (var6.method_31573(class_3489.field_20344)) {
               var3 = var5;
            }

            if (var7 == class_1802.field_8509
               || var7 == class_1802.field_8373
               || var7 == class_1802.field_8423
               || var7 == class_1802.field_16998
               || var7 == class_1802.field_8741
               || var7 == class_1802.field_8279
               || var7 == class_1802.field_8229) {
               var2 += var6.method_7947();
               if (var4 < 0) {
                  var4 = var5;
               }
            }
         }
      }

      return var4 >= 0 && var2 >= 3 ? var4 : var3;
   }

   private static boolean insertIntoContainer(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            class_1799 var4 = var0.method_5438(var3);
            int var5 = Math.min(var4.method_7914(), var0.method_5444());
            if (!var4.method_7960() && class_1799.method_31577(var4, var1) && var4.method_7947() < var5) {
               int var6 = var5 - var4.method_7947();
               int var7 = Math.min(var6, var1.method_7947());
               var4.method_7933(var7);
               var1.method_7934(var7);
               var0.method_5447(var3, var4);
               var0.method_5431();
               if (var1.method_7960()) {
                  return true;
               }
            }
         }

         for (int var8 = 0; var8 < var2; var8++) {
            if (var0.method_5438(var8).method_7960() && var0.method_5437(var8, var1)) {
               int var9 = Math.min(var1.method_7947(), Math.min(var1.method_7914(), var0.method_5444()));
               var0.method_5447(var8, var1.method_7971(var9));
               var0.method_5431();
               if (var1.method_7960()) {
                  return true;
               }
            }
         }

         return var1.method_7960();
      } else {
         return false;
      }
   }

   private static class_2338 findNearbyWarmFire(class_3218 var0, class_2338 var1, int var2) {
      return CoreBugFixHooks.findBlockEntityNearby(
         var0,
         var1,
         var2,
         2,
         2,
         var0x -> {
            if (!(var0x instanceof class_3924) && !(var0x instanceof class_2609)) {
               return false;
            }

            class_2680 var1x = var0x.method_11010();
            return var1x.method_26204() instanceof class_3922 && Boolean.TRUE.equals(var1x.method_11654(class_3922.field_17352))
               || (var1x.method_26204() instanceof class_3865 || var1x.method_26204() instanceof class_3716)
                  && Boolean.TRUE.equals(var1x.method_11654(class_3865.field_11105));
         }
      );
   }

   private static String makePairKey(UUID var0, UUID var1) {
      String var2 = var0.toString();
      String var3 = var1.toString();
      return var2.compareTo(var3) <= 0 ? var2 + "|" + var3 : var3 + "|" + var2;
   }

   private static final class CourierJob {
      final class_3218 level;
      final UUID boryaUuid;
      final UUID senderUuid;
      final String senderName;
      final UUID targetUuid;
      final String targetName;
      class_1799 parcel;
      boolean returning;
      long startTick;
      long expireTick;

      CourierJob(class_3218 var1, UUID var2, UUID var3, String var4, UUID var5, String var6, class_1799 var7, long var8) {
         this.level = var1;
         this.boryaUuid = var2;
         this.senderUuid = var3;
         this.senderName = var4;
         this.targetUuid = var5;
         this.targetName = var6;
         this.parcel = var7;
         this.returning = false;
         this.startTick = var8;
         this.expireTick = var8 + 900L;
      }
   }

   private static final class GiftJob {
      final String pairKey;
      final class_3218 level;
      final UUID giverUuid;
      final UUID receiverUuid;
      final int giverBagSlot;
      final class_1792 expectedItem;
      long expireTick;

      GiftJob(String var1, class_3218 var2, UUID var3, UUID var4, int var5, class_1792 var6, long var7) {
         this.pairKey = var1;
         this.level = var2;
         this.giverUuid = var3;
         this.receiverUuid = var4;
         this.giverBagSlot = var5;
         this.expectedItem = var6;
         this.expireTick = var7 + 220L;
      }
   }

   private static final class HitRecord {
      final UUID boryaUuid;
      final long tick;

      HitRecord(UUID var1, long var2) {
         this.boryaUuid = var1;
         this.tick = var2;
      }
   }

   private static final class TagGame {
      final String pairKey;
      final class_3218 level;
      UUID runnerUuid;
      UUID chaserUuid;
      class_243 runTarget;
      int swaps;
      long lastSwapTick;
      long nextRunPickTick;
      long endTick;

      TagGame(String var1, class_3218 var2, UUID var3, UUID var4, long var5) {
         this.pairKey = var1;
         this.level = var2;
         this.runnerUuid = var3;
         this.chaserUuid = var4;
         this.swaps = 0;
         this.lastSwapTick = var5;
         this.nextRunPickTick = var5;
         this.endTick = var5 + 260L;
      }
   }
}
