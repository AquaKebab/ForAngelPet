package com.boryaaddon.compat;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4174;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.server.MinecraftServer;

public final class BoryaModCompatHelper {
   public static final boolean HAS_TACZ = FabricLoader.getInstance().isModLoaded("tacz");
   public static final boolean HAS_FARMERS_DELIGHT = FabricLoader.getInstance().isModLoaded("farmersdelight");
   public static final boolean HAS_CREATE = FabricLoader.getInstance().isModLoaded("create");
   public static final boolean HAS_CARRY_ON = FabricLoader.getInstance().isModLoaded("carryon");
   public static final boolean HAS_SOPHISTICATED_BACKPACKS = FabricLoader.getInstance().isModLoaded("sophisticatedbackpacks");
   public static final boolean HAS_PLAYER_COLLARS = FabricLoader.getInstance().isModLoaded("playercollars");
   public static final boolean HAS_JADE = FabricLoader.getInstance().isModLoaded("jade");
   public static final boolean HAS_MODMENU = FabricLoader.getInstance().isModLoaded("modmenu");
   public static final boolean HAS_VIVECRAFT = FabricLoader.getInstance().isModLoaded("vivecraft");
   private static final Set<String> FD_PROTECTED_PATHS = Set.of(
      "cooking_pot",
      "skillet",
      "cutting_board",
      "stove",
      "basket",
      "oak_cabinet",
      "spruce_cabinet",
      "birch_cabinet",
      "jungle_cabinet",
      "acacia_cabinet",
      "dark_oak_cabinet",
      "mangrove_cabinet",
      "cherry_cabinet",
      "bamboo_cabinet",
      "crimson_cabinet",
      "warped_cabinet",
      "canvas_rug",
      "tatami",
      "full_tatami_mat",
      "half_tatami_mat",
      "rope",
      "safety_net"
   );
   private static final Map<UUID, Long> NEXT_FD_EAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_FD_COMMENT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CARRY_LINE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_COLLAR_LINE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_BACKPACK_LINE_TICK = new ConcurrentHashMap<>();
   private static volatile boolean vrReflectInit;
   private static volatile Method vrInstanceMethod;
   private static volatile Method vrIsActiveMethod;

   private BoryaModCompatHelper() {
   }

   public static void clearAll() {
      NEXT_FD_EAT_TICK.clear();
      NEXT_FD_COMMENT_TICK.clear();
      NEXT_CARRY_LINE_TICK.clear();
      NEXT_COLLAR_LINE_TICK.clear();
      NEXT_BACKPACK_LINE_TICK.clear();
   }

