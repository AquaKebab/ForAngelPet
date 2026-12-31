package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_18;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_3218;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class BoryaMultiplayerData extends class_18 {
   private static final String DATA_NAME = "borya_multiplayer_profiles";
   private static final Random RNG = new Random();
   private static volatile BoryaMultiplayerData active;
   public static final int PERSONALITY_BRAVE = 0;
   public static final int PERSONALITY_COZY = 1;
   public static final int PERSONALITY_PHILOSOPHER = 2;
   public static final int PERSONALITY_GOURMET = 3;
   public static final int PERSONALITY_CURIOUS = 4;
   public static final String[] PERSONALITY_NAMES = new String[]{"Смельчак", "Домосед", "Философ", "Лакомка", "Любопытный"};
   public static final String[] PERSONALITY_TRAITS = new String[]{
      "всегда рвусь в приключения и прикрываю спину в бою",
      "обожаю теплый домик, уютную печку и спокойные вечера",
      "люблю смотреть на звезды и размышлять о смысле кубов",
      "знаю толк во вкусняшках и никогда не откажусь от перекуса",
      "везде сую свой пушистый нос и обожаю новые находки"
   };
   public static final String[] HOBBY_NAMES = new String[]{
      "рыбалку на тихом берегу",
      "походы в шахты за блестящей рудой",
      "уход за грядками и фермой",
      "дальние путешествия по биомам",
      "домашний уют у теплой печки"
   };
   public static final String[][] FAVORITE_FOODS = new String[][]{
      {"cooked_salmon", "жареный лосось", "жареного лосося"},
      {"cooked_cod", "жареная треска", "жареной трески"},
      {"cooked_beef", "сочный стейк", "сочного стейка"},
      {"cooked_porkchop", "жареная свинина", "жареной свинины"},
      {"cookie", "хрустящее печенье", "хрустящего печенья"},
      {"pumpkin_pie", "тыквенный пирог", "тыквенного пирога"},
      {"cake", "сладкий тортик", "сладкого тортика"},
      {"sweet_berries", "сладкие ягоды", "сладких ягод"},
      {"golden_apple", "золотое яблоко", "золотого яблока"},
      {"baked_potato", "печеная картошка", "печеной картошки"}
   };
   public static final String[] FUR_COLOR_NAMES = new String[]{"Чёрный", "Рыжий", "Белый", "Серый", "Шоколадный", "Синий"};
   public static final int[] COOP_LEVEL_XP = new int[]{0, 50, 130, 240, 400};
   public static final String[] COOP_LEVEL_TITLES = new String[]{"Знакомые коты", "Пушистая банда", "Боевое братство", "Мастера комбо", "Легендарный отряд"};
   public static final String[] COOP_LEVEL_PERKS = new String[]{
      "Общение, игры в салки, курьер и защита хозяина",
      "Командный сбор лута когда один Боря рубит или копает",
      "Аура команды: Скорость I в пути и Регенерация I у костра вдвоем",
      "Совместное боевое комбо (+40% крит-урон когда оба бьют одного врага)",
      "Общее Второе дыхание: спасение любого хозяина при низком HP"
   };
   private final Map<UUID, BoryaMultiplayerData.Profile> byOwner = new ConcurrentHashMap<>();
   private final Map<UUID, UUID> ownerByBorya = new ConcurrentHashMap<>();
   private final Set<String> metPairs = ConcurrentHashMap.newKeySet();
   private final Set<String> lockedChests = ConcurrentHashMap.newKeySet();
   private final Set<UUID> noTeleportPlayers = ConcurrentHashMap.newKeySet();
   private final Set<UUID> disabledPlayers = ConcurrentHashMap.newKeySet();
   private boolean sharedSingleMode = false;
   private int coopXp = 0;

   public static class_8645<BoryaMultiplayerData> factory() {
      return new class_8645(BoryaMultiplayerData::new, BoryaMultiplayerData::load, null);
   }

   public static BoryaMultiplayerData get(MinecraftServer var0) {
      if (var0 == null) {
         return active;
      }

      BoryaMultiplayerData var1 = active;
      if (var1 != null) {
         return var1;
      }

      class_3218 var2 = var0.method_30002();
      if (var2 == null) {
         return null;
      }

      BoryaMultiplayerData var3 = (BoryaMultiplayerData)var2.method_17983().method_17924(factory(), "borya_multiplayer_profiles");
      active = var3;
      return var3;
   }

   public static BoryaMultiplayerData getActive() {
      return active;
   }

   public static void clearOnServerStop() {
      active = null;
   }

   public synchronized BoryaMultiplayerData.Profile getByOwner(UUID var1) {
      return var1 == null ? null : this.byOwner.get(var1);
   }

   public synchronized UUID getOwnerForBorya(UUID var1) {
      return var1 == null ? null : this.ownerByBorya.get(var1);
   }

   public synchronized BoryaMultiplayerData.Profile getByBorya(UUID var1) {
      UUID var2 = this.getOwnerForBorya(var1);
      return var2 == null ? null : this.byOwner.get(var2);
   }

   public synchronized int profileCount() {
      return this.byOwner.size();
   }

   public synchronized Collection<BoryaMultiplayerData.Profile> allProfiles() {
      return new ArrayList<>(this.byOwner.values());
   }

   public synchronized boolean hasPairMet(String var1) {
      return var1 != null && this.metPairs.contains(var1);
   }

   public synchronized void markPairMet(String var1) {
      if (var1 != null && this.metPairs.add(var1)) {
         this.method_80();
      }
   }

   private static String chestKey(class_3218 var0, class_2338 var1) {
      return var0.method_27983().method_29177() + "|" + var1.method_10263() + "|" + var1.method_10264() + "|" + var1.method_10260();
   }

   public boolean isChestLocked(class_3218 var1, class_2338 var2) {
      return var1 != null && var2 != null && !this.lockedChests.isEmpty() ? this.lockedChests.contains(chestKey(var1, var2)) : false;
   }

   public synchronized boolean lockChest(class_3218 var1, class_2338 var2) {
      if (var1 != null && var2 != null) {
         boolean var3 = this.lockedChests.add(chestKey(var1, var2));
         if (var3) {
            this.method_80();
         }

         return var3;
      } else {
         return false;
      }
   }

   public synchronized boolean unlockChest(class_3218 var1, class_2338 var2) {
      if (var1 != null && var2 != null) {
         boolean var3 = this.lockedChests.remove(chestKey(var1, var2));
         if (var3) {
            this.method_80();
         }

         return var3;
      } else {
         return false;
      }
   }

   public synchronized List<Long> getLockedPositionsInDim(class_3218 var1) {
      ArrayList var2 = new ArrayList();
      if (var1 != null && !this.lockedChests.isEmpty()) {
         String var3 = var1.method_27983().method_29177() + "|";

         for (String var5 : this.lockedChests) {
            if (var5 != null && var5.startsWith(var3)) {
               String var6 = var5.substring(var3.length());
               String[] var7 = var6.split("\\|");
               if (var7.length == 3) {
                  try {
                     int var8 = Integer.parseInt(var7[0]);
                     int var9 = Integer.parseInt(var7[1]);
                     int var10 = Integer.parseInt(var7[2]);
                     var2.add(class_2338.method_10064(var8, var9, var10));
                  } catch (NumberFormatException var11) {
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public boolean isNoTeleport(UUID var1) {
      return var1 != null && this.noTeleportPlayers.contains(var1);
   }

   public synchronized boolean toggleNoTeleport(UUID var1) {
      if (var1 == null) {
         return false;
      }

      boolean var2;
      if (this.noTeleportPlayers.contains(var1)) {
         this.noTeleportPlayers.remove(var1);
         var2 = false;
      } else {
         this.noTeleportPlayers.add(var1);
         var2 = true;
      }

      this.method_80();
      return var2;
   }

   public synchronized void setNoTeleport(UUID var1, boolean var2) {
      if (var1 != null) {
         boolean var3 = var2 ? this.noTeleportPlayers.add(var1) : this.noTeleportPlayers.remove(var1);
         if (var3) {
            this.method_80();
         }
      }
   }

   public synchronized boolean isSharedSingleMode() {
      return this.sharedSingleMode;
   }

   public synchronized void setSharedSingleMode(boolean var1) {
      if (this.sharedSingleMode != var1) {
         this.sharedSingleMode = var1;
         this.method_80();
      }
   }

   public boolean isPlayerDisabled(UUID var1) {
      return var1 != null && this.disabledPlayers.contains(var1);
   }

   public synchronized void setPlayerDisabled(UUID var1, boolean var2) {
      if (var1 != null) {
         boolean var3 = var2 ? this.disabledPlayers.add(var1) : this.disabledPlayers.remove(var1);
         if (var3) {
            this.method_80();
         }
      }
   }

   public synchronized void unbindBorya(UUID var1) {
      if (var1 != null) {
         BoryaMultiplayerData.Profile var2 = this.byOwner.get(var1);
         if (var2 != null && var2.boryaUuid != null) {
            this.ownerByBorya.remove(var2.boryaUuid);
            var2.boryaUuid = null;
            this.method_80();
         }

         this.ownerByBorya.entrySet().removeIf(var1x -> var1.equals(var1x.getValue()));
      }
   }

   public synchronized int getCoopXp() {
      return this.coopXp;
   }

   public synchronized int getCoopLevel() {
      int var1 = 1;

      for (int var2 = 1; var2 < COOP_LEVEL_XP.length; var2++) {
         if (this.coopXp >= COOP_LEVEL_XP[var2]) {
            var1 = var2 + 1;
         }
      }

      return var1;
   }

   public synchronized int addCoopXp(int var1) {
      if (var1 <= 0) {
         return -1;
      }

      int var2 = this.getCoopLevel();
      this.coopXp += var1;
      this.method_80();
      int var3 = this.getCoopLevel();
      return var3 > var2 ? var3 : -1;
   }

   public synchronized void setCustomNick(UUID var1, String var2) {
      BoryaMultiplayerData.Profile var3 = this.byOwner.get(var1);
      if (var3 != null) {
         var3.customNick = var2 != null ? var2.trim() : "";
         this.method_80();
      }
   }

   public synchronized BoryaMultiplayerData.Profile getOrCreateProfile(UUID var1, String var2) {
      if (var1 == null) {
         return null;
      }

      BoryaMultiplayerData.Profile var3 = this.byOwner.get(var1);
      if (var3 != null) {
         if (var2 != null && !var2.isBlank() && !var2.equals(var3.ownerName)) {
            var3.ownerName = var2;
            this.method_80();
         }

         return var3;
      } else {
         HashSet var4 = new HashSet();
         HashSet var5 = new HashSet();
         HashSet var6 = new HashSet();
         HashSet var7 = new HashSet();

         for (BoryaMultiplayerData.Profile var9 : this.byOwner.values()) {
            var4.add(var9.personalityId);
            var5.add(var9.favoriteFoodId);
            var6.add(var9.hobbyId);
            var7.add(var9.furColor);
         }

         int var13 = pickDistinctInt(PERSONALITY_NAMES.length, var4);
         int var14 = pickDistinctInt(HOBBY_NAMES.length, var6);
         String var10 = pickDistinctFood(var5);
         int var11 = this.byOwner.isEmpty() ? 0 : pickDistinctColoredFur(var7);
         BoryaMultiplayerData.Profile var12 = new BoryaMultiplayerData.Profile(var1, var2, null, var13, var10, var14, var11, "");
         this.byOwner.put(var1, var12);
         this.method_80();
         return var12;
      }
   }

   public synchronized void bindBorya(UUID var1, String var2, UUID var3) {
      if (var1 != null && var3 != null) {
         BoryaMultiplayerData.Profile var4 = this.getOrCreateProfile(var1, var2);
         if (var4.boryaUuid != null && !var4.boryaUuid.equals(var3)) {
            this.ownerByBorya.remove(var4.boryaUuid);
         }

         UUID var5 = this.ownerByBorya.put(var3, var1);
         if (var5 != null && !var5.equals(var1)) {
            BoryaMultiplayerData.Profile var6 = this.byOwner.get(var5);
            if (var6 != null && var3.equals(var6.boryaUuid)) {
               var6.boryaUuid = null;
            }
         }

         var4.boryaUuid = var3;
         if (var2 != null && !var2.isBlank()) {
            var4.ownerName = var2;
         }

         this.method_80();
      }
   }

   private static int pickDistinctInt(int var0, Set<Integer> var1) {
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var0; var3++) {
         if (!var1.contains(var3)) {
            var2.add(var3);
         }
      }

      return !var2.isEmpty() ? (Integer)var2.get(RNG.nextInt(var2.size())) : RNG.nextInt(var0);
   }

   public static int pickDistinctColoredFur(Set<Integer> var0) {
      int var1 = FUR_COLOR_NAMES.length;
      ArrayList var2 = new ArrayList();

      for (int var3 = 1; var3 < var1; var3++) {
         if (!var0.contains(var3)) {
            var2.add(var3);
         }
      }

      return !var2.isEmpty() ? (Integer)var2.get(RNG.nextInt(var2.size())) : 1 + RNG.nextInt(Math.max(1, var1 - 1));
   }

   private static String pickDistinctFood(Set<String> var0) {
      ArrayList var1 = new ArrayList();

      for (String[] var5 : FAVORITE_FOODS) {
         if (!var0.contains(var5[0])) {
            var1.add(var5[0]);
         }
      }

      return !var1.isEmpty() ? (String)var1.get(RNG.nextInt(var1.size())) : FAVORITE_FOODS[RNG.nextInt(FAVORITE_FOODS.length)][0];
   }

   public synchronized class_2487 method_75(class_2487 var1, class_7874 var2) {
      class_2499 var3 = new class_2499();

      for (BoryaMultiplayerData.Profile var5 : this.byOwner.values()) {
         class_2487 var6 = new class_2487();
         var6.method_25927("owner", var5.ownerUuid);
         var6.method_10582("ownerName", var5.ownerName != null ? var5.ownerName : "Игрок");
         if (var5.boryaUuid != null) {
            var6.method_25927("borya", var5.boryaUuid);
         }

         var6.method_10569("personality", var5.personalityId);
         var6.method_10582("favoriteFood", var5.favoriteFoodId != null ? var5.favoriteFoodId : FAVORITE_FOODS[0][0]);
         var6.method_10569("hobby", var5.hobbyId);
         var6.method_10569("furColor", var5.furColor);
         if (var5.customNick != null && !var5.customNick.isBlank()) {
            var6.method_10582("customNick", var5.customNick);
         }

         var3.add(var6);
      }

      var1.method_10566("profiles", var3);
      var1.method_10569("coopXp", this.coopXp);
      class_2499 var11 = new class_2499();

      for (String var14 : this.metPairs) {
         class_2487 var7 = new class_2487();
         var7.method_10582("k", var14);
         var11.add(var7);
      }

      var1.method_10566("metPairs", var11);
      class_2499 var13 = new class_2499();

      for (String var17 : this.lockedChests) {
         class_2487 var8 = new class_2487();
         var8.method_10582("k", var17);
         var13.add(var8);
      }

      var1.method_10566("lockedChests", var13);
      class_2499 var16 = new class_2499();

      for (UUID var20 : this.noTeleportPlayers) {
         class_2487 var9 = new class_2487();
         var9.method_25927("u", var20);
         var16.add(var9);
      }

      var1.method_10566("noTeleportPlayers", var16);
      var1.method_10556("sharedSingleMode", this.sharedSingleMode);
      class_2499 var19 = new class_2499();

      for (UUID var22 : this.disabledPlayers) {
         class_2487 var10 = new class_2487();
         var10.method_25927("u", var22);
         var19.add(var10);
      }

      var1.method_10566("disabledPlayers", var19);
      return var1;
   }

   private static BoryaMultiplayerData load(class_2487 var0, class_7874 var1) {
      BoryaMultiplayerData var2 = new BoryaMultiplayerData();
      if (var0 == null) {
         return var2;
      }

      var2.coopXp = var0.method_10550("coopXp");
      var2.sharedSingleMode = var0.method_10577("sharedSingleMode");
      if (var0.method_10573("disabledPlayers", 9)) {
         class_2499 var3 = var0.method_10554("disabledPlayers", 10);

         for (int var4 = 0; var4 < var3.size(); var4++) {
            class_2487 var5 = var3.method_10602(var4);
            if (var5.method_25928("u")) {
               var2.disabledPlayers.add(var5.method_25926("u"));
            }
         }
      }

      if (var0.method_10573("metPairs", 9)) {
         class_2499 var17 = var0.method_10554("metPairs", 10);

         for (int var21 = 0; var21 < var17.size(); var21++) {
            String var25 = var17.method_10602(var21).method_10558("k");
            if (var25 != null && !var25.isBlank()) {
               var2.metPairs.add(var25);
            }
         }
      }

      if (var0.method_10573("lockedChests", 9)) {
         class_2499 var18 = var0.method_10554("lockedChests", 10);

         for (int var22 = 0; var22 < var18.size(); var22++) {
            String var26 = var18.method_10602(var22).method_10558("k");
            if (var26 != null && !var26.isBlank()) {
               var2.lockedChests.add(var26);
            }
         }
      }

      if (var0.method_10573("noTeleportPlayers", 9)) {
         class_2499 var19 = var0.method_10554("noTeleportPlayers", 10);

         for (int var23 = 0; var23 < var19.size(); var23++) {
            class_2487 var27 = var19.method_10602(var23);
            if (var27.method_25928("u")) {
               var2.noTeleportPlayers.add(var27.method_25926("u"));
            }
         }
      }

      if (!var0.method_10573("profiles", 9)) {
         return var2;
      }

      class_2499 var20 = var0.method_10554("profiles", 10);
      BoryaMultiplayerData.Profile var24 = null;
      boolean var28 = false;

      for (int var6 = 0; var6 < var20.size(); var6++) {
         class_2487 var7 = var20.method_10602(var6);
         if (var7.method_25928("owner")) {
            UUID var8 = var7.method_25926("owner");
            String var9 = var7.method_10558("ownerName");
            UUID var10 = var7.method_25928("borya") ? var7.method_25926("borya") : null;
            int var11 = var7.method_10550("personality");
            String var12 = var7.method_10558("favoriteFood").toLowerCase(Locale.ROOT);
            int var13 = var7.method_10550("hobby");
            int var14 = var7.method_10545("furColor") ? var7.method_10550("furColor") : 0;
            String var15 = var7.method_10545("customNick") ? var7.method_10558("customNick") : "";
            BoryaMultiplayerData.Profile var16 = new BoryaMultiplayerData.Profile(var8, var9, var10, var11, var12, var13, var14, var15);
            if (var24 == null) {
               var24 = var16;
            }

            if (var16.furColor == 0) {
               var28 = true;
            }

            var2.byOwner.put(var8, var16);
            if (var10 != null) {
               var2.ownerByBorya.put(var10, var8);
            }
         }
      }

      if (var24 != null && !var28) {
         var24.furColor = 0;
         var2.method_80();
      }

      return var2;
   }

   public static final class Profile {
      public final UUID ownerUuid;
      public String ownerName;
      public UUID boryaUuid;
      public int personalityId;
      public String favoriteFoodId;
      public int hobbyId;
      public int furColor;
      public String customNick;

      public Profile(UUID var1, String var2, UUID var3, int var4, String var5, int var6, int var7, String var8) {
         this.ownerUuid = var1;
         this.ownerName = var2 != null && !var2.isBlank() ? var2 : "Игрок";
         this.boryaUuid = var3;
         this.personalityId = Math.floorMod(var4, BoryaMultiplayerData.PERSONALITY_NAMES.length);
         this.favoriteFoodId = var5 != null && !var5.isBlank() ? var5 : BoryaMultiplayerData.FAVORITE_FOODS[0][0];
         this.hobbyId = Math.floorMod(var6, BoryaMultiplayerData.HOBBY_NAMES.length);
         this.furColor = Math.floorMod(var7, BoryaMultiplayerData.FUR_COLOR_NAMES.length);
         this.customNick = var8 != null ? var8.trim() : "";
      }

      public String displayNick() {
         return this.customNick != null && !this.customNick.isBlank() ? this.customNick : "Боря";
      }

      public String furColorName() {
         return BoryaMultiplayerData.FUR_COLOR_NAMES[Math.floorMod(this.furColor, BoryaMultiplayerData.FUR_COLOR_NAMES.length)];
      }

      public String personalityName() {
         return BoryaMultiplayerData.PERSONALITY_NAMES[Math.floorMod(this.personalityId, BoryaMultiplayerData.PERSONALITY_NAMES.length)];
      }

      public String personalityTrait() {
         return BoryaMultiplayerData.PERSONALITY_TRAITS[Math.floorMod(this.personalityId, BoryaMultiplayerData.PERSONALITY_TRAITS.length)];
      }

      public String hobbyName() {
         return BoryaMultiplayerData.HOBBY_NAMES[Math.floorMod(this.hobbyId, BoryaMultiplayerData.HOBBY_NAMES.length)];
      }

      public String foodDisplayNom() {
         for (String[] var4 : BoryaMultiplayerData.FAVORITE_FOODS) {
            if (var4[0].equals(this.favoriteFoodId)) {
               return var4[1];
            }
         }

         return BoryaMultiplayerData.FAVORITE_FOODS[0][1];
      }

      public String foodDisplayGen() {
         for (String[] var4 : BoryaMultiplayerData.FAVORITE_FOODS) {
            if (var4[0].equals(this.favoriteFoodId)) {
               return var4[2];
            }
         }

         return BoryaMultiplayerData.FAVORITE_FOODS[0][2];
      }
   }
}
