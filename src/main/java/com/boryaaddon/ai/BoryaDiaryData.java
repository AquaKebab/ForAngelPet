package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1588;
import net.minecraft.class_1799;
import net.minecraft.class_18;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3922;
import net.minecraft.class_3924;
import net.minecraft.class_7923;
import net.minecraft.class_9290;
import net.minecraft.class_9334;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class BoryaDiaryData extends class_18 {
   private static final String DATA_NAME = "borya_diary";
   private static volatile BoryaDiaryData active;
   public static final String CH_FIRST_MEET = "first_meet";
   public static final String CH_OUR_HOME = "our_home";
   public static final String CH_FIRST_DIAMOND = "first_diamond";
   public static final String CH_MINE_TRIP = "mine_trip";
   public static final String CH_TASTY_DINNER = "tasty_dinner";
   public static final String CH_TRUE_FRIENDS = "true_friends";
   public static final String CH_FISHING_DAY = "fishing_day";
   public static final String CH_NETHER_TRIP = "nether_trip";
   public static final String CH_END_JOURNEY = "end_journey";
   public static final String CH_COMBAT_HERO = "combat_hero";
   public static final String CH_CAMPFIRE_TALES = "campfire_tales";
   public static final String CH_AMULET_GIFT = "amulet_gift";
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> CAMPFIRE_NEXT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> CAMPFIRE_STORY_IDX = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_PERIODIC_TICK = new ConcurrentHashMap<>();
   private static final String[] CAMPFIRE_TALES = new String[]{
      "У костра так тепло... Знаешь, я раньше боялся темноты, пока мы не стали выживать вдвоём.",
      "Слышишь, как дрова трещат? Вот бы прямо сейчас ещё жареного лосося на палочке — вообще сказка!",
      "Мне кажется, криперы шипят только потому, что завидуют нашему уютному лагерю.",
      "Однажды я видел, как эндермен утащил блок травы и просто стоял с ним, глядя на луну. Странные они.",
      "Когда лапы греются у огня, все царапины и усталость будто сами собой проходят. Мурр...",
      "Давай завтра проверим, нет ли поблизости пещеры с алмазами? Я чую, нам скоро повезёт!",
      "Ты заметил, что в нашем мире звёзды всегда квадратные, а всё равно красивые?",
      "Если вдруг заблудимся далеко от дома — я всё равно найду дорогу обратно. По запаху печки и рыбы!",
      "Помнишь наш первый день? Мы тогда бегали с пустыми руками, а теперь вон сколько всего пережили.",
      "Знаешь, какой лучший звук в Майнкрафте? Тихий треск костра, когда за стеной идёт дождь.",
      "Иногда я притворяюсь, что сплю у огня, но на самом деле одним ухом сторожу, чтобы никто не подкрался.",
      "Спасибо, что не бросаешь меня одного в этом огромном мире. С тобой любые приключения в радость!"
   };
   public static final List<BoryaDiaryData.ChapterDef> CHAPTERS = List.of(
      new BoryaDiaryData.ChapterDef(
         "first_meet",
         "Первая встреча",
         "minecraft:sweet_berries",
         "Встреться с Борей в новом мире.",
         "Началась наша история! Незнакомый мир и кубы вокруг, но вдвоём точно не пропадём."
      ),
      new BoryaDiaryData.ChapterDef(
         "our_home",
         "Свой уголок",
         "minecraft:oak_door",
         "Пометь общий дом для вас с Борей (R → Пометить дом или «это наш дом»).",
         "Отметили наш общий дом! Теперь всегда знаю, куда тащить вещи и где греться после походов."
      ),
      new BoryaDiaryData.ChapterDef(
         "tasty_dinner",
         "Вкусный ужин",
         "minecraft:cooked_salmon",
         "Угости Борю вкусным подарком (рыбкой, тортиком, яблоком или ягодами).",
         "Накормили меня вкуснятиной! После такого ужина хоть всю карту пешком обойду."
      ),
      new BoryaDiaryData.ChapterDef(
         "true_friends",
         "Лучшие друзья",
         "minecraft:pink_petals",
         "Погладь Борю в режиме «Коснуться» или обними его.",
         "Погладили за ушком столько раз, что уже точно понятно — мы настоящая команда."
      ),
      new BoryaDiaryData.ChapterDef(
         "first_diamond",
         "Блеск в темноте",
         "minecraft:diamond",
         "Добудь алмазную руду или подари Боре алмаз.",
         "Нашли первые алмазы! Красиво переливаются в свете факела, аж глаза разбегаются."
      ),
      new BoryaDiaryData.ChapterDef(
         "mine_trip",
         "Подземная вылазка",
         "minecraft:iron_pickaxe",
         "Спуститесь вместе с Борей в шахту или отправь его в поход за рудой.",
         "Спустились по-настоящему под землю. Сыро, темно, зато руды полно и эхо смешное."
      ),
      new BoryaDiaryData.ChapterDef(
         "fishing_day",
         "Тихий берег",
         "minecraft:fishing_rod",
         "Отправь Борю на рыбалку у воды.",
         "Выбрались на рыбалку! Лапы мочить я всё равно не люблю, но поплавок сторожить — одно удовольствие."
      ),
      new BoryaDiaryData.ChapterDef(
         "combat_hero",
         "Спина к спине",
         "minecraft:iron_sword",
         "Победите вместе с Борей 5 враждебных мобов.",
         "Отбились от толпы монстров! Если прикрывать друг другу спину, нам вообще никто не страшен."
      ),
      new BoryaDiaryData.ChapterDef(
         "nether_trip",
         "Шаг в пекло",
         "minecraft:blaze_powder",
         "Побывай вместе с Борей в Аду (Незере).",
         "Перешагнули в Ад! Жарко так, что усы подкручиваются, зато держались рядом и не струсили."
      ),
      new BoryaDiaryData.ChapterDef(
         "end_journey",
         "На краю мира",
         "minecraft:ender_eye",
         "Доберитесь вместе с Борей до измерения Энда.",
         "Добрались до Энда! Вокруг бездна и звёзды, а под лапами чужой камень — жутковато, но круто."
      ),
      new BoryaDiaryData.ChapterDef(
         "campfire_tales",
         "Байки у костра",
         "minecraft:campfire",
         "Посиди с Борей у зажжённого костра вечером, ночью или в дождь.",
         "Грели лапы у костра и травили байки под треск поленьев. В такие вечера даже усталость исчезает!"
      ),
      new BoryaDiaryData.ChapterDef(
         "amulet_gift",
         "Талисман дружбы",
         "minecraft:amethyst_shard",
         "Открой 5 глав Дневника, чтобы получить памятный подарок от Бори.",
         "Подарил свой самый красивый сияющий аметист! Пусть всегда напоминает о наших приключениях."
      )
   );
   private static final int VALID_OUTFIT_MASK = 65535;
   private static final int MASK_TAIL = 8;
   private static final int FLAG_V2_MIGRATED = 16384;
   private static final int DEFAULT_OUTFIT_MASK = 16397;
   private boolean betaPrompted = false;
   private boolean betaEnabled = false;
   private boolean amuletGifted = false;
   private int outfitMask = 16397;
   private int extraOutfitMask = 0;
   private boolean hasSavedExtraOutfit = false;
   private long firstMeetDay = -1L;
   private int totalPets = 0;
   private int totalGifts = 0;
   private int mobsDefeated = 0;
   private int diamondsFound = 0;
   private final Map<String, Long> unlockedChapters = new LinkedHashMap<>();
   private final Set<String> discoveredLiked = new LinkedHashSet<>();
   private final Set<String> discoveredDisliked = new LinkedHashSet<>();
   private static final Map<UUID, Long> LAST_PET_DIARY_TICK = new ConcurrentHashMap<>();
   private static final long PET_DIARY_COOLDOWN_TICKS = 7200L;

   public static class_8645<BoryaDiaryData> factory() {
      return new class_8645(BoryaDiaryData::new, BoryaDiaryData::load, null);
   }

   public static BoryaDiaryData get(MinecraftServer var0) {
      if (var0 == null) {
         return active;
      }

      BoryaDiaryData var1 = active;
      if (var1 != null) {
         return var1;
      }

      class_3218 var2 = var0.method_30002();
      if (var2 == null) {
         return null;
      }

      BoryaDiaryData var3 = (BoryaDiaryData)var2.method_17983().method_17924(factory(), "borya_diary");
      active = var3;
      return var3;
   }

   public static void clearOnServerStop() {
      active = null;
      CAMPFIRE_NEXT_TICK.clear();
      CAMPFIRE_STORY_IDX.clear();
      NEXT_PERIODIC_TICK.clear();
   }

   public static boolean isBetaEnabled(MinecraftServer var0) {
      BoryaDiaryData var1 = get(var0);
      return var1 != null && var1.betaEnabled;
   }

   public synchronized boolean isBetaPrompted() {
      return this.betaPrompted;
   }

   public synchronized boolean isBetaEnabled() {
      return this.betaEnabled;
   }

   public synchronized void setBetaChoice(boolean var1) {
      this.betaPrompted = true;
      this.betaEnabled = var1;
      this.method_80();
   }

   public synchronized int getOutfitMask() {
      return this.outfitMask & 65535;
   }

   public synchronized void setOutfitMask(int var1) {
      this.outfitMask = var1 & 65535 | 16384;
      this.method_80();
   }

   public synchronized int getExtraOutfitMask() {
      return this.extraOutfitMask & 511;
   }

   public synchronized boolean hasSavedExtraOutfit() {
      return this.hasSavedExtraOutfit;
   }

   public synchronized void setExtraOutfitMask(int var1) {
      this.extraOutfitMask = var1 & 511;
      this.hasSavedExtraOutfit = true;
      this.method_80();
   }

   public static void sendOutfitSyncTo(class_3222 var0, boolean var1) {
      if (var0 != null && var0.method_5682() != null) {
         BoryaDiaryData var2 = get(var0.method_5682());
         int var3 = var2 != null ? var2.getOutfitMask() : 16397;
         BoryaPetNetwork.sendOutfitSyncTo(var0, var3, var1);
      }
   }

   public static void broadcastOutfit(MinecraftServer var0) {
      if (var0 != null) {
         BoryaDiaryData var1 = get(var0);
         int var2 = var1 != null ? var1.getOutfitMask() : 16397;

         for (class_3222 var4 : var0.method_3760().method_14571()) {
            BoryaPetNetwork.sendOutfitSyncTo(var4, var2, false);
         }
      }
   }

   public synchronized long getFirstMeetDay() {
      return this.firstMeetDay;
   }

   public synchronized int getTotalPets() {
      return this.totalPets;
   }

   public synchronized int getTotalGifts() {
      return this.totalGifts;
   }

   public synchronized int getMobsDefeated() {
      return this.mobsDefeated;
   }

   public synchronized int getDiamondsFound() {
      return this.diamondsFound;
   }

   public synchronized Map<String, Long> snapshotUnlocked() {
      return new LinkedHashMap<>(this.unlockedChapters);
   }

   public synchronized List<String> snapshotLiked() {
      return new ArrayList<>(this.discoveredLiked);
   }

   public synchronized List<String> snapshotDisliked() {
      return new ArrayList<>(this.discoveredDisliked);
   }

   public static BoryaDiaryData.ChapterDef findChapter(String var0) {
      if (var0 == null) {
         return null;
      }

      for (BoryaDiaryData.ChapterDef var2 : CHAPTERS) {
         if (var2.id().equals(var0)) {
            return var2;
         }
      }

      return null;
   }

   private static long currentWorldDay(MinecraftServer var0) {
      return var0 != null && var0.method_30002() != null ? Math.max(1L, var0.method_30002().method_8532() / 24000L + 1L) : 1L;
   }

   public synchronized boolean ensureFirstMeetDay(MinecraftServer var1) {
      if (this.firstMeetDay < 0L) {
         this.firstMeetDay = currentWorldDay(var1);
         this.method_80();
         return true;
      } else {
         return false;
      }
   }

   public static boolean unlockChapter(MinecraftServer var0, class_3222 var1, String var2) {
      if (var0 != null && var2 != null) {
         BoryaDiaryData var3 = get(var0);
         if (var3 == null) {
            return false;
         }

         BoryaDiaryData.ChapterDef var4 = findChapter(var2);
         if (var4 == null) {
            return false;
         }

         long var5 = currentWorldDay(var0);
         boolean var7;
         boolean var8;
         synchronized (var3) {
            if (var3.firstMeetDay < 0L) {
               var3.firstMeetDay = var5;
            }

            if (var3.unlockedChapters.containsKey(var2)) {
               return false;
            }

            var3.unlockedChapters.put(var2, var5);
            var3.method_80();
            var7 = true;
            var8 = var3.betaEnabled;
         }

         if (var7 && var8) {
            class_3222 var9 = var1;
            if (var9 == null && !var0.method_3760().method_14571().isEmpty()) {
               var9 = (class_3222)var0.method_3760().method_14571().get(0);
            }

            if (var9 != null && !var9.method_14239()) {
               var9.method_51469().method_8396(null, var9.method_24515(), class_3417.field_17481, class_3419.field_15248, 0.75F, 1.08F);
               var9.method_43496(class_2561.method_43470("§6✦ §eДневник Бори §8» §fНовая запись: §e«" + var4.title() + "» §7(R → Дневник или /boryadiary)"));
               sendSyncTo(var9, false);
            }
         }

         return var7;
      } else {
         return false;
      }
   }

   public static void sendSyncTo(class_3222 var0, boolean var1) {
      if (var0 != null && var0.method_5682() != null) {
         BoryaDiaryData var2 = get(var0.method_5682());
         if (var2 != null) {
            long var3 = currentWorldDay(var0.method_5682());
            ArrayList var12 = new ArrayList();
            ArrayList var13 = new ArrayList();
            boolean var5;
            long var6;
            int var8;
            int var9;
            int var10;
            int var11;
            ArrayList var14;
            ArrayList var15;
            synchronized (var2) {
               if (var2.firstMeetDay < 0L) {
                  var2.firstMeetDay = var3;
                  var2.method_80();
               }

               var5 = var2.betaEnabled;
               var6 = var2.firstMeetDay;
               var8 = var2.totalPets;
               var9 = var2.totalGifts;
               var10 = var2.mobsDefeated;
               var11 = var2.diamondsFound;

               for (Entry var18 : var2.unlockedChapters.entrySet()) {
                  var12.add((String)var18.getKey());
                  var13.add((Long)var18.getValue());
               }

               var14 = new ArrayList<>(var2.discoveredLiked);
               var15 = new ArrayList<>(var2.discoveredDisliked);
            }

            BoryaPetNetwork.sendDiarySyncTo(var0, var5, var1, var3, var6, var8, var9, var10, var11, var12, var13, var14, var15);
            sendOutfitSyncTo(var0, false);
         }
      }
   }

   public static void onBoryaPeriodicCheck(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var1.method_8503() != null) {
         long var2 = var1.method_8510();
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_PERIODIC_TICK.getOrDefault(var4, 0L)) {
            NEXT_PERIODIC_TICK.put(var4, var2 + 100L);
            MinecraftServer var5 = var1.method_8503();
            class_3222 var6 = null;
            if (var1.method_18460(var0, 24.0) instanceof class_3222 var7) {
               var6 = var7;
            }

            if (var6 != null) {
               unlockChapter(var5, var6, "first_meet");
            }

            try {
               if (var0.дом() != null && var0.дом().дом() != null) {
                  unlockChapter(var5, var6, "our_home");
               }
            } catch (Throwable var10) {
            }

            if (class_1937.field_25180.equals(var1.method_27983())) {
               unlockChapter(var5, var6, "nether_trip");
            } else if (class_1937.field_25181.equals(var1.method_27983())) {
               unlockChapter(var5, var6, "end_journey");
            } else if (class_1937.field_25179.equals(var1.method_27983())) {
               try {
                  if (var0.свояШахта() != null && var0.свояШахта().вПоходе()
                     || var0.method_23318() < 32.0 && !var1.method_8311(var0.method_24515().method_10084()) && var6 != null) {
                     unlockChapter(var5, var6, "mine_trip");
                  }
               } catch (Throwable var11) {
               }

               try {
                  if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.FISH)) {
                     unlockChapter(var5, var6, "fishing_day");
                  }
               } catch (Throwable var9) {
               }
            }

            if (var6 != null) {
               maybeTellCampfireTale(var0, var1, var6, var2);
               maybeGiveFriendshipAmulet(var0, var1, var6);
            }
         }
      }
   }

   private static void maybeTellCampfireTale(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3) {
      if (var0.method_5805() && !var0.method_6113() && var0.method_5968() == null) {
         if (!(var2.method_5858(var0) > 49.0)) {
            long var5 = var1.method_8532() % 24000L;
            boolean var7 = var5 >= 11500L || var1.method_8419() || !var1.method_8530();
            if (var7) {
               UUID var8 = var0.method_5667();
               long var9 = CAMPFIRE_NEXT_TICK.getOrDefault(var8, 0L);
               if (var3 >= var9) {
                  class_2338 var11 = var0.method_24515();
                  class_2338 var12 = null;
                  int var13 = var11.method_10263() - 5 >> 4;
                  int var14 = var11.method_10263() + 5 >> 4;
                  int var15 = var11.method_10260() - 5 >> 4;
                  int var16 = var11.method_10260() + 5 >> 4;

                  label86:
                  for (int var17 = var13; var17 <= var14; var17++) {
                     for (int var18 = var15; var18 <= var16; var18++) {
                        class_2818 var19 = var1.method_14178().method_21730(var17, var18);
                        if (var19 != null) {
                           for (class_2586 var21 : var19.method_12214().values()) {
                              if (var21 instanceof class_3924) {
                                 class_2338 var22 = var21.method_11016();
                                 int var23 = var22.method_10264() - var11.method_10264();
                                 if (var23 >= -1 && var23 <= 2) {
                                    int var24 = var22.method_10263() - var11.method_10263();
                                    int var25 = var22.method_10260() - var11.method_10260();
                                    if (var24 * var24 + var25 * var25 <= 25) {
                                       class_2680 var26 = var21.method_11010();
                                       if (var26.method_26204() instanceof class_3922
                                          && var26.method_28498(class_3922.field_17352)
                                          && Boolean.TRUE.equals(var26.method_11654(class_3922.field_17352))) {
                                          var12 = var22;
                                          break label86;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var12 != null) {
                     if (var1.method_8390(
                           class_1588.class, var0.method_5829().method_1014(10.0), var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481()
                        )
                        .isEmpty()) {
                        CAMPFIRE_NEXT_TICK.put(var8, var3 + 4800L);
                        int var28 = CAMPFIRE_STORY_IDX.compute(
                           var8, (var0x, var1x) -> var1x == null ? RNG.nextInt(CAMPFIRE_TALES.length) : (var1x + 1) % CAMPFIRE_TALES.length
                        );
                        String var29 = CAMPFIRE_TALES[var28];

                        try {
                           var0.method_5988().method_6230(var2.method_23317(), var2.method_23320(), var2.method_23321(), 24.0F, 24.0F);
                           CoreBugFixHooks.runWithAiSpeechAllowed(() -> AddonSpeech.speakExact(var0, var29, "радость", 4, null, var2.method_33571()));
                        } catch (Throwable var27) {
                        }

                        var2.method_6092(new class_1293(class_1294.field_5924, 300, 0, true, false, true));
                        var0.method_6092(new class_1293(class_1294.field_5924, 300, 0, true, false, false));
                        var1.method_14199(
                           class_2398.field_11201, var0.method_23317(), var0.method_23320() + 0.35, var0.method_23321(), 4, 0.35, 0.25, 0.35, 0.02
                        );
                        var1.method_14199(
                           class_2398.field_17430, var12.method_10263() + 0.5, var12.method_10264() + 0.9, var12.method_10260() + 0.5, 5, 0.2, 0.15, 0.2, 0.02
                        );
                        var1.method_8396(null, var12, class_3417.field_17483, class_3419.field_15245, 0.9F, 1.05F);
                        unlockChapter(var1.method_8503(), var2, "campfire_tales");
                     }
                  }
               }
            }
         }
      }
   }

   private static void maybeGiveFriendshipAmulet(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0.method_5805() && !var0.method_6113() && var0.method_5968() == null) {
         if (!(var2.method_5858(var0) > 36.0)) {
            BoryaDiaryData var3 = get(var1.method_8503());
            if (var3 != null) {
               boolean var4;
               synchronized (var3) {
                  var4 = !var3.amuletGifted && var3.unlockedChapters.size() >= 5;
                  if (var4) {
                     var3.amuletGifted = true;
                     var3.method_80();
                  }
               }

               if (var4) {
                  class_1799 var5 = new class_1799(class_1802.field_27063);
                  var5.method_57379(class_9334.field_49631, class_2561.method_43470("§d✦ Талисман дружбы Бори"));
                  var5.method_57379(class_9334.field_49641, true);
                  var5.method_57379(
                     class_9334.field_49632,
                     new class_9290(
                        List.of(
                           class_2561.method_43470("§7Памятный кристалл от твоего пушистого напарника."),
                           class_2561.method_43470("§eХранит тепло ваших совместных приключений.")
                        )
                     )
                  );
                  if (!var2.method_31548().method_7394(var5)) {
                     var2.method_7328(var5, false);
                  }

                  var1.method_8396(null, var2.method_24515(), class_3417.field_14627, class_3419.field_15248, 0.9F, 1.25F);
                  var1.method_8396(null, var2.method_24515(), class_3417.field_26980, class_3419.field_15248, 1.0F, 1.15F);
                  var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23320() + 0.4, var0.method_23321(), 8, 0.45, 0.3, 0.45, 0.03);
                  var1.method_14199(class_2398.field_11224, var2.method_23317(), var2.method_23320() + 0.5, var2.method_23321(), 5, 0.4, 0.3, 0.4, 0.1);

                  try {
                     CoreBugFixHooks.runWithAiSpeechAllowed(
                        () -> AddonSpeech.speakExact(
                           var0,
                           "Слушай, я нашёл кое-что особенное и долго берёг для тебя! Держи мой талисман дружбы — мы лучшая команда!",
                           "радость",
                           9,
                           null,
                           var2.method_33571()
                        )
                     );
                  } catch (Throwable var7) {
                  }

                  unlockChapter(var1.method_8503(), var2, "amulet_gift");
               }
            }
         }
      }
   }

   public static void onHomeMarked(class_3218 var0, class_3222 var1) {
      if (var0 != null && var0.method_8503() != null) {
         unlockChapter(var0.method_8503(), var1, "our_home");
      }
   }

   public static void onPetInteraction(class_3218 var0, class_3222 var1) {
      if (var0 != null && var0.method_8503() != null) {
         if (var1 != null) {
            long var2 = var0.method_8510();
            Long var4 = LAST_PET_DIARY_TICK.get(var1.method_5667());
            if (var4 != null && var2 - var4 >= 0L && var2 - var4 < 7200L) {
               return;
            }

            LAST_PET_DIARY_TICK.put(var1.method_5667(), var2);
         }

         BoryaDiaryData var7 = get(var0.method_8503());
         if (var7 != null) {
            int var3;
            synchronized (var7) {
               var7.totalPets++;
               var3 = var7.totalPets;
               var7.method_80();
            }

            if (var3 >= 12) {
               unlockChapter(var0.method_8503(), var1, "true_friends");
            }
         }
      }
   }

   public static void onFriendHugOrHighFive(class_3218 var0, class_3222 var1) {
      if (var0 != null && var0.method_8503() != null) {
         unlockChapter(var0.method_8503(), var1, "true_friends");
      }
   }

   public static void onDiamondFound(class_3218 var0, class_3222 var1) {
      if (var0 != null && var0.method_8503() != null) {
         BoryaDiaryData var2 = get(var0.method_8503());
         if (var2 != null) {
            synchronized (var2) {
               var2.diamondsFound++;
               var2.method_80();
            }

            unlockChapter(var0.method_8503(), var1, "first_diamond");
         }
      }
   }

   public static void onMobVictory(class_3218 var0, class_3222 var1) {
      if (var0 != null && var0.method_8503() != null) {
         BoryaDiaryData var2 = get(var0.method_8503());
         if (var2 != null) {
            int var3;
            synchronized (var2) {
               var2.mobsDefeated++;
               var3 = var2.mobsDefeated;
               var2.method_80();
            }

            if (var3 >= 5) {
               unlockChapter(var0.method_8503(), var1, "combat_hero");
            }
         }
      }
   }

   public static void onGiftGiven(class_3218 var0, class_3222 var1, class_1799 var2, boolean var3, boolean var4) {
      if (var0 != null && var0.method_8503() != null && var2 != null && !var2.method_7960()) {
         BoryaDiaryData var5 = get(var0.method_8503());
         if (var5 != null) {
            class_2960 var6 = class_7923.field_41178.method_10221(var2.method_7909());
            String var7 = var6 != null ? var6.toString().toLowerCase(Locale.ROOT) : "";
            synchronized (var5) {
               var5.totalGifts++;
               if (var3 && !var7.isEmpty() && var5.discoveredLiked.size() < 24) {
                  var5.discoveredLiked.add(var7);
               }

               if (var4 && !var7.isEmpty() && var5.discoveredDisliked.size() < 24) {
                  var5.discoveredDisliked.add(var7);
               }

               var5.method_80();
            }

            if ("minecraft:diamond".equals(var7) || "minecraft:diamond_block".equals(var7)) {
               onDiamondFound(var0, var1);
            } else if (var3 && !"minecraft:string".equals(var7) && !"minecraft:feather".equals(var7)) {
               unlockChapter(var0.method_8503(), var1, "tasty_dinner");
            }
         }
      }
   }

   public synchronized class_2487 method_75(class_2487 var1, class_7874 var2) {
      var1.method_10556("betaPrompted", this.betaPrompted);
      var1.method_10556("betaEnabled", this.betaEnabled);
      var1.method_10556("amuletGifted", this.amuletGifted);
      var1.method_10569("outfitMask", this.outfitMask & 65535);
      var1.method_10569("extraOutfitMask", this.extraOutfitMask & 511);
      var1.method_10556("hasSavedExtraOutfit", this.hasSavedExtraOutfit);
      var1.method_10544("firstMeetDay", this.firstMeetDay);
      var1.method_10569("totalPets", this.totalPets);
      var1.method_10569("totalGifts", this.totalGifts);
      var1.method_10569("mobsDefeated", this.mobsDefeated);
      var1.method_10569("diamondsFound", this.diamondsFound);
      class_2499 var3 = new class_2499();

      for (Entry var5 : this.unlockedChapters.entrySet()) {
         class_2487 var6 = new class_2487();
         var6.method_10582("id", (String)var5.getKey());
         var6.method_10544("day", (Long)var5.getValue());
         var3.add(var6);
      }

      var1.method_10566("unlockedChapters", var3);
      class_2499 var8 = new class_2499();

      for (String var11 : this.discoveredLiked) {
         var8.add(class_2519.method_23256(var11));
      }

      var1.method_10566("discoveredLiked", var8);
      class_2499 var10 = new class_2499();

      for (String var7 : this.discoveredDisliked) {
         var10.add(class_2519.method_23256(var7));
      }

      var1.method_10566("discoveredDisliked", var10);
      return var1;
   }

   private static BoryaDiaryData load(class_2487 var0, class_7874 var1) {
      BoryaDiaryData var2 = new BoryaDiaryData();
      if (var0 == null) {
         return var2;
      }

      var2.betaPrompted = var0.method_10577("betaPrompted");
      var2.betaEnabled = var0.method_10577("betaEnabled");
      var2.amuletGifted = var0.method_10577("amuletGifted");
      if (var0.method_10545("outfitMask")) {
         int var3 = var0.method_10550("outfitMask") & 65535;
         if ((var3 & 16384) == 0) {
            var3 = var3 & 7 | 8 | 16384;
         }

         var2.outfitMask = var3;
      } else {
         var2.outfitMask = 16397;
      }

      if (var0.method_10545("extraOutfitMask")) {
         var2.extraOutfitMask = var0.method_10550("extraOutfitMask") & 511;
         var2.hasSavedExtraOutfit = var0.method_10577("hasSavedExtraOutfit") || var2.extraOutfitMask != 0;
      }

      var2.firstMeetDay = var0.method_10545("firstMeetDay") ? var0.method_10537("firstMeetDay") : -1L;
      var2.totalPets = var0.method_10550("totalPets");
      var2.totalGifts = var0.method_10550("totalGifts");
      var2.mobsDefeated = var0.method_10550("mobsDefeated");
      var2.diamondsFound = var0.method_10550("diamondsFound");
      if (var0.method_10573("unlockedChapters", 9)) {
         class_2499 var9 = var0.method_10554("unlockedChapters", 10);

         for (int var4 = 0; var4 < var9.size(); var4++) {
            class_2487 var5 = var9.method_10602(var4);
            String var6 = var5.method_10558("id");
            long var7 = Math.max(1L, var5.method_10537("day"));
            if (var6 != null && !var6.isBlank()) {
               var2.unlockedChapters.put(var6, var7);
            }
         }
      }

      if (var0.method_10573("discoveredLiked", 9)) {
         class_2499 var10 = var0.method_10554("discoveredLiked", 8);

         for (int var12 = 0; var12 < var10.size(); var12++) {
            String var14 = var10.method_10608(var12);
            if (var14 != null && !var14.isBlank()) {
               var2.discoveredLiked.add(var14);
            }
         }
      }

      if (var0.method_10573("discoveredDisliked", 9)) {
         class_2499 var11 = var0.method_10554("discoveredDisliked", 8);

         for (int var13 = 0; var13 < var11.size(); var13++) {
            String var15 = var11.method_10608(var13);
            if (var15 != null && !var15.isBlank()) {
               var2.discoveredDisliked.add(var15);
            }
         }
      }

      return var2;
   }

   public record ChapterDef(String id, String title, String iconItemId, String hint, String story) {
   }
}