   public static boolean isProtectedModdedBlock(class_2680 var0) {
      if (var0 != null && !var0.method_26215()) {
         class_2248 var1 = var0.method_26204();
         class_2960 var2 = class_7923.field_41175.method_10221(var1);
         if (var2 == null) {
            return false;
         } else {
            String var3 = var2.method_12836();
            if (HAS_CREATE && "create".equals(var3)) {
               return true;
            } else if (HAS_SOPHISTICATED_BACKPACKS && "sophisticatedbackpacks".equals(var3)) {
               return true;
            } else if (HAS_FARMERS_DELIGHT && "farmersdelight".equals(var3)) {
               String var4 = var2.method_12832();
               return FD_PROTECTED_PATHS.contains(var4) || var4.endsWith("_cabinet") || var4.contains("pot") || var4.contains("stove");
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isModdedProtectedItem(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_2960 var1 = class_7923.field_41178.method_10221(var0.method_7909());
         if (var1 == null) {
            return false;
         }

         String var2 = var1.method_12836();
         return "sophisticatedbackpacks".equals(var2) || "playercollars".equals(var2) || "tacz".equals(var2);
      } else {
         return false;
      }
   }

   public static boolean isModdedFood(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_4174 var1 = (class_4174)var0.method_57824(class_9334.field_50075);
         if (var1 == null) {
            return false;
         }

         class_2960 var2 = class_7923.field_41178.method_10221(var0.method_7909());
         if (var2 == null) {
            return false;
         }

         String var3 = var2.method_12836();
         return "farmersdelight".equals(var3) || "create".equals(var3);
      } else {
         return false;
      }
   }

   public static boolean isClientInVr() {
      if (!HAS_VIVECRAFT) {
         return false;
      }

      try {
         if (!vrReflectInit) {
            vrReflectInit = true;
            Class var0 = Class.forName("org.vivecraft.api.client.VRClientAPI");
            vrInstanceMethod = var0.getMethod("instance");
            vrIsActiveMethod = var0.getMethod("isVRActive");
         }

         if (vrInstanceMethod != null && vrIsActiveMethod != null) {
            Object var2 = vrInstanceMethod.invoke(null);
            if (var2 != null) {
               return Boolean.TRUE.equals(vrIsActiveMethod.invoke(var2));
            }
         }
      } catch (Throwable var1) {
      }

      return false;
   }

   public static class_1269 onPlayerUseEntity(class_1657 var0, class_1937 var1, class_1268 var2, class_1297 var3) {
      if (!(var1 instanceof class_3218 var4 && var0 instanceof class_3222 var5 && var3 instanceof BoryaEntity var6)) {
         return class_1269.field_5811;
      } else if (var2 == class_1268.field_5808 && !var6.погиб() && !var6.вОбмороке()) {
         class_1799 var7 = var5.method_5998(var2);
         if (var7.method_7960()) {
            return class_1269.field_5811;
         }

         class_2960 var8 = class_7923.field_41178.method_10221(var7.method_7909());
         String var9 = var8 != null ? var8.method_12836() : "";
         if (HAS_PLAYER_COLLARS && "playercollars".equals(var9)) {
            long var14 = var4.method_8510();
            long var12 = NEXT_COLLAR_LINE_TICK.getOrDefault(var6.method_5667(), 0L);
            if (var14 >= var12 && !var6.неДоРазговоров()) {
               NEXT_COLLAR_LINE_TICK.put(var6.method_5667(), var14 + 1200L);
               PortalAndDimensionHelper.facePointSmoothly(var6, var5.method_33571());
               AddonSpeech.speakExact(
                  var6, "Ого, модный ошейник?! Если с колокольчиком и без поводка — я не против!", "удивление", 9, null, var5.method_33571()
               );
            }

            return class_1269.field_5811;
         } else {
            if (isModdedFood(var7) && (var6.method_6032() < var6.method_6063() - 0.5F || var6.meters().value("сытость") < 9.2)) {
               class_4174 var10 = (class_4174)var7.method_57824(class_9334.field_50075);
               if (var10 != null) {
                  feedBoryaFromStack(var6, var4, var7, var10, var5);
                  return class_1269.field_5812;
               }
            }

            return class_1269.field_5811;
         }
      } else {
         return class_1269.field_5811;
      }
   }

   public static void tickServer(MinecraftServer var0) {
      if (var0 != null) {
         long var1 = var0.method_3780();
         if (var1 % 10L == 0L) {
            for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var4 != null
                  && var4.method_5805()
                  && !var4.method_31481()
                  && !var4.погиб()
                  && !var4.вОбмороке()
                  && var4.method_37908() instanceof class_3218 var5) {
                  tickSingleBoryaCompat(var4, var5, var5.method_8510());
               }
            }
         }
      }
   }

   private static void tickSingleBoryaCompat(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      if (var0.method_5765() && var0.method_5854() instanceof class_3222 var8) {
         var0.method_5942().method_6340();
         var0.method_5980(null);
         var0.field_6017 = 0.0F;
         if (var2 >= NEXT_CARRY_LINE_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_CARRY_LINE_TICK.put(var4, var2 + 800L);
            AddonSpeech.speakExact(var0, "Мурр, на ручках так удобно! Только смотри не урони меня!", "радость", 9, null, var8.method_33571());
         }
      } else {
         if ((HAS_FARMERS_DELIGHT || HAS_CREATE) && var2 >= NEXT_FD_EAT_TICK.getOrDefault(var4, 0L)) {
            NEXT_FD_EAT_TICK.put(var4, var2 + 100L);
            if (var0.meters().value("сытость") < 6.0 || var0.method_6032() < var0.method_6063() * 0.65F) {
               tryEatModdedFoodFromBag(var0, var1);
            }
         }

         if (HAS_FARMERS_DELIGHT && var2 >= NEXT_FD_COMMENT_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_FD_COMMENT_TICK.put(var4, var2 + 2400L);
            if (hasNearbyFdCookware(var1, var0.method_24515(), 6)) {
               class_3222 var5 = findNearestPlayer(var1, var0, 14.0);
               if (var5 != null) {
                  AddonSpeech.speakExact(var0, "Ммм, как вкусно пахнет из котелка! Останется тарелочка и для меня?", "радость", 9, null, var5.method_33571());
               }
            }
         }

         if (HAS_SOPHISTICATED_BACKPACKS && var2 >= NEXT_BACKPACK_LINE_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_BACKPACK_LINE_TICK.put(var4, var2 + 4800L);
            class_3222 var7 = findNearestPlayer(var1, var0, 8.0);
            if (var7 != null && holdsNamespace(var7, "sophisticatedbackpacks")) {
               AddonSpeech.speakExact(
                  var0, "Ого, какой вместительный рюкзак! Туда, наверное, целый склад рыбы влезет!", "удивление", 6, null, var7.method_33571()
               );
            }
         }
      }
   }

