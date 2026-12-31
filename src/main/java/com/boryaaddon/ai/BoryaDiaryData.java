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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.MinecraftServer;

public final class BoryaDiaryData extends SavedData {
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

   public static Factory<BoryaDiaryData> factory() {
      return new Factory(BoryaDiaryData::new, BoryaDiaryData::load, null);
   }

   public static BoryaDiaryData get(MinecraftServer var0) {
      if (var0 == null) {
         return active;
      }

      BoryaDiaryData var1 = active;
      if (var1 != null) {
         return var1;
      }

      ServerLevel var2 = var0.overworld();
      if (var2 == null) {
         return null;
      }

      BoryaDiaryData var3 = (BoryaDiaryData)var2.getDataStorage().computeIfAbsent(factory(), "borya_diary");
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
      this.setDirty();
   }

   public synchronized int getOutfitMask() {
      return this.outfitMask & 65535;
   }

   public synchronized void setOutfitMask(int var1) {
      this.outfitMask = var1 & 65535 | 16384;
      this.setDirty();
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
      this.setDirty();
   }

   public static void sendOutfitSyncTo(ServerPlayer var0, boolean var1) {
      if (var0 != null && var0.getServer() != null) {
         BoryaDiaryData var2 = get(var0.getServer());
         int var3 = var2 != null ? var2.getOutfitMask() : 16397;
         BoryaPetNetwork.sendOutfitSyncTo(var0, var3, var1);
      }
   }

