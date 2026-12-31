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
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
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

   public static boolean isProtectedModdedBlock(BlockState var0) {
      if (var0 != null && !var0.isAir()) {
         Block var1 = var0.getBlock();
         Identifier var2 = BuiltInRegistries.BLOCK.getKey(var1);
         if (var2 == null) {
            return false;
         } else {
            String var3 = var2.getNamespace();
            if (HAS_CREATE && "create".equals(var3)) {
               return true;
            } else if (HAS_SOPHISTICATED_BACKPACKS && "sophisticatedbackpacks".equals(var3)) {
               return true;
            } else if (HAS_FARMERS_DELIGHT && "farmersdelight".equals(var3)) {
               String var4 = var2.getPath();
               return FD_PROTECTED_PATHS.contains(var4) || var4.endsWith("_cabinet") || var4.contains("pot") || var4.contains("stove");
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isModdedProtectedItem(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Identifier var1 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         if (var1 == null) {
            return false;
         }

         String var2 = var1.getNamespace();
         return "sophisticatedbackpacks".equals(var2) || "playercollars".equals(var2) || "tacz".equals(var2);
      } else {
         return false;
      }
   }

   public static boolean isModdedFood(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         FoodProperties var1 = (FoodProperties)var0.get(DataComponents.FOOD);
         if (var1 == null) {
            return false;
         }

         Identifier var2 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         if (var2 == null) {
            return false;
         }

         String var3 = var2.getNamespace();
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

   public static InteractionResult onPlayerUseEntity(Player var0, Level var1, InteractionHand var2, Entity var3) {
      if (!(var1 instanceof ServerLevel var4 && var0 instanceof ServerPlayer var5 && var3 instanceof BoryaEntity var6)) {
         return InteractionResult.PASS;
      } else if (var2 == InteractionHand.MAIN_HAND && !var6.погиб() && !var6.вОбмороке()) {
         ItemStack var7 = var5.getItemInHand(var2);
         if (var7.isEmpty()) {
            return InteractionResult.PASS;
         }

         Identifier var8 = BuiltInRegistries.ITEM.getKey(var7.getItem());
         String var9 = var8 != null ? var8.getNamespace() : "";
         if (HAS_PLAYER_COLLARS && "playercollars".equals(var9)) {
            long var14 = var4.getGameTime();
            long var12 = NEXT_COLLAR_LINE_TICK.getOrDefault(var6.getUUID(), 0L);
            if (var14 >= var12 && !var6.неДоРазговоров()) {
               NEXT_COLLAR_LINE_TICK.put(var6.getUUID(), var14 + 1200L);
               PortalAndDimensionHelper.facePointSmoothly(var6, var5.getEyePosition());
               AddonSpeech.speakExact(
                  var6, "Ого, модный ошейник?! Если с колокольчиком и без поводка — я не против!", "удивление", 9, null, var5.getEyePosition()
               );
            }

            return InteractionResult.PASS;
         } else {
            if (isModdedFood(var7) && (var6.getHealth() < var6.getMaxHealth() - 0.5F || var6.meters().value("сытость") < 9.2)) {
               FoodProperties var10 = (FoodProperties)var7.get(DataComponents.FOOD);
               if (var10 != null) {
                  feedBoryaFromStack(var6, var4, var7, var10, var5);
                  return InteractionResult.SUCCESS;
               }
            }

            return InteractionResult.PASS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   public static void tickServer(MinecraftServer var0) {
      if (var0 != null) {
         long var1 = var0.getTickCount();
         if (var1 % 10L == 0L) {
            for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var4 != null
                  && var4.isAlive()
                  && !var4.isRemoved()
                  && !var4.погиб()
                  && !var4.вОбмороке()
                  && var4.level() instanceof ServerLevel var5) {
                  tickSingleBoryaCompat(var4, var5, var5.getGameTime());
               }
            }
         }
      }
   }

   private static void tickSingleBoryaCompat(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      if (var0.isPassenger() && var0.getVehicle() instanceof ServerPlayer var8) {
         var0.getNavigation().stop();
         var0.setTarget(null);
         var0.fallDistance = 0.0F;
         if (var2 >= NEXT_CARRY_LINE_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_CARRY_LINE_TICK.put(var4, var2 + 800L);
            AddonSpeech.speakExact(var0, "Мурр, на ручках так удобно! Только смотри не урони меня!", "радость", 9, null, var8.getEyePosition());
         }
      } else {
         if ((HAS_FARMERS_DELIGHT || HAS_CREATE) && var2 >= NEXT_FD_EAT_TICK.getOrDefault(var4, 0L)) {
            NEXT_FD_EAT_TICK.put(var4, var2 + 100L);
            if (var0.meters().value("сытость") < 6.0 || var0.getHealth() < var0.getMaxHealth() * 0.65F) {
               tryEatModdedFoodFromBag(var0, var1);
            }
         }

         if (HAS_FARMERS_DELIGHT && var2 >= NEXT_FD_COMMENT_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_FD_COMMENT_TICK.put(var4, var2 + 2400L);
            if (hasNearbyFdCookware(var1, var0.blockPosition(), 6)) {
               ServerPlayer var5 = findNearestPlayer(var1, var0, 14.0);
               if (var5 != null) {
                  AddonSpeech.speakExact(var0, "Ммм, как вкусно пахнет из котелка! Останется тарелочка и для меня?", "радость", 9, null, var5.getEyePosition());
               }
            }
         }

         if (HAS_SOPHISTICATED_BACKPACKS && var2 >= NEXT_BACKPACK_LINE_TICK.getOrDefault(var4, 0L) && !var0.неДоРазговоров()) {
            NEXT_BACKPACK_LINE_TICK.put(var4, var2 + 4800L);
            ServerPlayer var7 = findNearestPlayer(var1, var0, 8.0);
            if (var7 != null && holdsNamespace(var7, "sophisticatedbackpacks")) {
               AddonSpeech.speakExact(
                  var0, "Ого, какой вместительный рюкзак! Туда, наверное, целый склад рыбы влезет!", "удивление", 6, null, var7.getEyePosition()
               );
            }
         }
      }
   }

   private static void tryEatModdedFoodFromBag(BoryaEntity var0, ServerLevel var1) {
      if (!CoreBugFixHooks.isAnimatedEating(var0) && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         Container var2 = var0.bag();
         if (var2 != null) {
            for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
               ItemStack var4 = var2.getItem(var3);
               if (isModdedFood(var4)) {
                  FoodProperties var5 = (FoodProperties)var4.get(DataComponents.FOOD);
                  if (var5 != null) {
                     CoreBugFixHooks.startAnimatedEat(var0, var1, var3, false, null, null);
                     return;
                  }
               }
            }
         }
      }
   }

   private static void feedBoryaFromStack(BoryaEntity var0, ServerLevel var1, ItemStack var2, FoodProperties var3, ServerPlayer var4) {
      int var5 = Math.max(2, var3.comp_2491());
      double var6 = var0.meters().value("сытость");
      var0.meters().set("сытость", Math.min(10.0, var6 + var5 * 0.5));
      var0.heal(Math.max(1.5F, var5 * 0.65F));
      var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.35));
      ItemStack var8 = var3.comp_2794().<ItemStack>map(ItemStack::copy).orElse(ItemStack.EMPTY);
      if (var4 == null || !var4.getAbilities().instabuild) {
         var2.shrink(1);
         if (!var8.isEmpty()) {
            if (var4 != null) {
               if (!var4.getInventory().add(var8)) {
                  var4.drop(var8, false);
               }
            } else {
               AddonBoryaState.stowOrDrop(var0, var8);
            }
         }
      }

      var1.playSound(null, var0.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.05F);
      var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.0, var0.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
      if (var4 != null && !var0.неДоРазговоров()) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var4.getEyePosition());
         AddonSpeech.speakExact(var0, "Омномном!! Это было обалденно вкусно, спасибо!", "радость", 9, null, var4.getEyePosition());
      }
   }

   private static boolean hasNearbyFdCookware(ServerLevel var0, BlockPos var1, int var2) {
      for (int var3 = -var2; var3 <= var2; var3++) {
         for (int var4 = -var2; var4 <= var2; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               BlockPos var6 = var1.offset(var3, var5, var4);
               if (var0.isLoaded(var6)) {
                  Identifier var7 = BuiltInRegistries.BLOCK.getKey(var0.getBlockState(var6).getBlock());
                  if (var7 != null
                     && "farmersdelight".equals(var7.getNamespace())
                     && ("cooking_pot".equals(var7.getPath()) || "skillet".equals(var7.getPath()))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean holdsNamespace(ServerPlayer var0, String var1) {
      Identifier var2 = BuiltInRegistries.ITEM.getKey(var0.getMainHandItem().getItem());
      Identifier var3 = BuiltInRegistries.ITEM.getKey(var0.getOffhandItem().getItem());
      return var2 != null && var1.equals(var2.getNamespace()) || var3 != null && var1.equals(var3.getNamespace());
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      ServerPlayer var6 = null;

      for (ServerPlayer var8 : var0.players()) {
         if (!var8.isSpectator()) {
            double var9 = var8.distanceToSqr(var1);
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