   private static void tryEatModdedFoodFromBag(BoryaEntity var0, class_3218 var1) {
      if (!CoreBugFixHooks.isAnimatedEating(var0) && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         class_1263 var2 = var0.bag();
         if (var2 != null) {
            for (int var3 = 0; var3 < var2.method_5439(); var3++) {
               class_1799 var4 = var2.method_5438(var3);
               if (isModdedFood(var4)) {
                  class_4174 var5 = (class_4174)var4.method_57824(class_9334.field_50075);
                  if (var5 != null) {
                     CoreBugFixHooks.startAnimatedEat(var0, var1, var3, false, null, null);
                     return;
                  }
               }
            }
         }
      }
   }

   private static void feedBoryaFromStack(BoryaEntity var0, class_3218 var1, class_1799 var2, class_4174 var3, class_3222 var4) {
      int var5 = Math.max(2, var3.comp_2491());
      double var6 = var0.meters().value("сытость");
      var0.meters().set("сытость", Math.min(10.0, var6 + var5 * 0.5));
      var0.method_6025(Math.max(1.5F, var5 * 0.65F));
      var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.35));
      class_1799 var8 = var3.comp_2794().<class_1799>map(class_1799::method_7972).orElse(class_1799.field_8037);
      if (var4 == null || !var4.method_31549().field_7477) {
         var2.method_7934(1);
         if (!var8.method_7960()) {
            if (var4 != null) {
               if (!var4.method_31548().method_7394(var8)) {
                  var4.method_7328(var8, false);
               }
            } else {
               AddonBoryaState.stowOrDrop(var0, var8);
            }
         }
      }

      var1.method_8396(null, var0.method_24515(), class_3417.field_20614, class_3419.field_15254, 0.8F, 1.05F);
      var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 5, 0.3, 0.3, 0.3, 0.02);
      if (var4 != null && !var0.неДоРазговоров()) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var4.method_33571());
         AddonSpeech.speakExact(var0, "Омномном!! Это было обалденно вкусно, спасибо!", "радость", 9, null, var4.method_33571());
      }
   }

   private static boolean hasNearbyFdCookware(class_3218 var0, class_2338 var1, int var2) {
      for (int var3 = -var2; var3 <= var2; var3++) {
         for (int var4 = -var2; var4 <= var2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               class_2338 var6 = var1.method_10069(var3, var5, var4);
               if (var0.method_8477(var6)) {
                  class_2960 var7 = class_7923.field_41175.method_10221(var0.method_8320(var6).method_26204());
                  if (var7 != null
                     && "farmersdelight".equals(var7.method_12836())
                     && ("cooking_pot".equals(var7.method_12832()) || "skillet".equals(var7.method_12832()))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean holdsNamespace(class_3222 var0, String var1) {
      class_2960 var2 = class_7923.field_41178.method_10221(var0.method_6047().method_7909());
      class_2960 var3 = class_7923.field_41178.method_10221(var0.method_6079().method_7909());
      return var2 != null && var1.equals(var2.method_12836()) || var3 != null && var1.equals(var3.method_12836());
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      class_3222 var6 = null;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325()) {
            double var9 = var8.method_5858(var1);
            if (var9 < var4) {
               var4 = var9;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   public static List<BoryaModCompatHelper.CompatEntry> getCompatEntries() {
      ArrayList var0 = new ArrayList();
      var0.add(new BoryaModCompatHelper.CompatEntry("TaCZ: Refabricated", HAS_TACZ, "стрельба, перезарядка, прицеливание"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Farmer's Delight", HAS_FARMERS_DELIGHT, "еда из мода и защита кухонных блоков"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Create", HAS_CREATE, "защита механизмов и еда из мода"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Carry On", HAS_CARRY_ON, "реакция и пауза ИИ при ношении"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Sophisticated Backpacks", HAS_SOPHISTICATED_BACKPACKS, "защита рюкзаков и диалоги"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Player Collars", HAS_PLAYER_COLLARS, "реакция на ошейники"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Jade", HAS_JADE, "подробный статус Бори при наведении"));
      var0.add(new BoryaModCompatHelper.CompatEntry("ModMenu", HAS_MODMENU, "экран настроек в списке модов"));
      var0.add(new BoryaModCompatHelper.CompatEntry("Vivecraft (VR)", HAS_VIVECRAFT, "распознавание VR-шлема"));
      return var0;
   }

   public record CompatEntry(String name, boolean loaded, String desc) {
   }
}