   public static void broadcastOutfit(MinecraftServer var0) {
      if (var0 != null) {
         BoryaDiaryData var1 = get(var0);
         int var2 = var1 != null ? var1.getOutfitMask() : 16397;

         for (ServerPlayer var4 : var0.getPlayerList().getPlayers()) {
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
      return var0 != null && var0.overworld() != null ? Math.max(1L, var0.overworld().getDayTime() / 24000L + 1L) : 1L;
   }

   public synchronized boolean ensureFirstMeetDay(MinecraftServer var1) {
      if (this.firstMeetDay < 0L) {
         this.firstMeetDay = currentWorldDay(var1);
         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   public static boolean unlockChapter(MinecraftServer var0, ServerPlayer var1, String var2) {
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
            var3.setDirty();
            var7 = true;
            var8 = var3.betaEnabled;
         }

         if (var7 && var8) {
            ServerPlayer var9 = var1;
            if (var9 == null && !var0.getPlayerList().getPlayers().isEmpty()) {
               var9 = (ServerPlayer)var0.getPlayerList().getPlayers().get(0);
            }

            if (var9 != null && !var9.hasDisconnected()) {
               var9.level().playSound(null, var9.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.75F, 1.08F);
               var9.sendSystemMessage(Component.literal("§6✦ §eДневник Бори §8» §fНовая запись: §e«" + var4.title() + "» §7(R → Дневник или /boryadiary)"));
               sendSyncTo(var9, false);
            }
         }

         return var7;
      } else {
         return false;
      }
   }

   public static void sendSyncTo(ServerPlayer var0, boolean var1) {
      if (var0 != null && var0.getServer() != null) {
         BoryaDiaryData var2 = get(var0.getServer());
         if (var2 != null) {
            long var3 = currentWorldDay(var0.getServer());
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
                  var2.setDirty();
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

   public static void onBoryaPeriodicCheck(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var1.getServer() != null) {
         long var2 = var1.getGameTime();
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_PERIODIC_TICK.getOrDefault(var4, 0L)) {
            NEXT_PERIODIC_TICK.put(var4, var2 + 100L);
            MinecraftServer var5 = var1.getServer();
            ServerPlayer var6 = null;
            if (var1.getNearestPlayer(var0, 24.0) instanceof ServerPlayer var7) {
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

            if (Level.NETHER.equals(var1.dimension())) {
               unlockChapter(var5, var6, "nether_trip");
            } else if (Level.END.equals(var1.dimension())) {
               unlockChapter(var5, var6, "end_journey");
            } else if (Level.OVERWORLD.equals(var1.dimension())) {
               try {
                  if (var0.свояШахта() != null && var0.свояШахта().вПоходе()
                     || var0.getY() < 32.0 && !var1.canSeeSky(var0.blockPosition().above()) && var6 != null) {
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

   private static void maybeTellCampfireTale(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      if (var0.isAlive() && !var0.isSleeping() && var0.getTarget() == null) {
         if (!(var2.distanceToSqr(var0) > 49.0)) {
            long var5 = var1.getDayTime() % 24000L;
            boolean var7 = var5 >= 11500L || var1.isRaining() || !var1.isBrightOutside();
            if (var7) {
               UUID var8 = var0.getUUID();
               long var9 = CAMPFIRE_NEXT_TICK.getOrDefault(var8, 0L);
               if (var3 >= var9) {
                  BlockPos var11 = var0.blockPosition();
                  BlockPos var12 = null;
                  int var13 = var11.getX() - 5 >> 4;
                  int var14 = var11.getX() + 5 >> 4;
                  int var15 = var11.getZ() - 5 >> 4;
                  int var16 = var11.getZ() + 5 >> 4;

                  label86:
                  for (int var17 = var13; var17 <= var14; var17++) {
                     for (int var18 = var15; var18 <= var16; var18++) {
                        LevelChunk var19 = var1.getChunkSource().getChunkNow(var17, var18);
                        if (var19 != null) {
                           for (BlockEntity var21 : var19.getBlockEntities().values()) {
                              if (var21 instanceof CampfireBlockEntity) {
                                 BlockPos var22 = var21.getBlockPos();
                                 int var23 = var22.getY() - var11.getY();
                                 if (var23 >= -1 && var23 <= 2) {
                                    int var24 = var22.getX() - var11.getX();
                                    int var25 = var22.getZ() - var11.getZ();
                                    if (var24 * var24 + var25 * var25 <= 25) {
                                       BlockState var26 = var21.getBlockState();
                                       if (var26.getBlock() instanceof CampfireBlock
                                          && var26.hasProperty(CampfireBlock.LIT)
                                          && Boolean.TRUE.equals(var26.getValue(CampfireBlock.LIT))) {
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
                     if (var1.getEntitiesOfClass(
                           Monster.class, var0.getBoundingBox().inflate(10.0), var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved()
                        )
                        .isEmpty()) {
                        CAMPFIRE_NEXT_TICK.put(var8, var3 + 4800L);
                        int var28 = CAMPFIRE_STORY_IDX.compute(
                           var8, (var0x, var1x) -> var1x == null ? RNG.nextInt(CAMPFIRE_TALES.length) : (var1x + 1) % CAMPFIRE_TALES.length
                        );
                        String var29 = CAMPFIRE_TALES[var28];

                        try {
                           var0.getLookControl().setLookAt(var2.getX(), var2.getEyeY(), var2.getZ(), 24.0F, 24.0F);
                           CoreBugFixHooks.runWithAiSpeechAllowed(() -> AddonSpeech.speakExact(var0, var29, "радость", 4, null, var2.getEyePosition()));
                        } catch (Throwable var27) {
                        }

                        var2.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 0, true, false, true));
                        var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 0, true, false, false));
                        var1.sendParticles(
                           ParticleTypes.HEART, var0.getX(), var0.getEyeY() + 0.35, var0.getZ(), 4, 0.35, 0.25, 0.35, 0.02
                        );
                        var1.sendParticles(
                           ParticleTypes.CAMPFIRE_COSY_SMOKE, var12.getX() + 0.5, var12.getY() + 0.9, var12.getZ() + 0.5, 5, 0.2, 0.15, 0.2, 0.02
                        );
                        var1.playSound(null, var12, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.9F, 1.05F);
                        unlockChapter(var1.getServer(), var2, "campfire_tales");
                     }
                  }
               }
            }
         }
      }
   }

   private static void maybeGiveFriendshipAmulet(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0.isAlive() && !var0.isSleeping() && var0.getTarget() == null) {
         if (!(var2.distanceToSqr(var0) > 36.0)) {
            BoryaDiaryData var3 = get(var1.getServer());
            if (var3 != null) {
               boolean var4;
               synchronized (var3) {
                  var4 = !var3.amuletGifted && var3.unlockedChapters.size() >= 5;
                  if (var4) {
                     var3.amuletGifted = true;
                     var3.setDirty();
                  }
               }

               if (var4) {
                  ItemStack var5 = new ItemStack(Items.AMETHYST_SHARD);
                  var5.set(DataComponents.CUSTOM_NAME, Component.literal("§d✦ Талисман дружбы Бори"));
                  var5.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                  var5.set(
                     DataComponents.LORE,
                     new ItemLore(
                        List.of(
                           Component.literal("§7Памятный кристалл от твоего пушистого напарника."),
                           Component.literal("§eХранит тепло ваших совместных приключений.")
                        )
                     )
                  );
                  if (!var2.getInventory().add(var5)) {
                     var2.drop(var5, false);
                  }

                  var1.playSound(null, var2.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.25F);
                  var1.playSound(null, var2.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.15F);
                  var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getEyeY() + 0.4, var0.getZ(), 8, 0.45, 0.3, 0.45, 0.03);
                  var1.sendParticles(ParticleTypes.NOTE, var2.getX(), var2.getEyeY() + 0.5, var2.getZ(), 5, 0.4, 0.3, 0.4, 0.1);

                  try {
                     CoreBugFixHooks.runWithAiSpeechAllowed(
                        () -> AddonSpeech.speakExact(
                           var0,
                           "Слушай, я нашёл кое-что особенное и долго берёг для тебя! Держи мой талисман дружбы — мы лучшая команда!",
                           "радость",
                           9,
                           null,
                           var2.getEyePosition()
                        )
                     );
                  } catch (Throwable var7) {
                  }

                  unlockChapter(var1.getServer(), var2, "amulet_gift");
               }
            }
         }
      }
   }

   public static void onHomeMarked(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var0.getServer() != null) {
         unlockChapter(var0.getServer(), var1, "our_home");
      }
   }

   public static void onPetInteraction(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var0.getServer() != null) {
         if (var1 != null) {
            long var2 = var0.getGameTime();
            Long var4 = LAST_PET_DIARY_TICK.get(var1.getUUID());
            if (var4 != null && var2 - var4 >= 0L && var2 - var4 < 7200L) {
               return;
            }

            LAST_PET_DIARY_TICK.put(var1.getUUID(), var2);
         }

         BoryaDiaryData var7 = get(var0.getServer());
         if (var7 != null) {
            int var3;
            synchronized (var7) {
               var7.totalPets++;
               var3 = var7.totalPets;
               var7.setDirty();
            }

            if (var3 >= 12) {
               unlockChapter(var0.getServer(), var1, "true_friends");
            }
         }
      }
   }

   public static void onFriendHugOrHighFive(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var0.getServer() != null) {
         unlockChapter(var0.getServer(), var1, "true_friends");
      }
   }

   public static void onDiamondFound(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var0.getServer() != null) {
         BoryaDiaryData var2 = get(var0.getServer());
         if (var2 != null) {
            synchronized (var2) {
               var2.diamondsFound++;
               var2.setDirty();
            }

            unlockChapter(var0.getServer(), var1, "first_diamond");
         }
      }
   }

   public static void onMobVictory(ServerLevel var0, ServerPlayer var1) {
      if (var0 != null && var0.getServer() != null) {
         BoryaDiaryData var2 = get(var0.getServer());
         if (var2 != null) {
            int var3;
            synchronized (var2) {
               var2.mobsDefeated++;
               var3 = var2.mobsDefeated;
               var2.setDirty();
            }

            if (var3 >= 5) {
               unlockChapter(var0.getServer(), var1, "combat_hero");
            }
         }
      }
   }

   public static void onGiftGiven(ServerLevel var0, ServerPlayer var1, ItemStack var2, boolean var3, boolean var4) {
      if (var0 != null && var0.getServer() != null && var2 != null && !var2.isEmpty()) {
         BoryaDiaryData var5 = get(var0.getServer());
         if (var5 != null) {
            Identifier var6 = BuiltInRegistries.ITEM.getKey(var2.getItem());
            String var7 = var6 != null ? var6.toString().toLowerCase(Locale.ROOT) : "";
            synchronized (var5) {
               var5.totalGifts++;
               if (var3 && !var7.isEmpty() && var5.discoveredLiked.size() < 24) {
                  var5.discoveredLiked.add(var7);
               }

               if (var4 && !var7.isEmpty() && var5.discoveredDisliked.size() < 24) {
                  var5.discoveredDisliked.add(var7);
               }

               var5.setDirty();
            }

            if ("minecraft:diamond".equals(var7) || "minecraft:diamond_block".equals(var7)) {
               onDiamondFound(var0, var1);
            } else if (var3 && !"minecraft:string".equals(var7) && !"minecraft:feather".equals(var7)) {
               unlockChapter(var0.getServer(), var1, "tasty_dinner");
            }
         }
      }
   }

   public synchronized CompoundTag save(CompoundTag var1, Provider var2) {
      var1.putBoolean("betaPrompted", this.betaPrompted);
      var1.putBoolean("betaEnabled", this.betaEnabled);
      var1.putBoolean("amuletGifted", this.amuletGifted);
      var1.putInt("outfitMask", this.outfitMask & 65535);
      var1.putInt("extraOutfitMask", this.extraOutfitMask & 511);
      var1.putBoolean("hasSavedExtraOutfit", this.hasSavedExtraOutfit);
      var1.putLong("firstMeetDay", this.firstMeetDay);
      var1.putInt("totalPets", this.totalPets);
      var1.putInt("totalGifts", this.totalGifts);
      var1.putInt("mobsDefeated", this.mobsDefeated);
      var1.putInt("diamondsFound", this.diamondsFound);
      ListTag var3 = new ListTag();

      for (Entry var5 : this.unlockedChapters.entrySet()) {
         CompoundTag var6 = new CompoundTag();
         var6.putString("id", (String)var5.getKey());
         var6.putLong("day", (Long)var5.getValue());
         var3.add(var6);
      }

      var1.put("unlockedChapters", var3);
      ListTag var8 = new ListTag();

      for (String var11 : this.discoveredLiked) {
         var8.add(StringTag.valueOf(var11));
      }

      var1.put("discoveredLiked", var8);
      ListTag var10 = new ListTag();

      for (String var7 : this.discoveredDisliked) {
         var10.add(StringTag.valueOf(var7));
      }

      var1.put("discoveredDisliked", var10);
      return var1;
   }

   private static BoryaDiaryData load(CompoundTag var0, Provider var1) {
      BoryaDiaryData var2 = new BoryaDiaryData();
      if (var0 == null) {
         return var2;
      }

      var2.betaPrompted = var0.getBooleanOr("betaPrompted", false);
      var2.betaEnabled = var0.getBooleanOr("betaEnabled", false);
      var2.amuletGifted = var0.getBooleanOr("amuletGifted", false);
      if (var0.contains("outfitMask")) {
         int var3 = var0.getIntOr("outfitMask", 0) & 65535;
         if ((var3 & 16384) == 0) {
            var3 = var3 & 7 | 8 | 16384;
         }

         var2.outfitMask = var3;
      } else {
         var2.outfitMask = 16397;
      }

      if (var0.contains("extraOutfitMask")) {
         var2.extraOutfitMask = var0.getIntOr("extraOutfitMask", 0) & 511;
         var2.hasSavedExtraOutfit = var0.getBooleanOr("hasSavedExtraOutfit", false) || var2.extraOutfitMask != 0;
      }

      var2.firstMeetDay = var0.contains("firstMeetDay") ? var0.getLongOr("firstMeetDay", 0L) : -1L;
      var2.totalPets = var0.getIntOr("totalPets", 0);
      var2.totalGifts = var0.getIntOr("totalGifts", 0);
      var2.mobsDefeated = var0.getIntOr("mobsDefeated", 0);
      var2.diamondsFound = var0.getIntOr("diamondsFound", 0);
      if (var0.contains("unlockedChapters")) {
         ListTag var9 = var0.getListOrEmpty("unlockedChapters");

         for (int var4 = 0; var4 < var9.size(); var4++) {
            CompoundTag var5 = var9.getCompoundOrEmpty(var4);
            String var6 = var5.getStringOr("id", "");
            long var7 = Math.max(1L, var5.getLongOr("day", 0L));
            if (var6 != null && !var6.isBlank()) {
               var2.unlockedChapters.put(var6, var7);
            }
         }
      }

      if (var0.contains("discoveredLiked")) {
         ListTag var10 = var0.getListOrEmpty("discoveredLiked");

         for (int var12 = 0; var12 < var10.size(); var12++) {
            String var14 = var10.getStringOr(var12, "");
            if (var14 != null && !var14.isBlank()) {
               var2.discoveredLiked.add(var14);
            }
         }
      }

      if (var0.contains("discoveredDisliked")) {
         ListTag var11 = var0.getListOrEmpty("discoveredDisliked");

         for (int var13 = 0; var13 < var11.size(); var13++) {
            String var15 = var11.getStringOr(var13, "");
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
