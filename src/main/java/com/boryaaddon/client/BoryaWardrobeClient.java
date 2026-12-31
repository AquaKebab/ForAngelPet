package com.boryaaddon.client;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.network.BoryaUpdate28Network;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_156;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

public final class BoryaWardrobeClient {
   public static final int MASK_SCARF = 1;
   public static final int MASK_BEANIE = 2;
   public static final int MASK_BELL = 4;
   public static final int MASK_TAIL = 8;
   public static final int MASK_GLASSES = 16;
   public static final int MASK_BACKPACK = 32;
   public static final int MASK_BELT = 64;
   public static final int MASK_MITTENS = 128;
   public static final int MASK_SALMON = 256;
   public static final int MASK_WINGS = 512;
   public static final int BACK_SLOT_MASK = 32;
   public static final int ALL_GARMENTS_MASK = 511;
   public static final int ALL_MASK = 511;
   public static final int EXTRA_HOODIE = 1;
   public static final int EXTRA_SWEATER = 2;
   public static final int EXTRA_CAPE = 4;
   public static final int EXTRA_HEADPHONES = 8;
   public static final int EXTRA_CROWN = 16;
   public static final int EXTRA_BOW = 32;
   public static final int EXTRA_BERET = 64;
   public static final int EXTRA_BOOTS = 128;
   public static final int EXTRA_BOWTIE = 256;
   public static final int ALL_EXTRA_MASK = 511;
   public static final int EXTRA_HEADGEAR_MASK = 88;
   public static final int EXTRA_TORSO_MASK = 3;
   public static final int PALETTE_SHIFT = 10;
   public static final int PALETTE_MASK = 15360;
   public static final int FLAG_V2_MIGRATED = 16384;
   public static final int FLAG_USER_EDITED = 32768;
   public static final int VALID_MASK = 65535;
   public static final int DEFAULT_MASK = 16397;
   public static final String[] PALETTE_NAMES = new String[]{
      "Рубиновый",
      "Сакура",
      "Небесный",
      "Изумрудный",
      "Фиалковый",
      "Янтарный",
      "Обсидиан",
      "Мятный",
      "Золотой",
      "Снежный",
      "Киберпанк",
      "Кофейный",
      "Лавовый",
      "Солнечный",
      "Индиго",
      "Персиковый"
   };
   public static final int[] PALETTE_PRIMARY = new int[]{
      12199984, 15899573, 3710184, 2659414, 8277202, 15105570, 2499120, 3327144, 14856748, 14477554, 14558352, 7489580, 3550256, 15914038, 2374274, 15893606
   };
   public static final int[] PALETTE_SECONDARY = new int[]{
      9378851, 14054291, 2256816, 1665339, 5845152, 12081426, 1446685, 2004094, 11698710, 10927568, 10359910, 5123610, 2235166, 13018648, 1451352, 13131332
   };
   public static final int[] PALETTE_ACCENT = new int[]{
      15778906,
      16773878,
      15004927,
      15781480,
      14995199,
      16773844,
      12216575,
      15532025,
      9313842,
      6863103,
      3076840,
      15252604,
      16738336,
      3027516,
      13163775,
      16773340
   };
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path EXTRA_CFG_PATH = FabricLoader.getInstance().getConfigDir().resolve("borya_wardrobe_extra.json");
   public static volatile int outfitMask = 16397;
   public static volatile int extraMask = 0;
   private static volatile boolean extraLoaded = false;
   private static volatile boolean hasUserExtra = false;
   private static final BoryaWardrobeClient.SavedSlot[] SAVED_SLOTS = new BoryaWardrobeClient.SavedSlot[]{
      new BoryaWardrobeClient.SavedSlot(), new BoryaWardrobeClient.SavedSlot(), new BoryaWardrobeClient.SavedSlot()
   };
   private static final Map<String, BoryaWardrobeClient.PieceTransform> CUSTOM_TRANSFORMS = new ConcurrentHashMap<>();
   private static final Map<Integer, BoryaWardrobeClient.ClothingPhysics> STATES = new ConcurrentHashMap<>();

   private BoryaWardrobeClient() {
   }

   public static void clearAll() {
      outfitMask = 16397;
      STATES.clear();
      loadExtraConfig();
   }

   public static synchronized void loadExtraConfig() {
      if (!extraLoaded) {
         extraLoaded = true;

         try {
            if (Files.isRegularFile(EXTRA_CFG_PATH)) {
               String var0 = Files.readString(EXTRA_CFG_PATH, StandardCharsets.UTF_8);
               BoryaWardrobeClient.ExtraConfigJson var1 = (BoryaWardrobeClient.ExtraConfigJson)GSON.fromJson(var0, BoryaWardrobeClient.ExtraConfigJson.class);
               if (var1 != null) {
                  extraMask = var1.extraMask & 511;
                  hasUserExtra = var1.hasUserExtra;
                  if (var1.slots != null) {
                     for (int var2 = 0; var2 < Math.min(3, var1.slots.length); var2++) {
                        if (var1.slots[var2] != null) {
                           SAVED_SLOTS[var2] = new BoryaWardrobeClient.SavedSlot(
                              var1.slots[var2].baseMask, var1.slots[var2].extraMask, var1.slots[var2].palette, var1.slots[var2].occupied
                           );
                        }
                     }
                  }

                  CUSTOM_TRANSFORMS.clear();
                  if (var1.transforms != null) {
                     for (Entry var3 : var1.transforms.entrySet()) {
                        if (var3.getKey() != null && var3.getValue() != null) {
                           BoryaWardrobeClient.PieceTransform var4 = clampTransform((BoryaWardrobeClient.PieceTransform)var3.getValue());
                           if (!var4.isDefault()) {
                              CUSTOM_TRANSFORMS.put((String)var3.getKey(), var4);
                           }
                        }
                     }
                  }
               }
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static synchronized void saveExtraConfig() {
      extraLoaded = true;

      try {
         Files.createDirectories(EXTRA_CFG_PATH.getParent());
         BoryaWardrobeClient.ExtraConfigJson var0 = new BoryaWardrobeClient.ExtraConfigJson();
         var0.extraMask = extraMask & 511;
         var0.hasUserExtra = hasUserExtra;

         for (int var1 = 0; var1 < 3; var1++) {
            var0.slots[var1] = new BoryaWardrobeClient.SavedSlot(
               SAVED_SLOTS[var1].baseMask, SAVED_SLOTS[var1].extraMask, SAVED_SLOTS[var1].palette, SAVED_SLOTS[var1].occupied
            );
         }

         var0.transforms = new HashMap<>();

         for (Entry var2 : CUSTOM_TRANSFORMS.entrySet()) {
            if (var2.getKey() != null && var2.getValue() != null && !((BoryaWardrobeClient.PieceTransform)var2.getValue()).isDefault()) {
               var0.transforms.put((String)var2.getKey(), ((BoryaWardrobeClient.PieceTransform)var2.getValue()).copy());
            }
         }

         Files.writeString(EXTRA_CFG_PATH, GSON.toJson(var0), StandardCharsets.UTF_8);
      } catch (Throwable var3) {
      }
   }

   private static BoryaWardrobeClient.PieceTransform clampTransform(BoryaWardrobeClient.PieceTransform var0) {
      if (var0 == null) {
         return new BoryaWardrobeClient.PieceTransform();
      }

      float var1 = Float.isFinite(var0.ox) ? class_3532.method_15363(var0.ox, -8.0F, 8.0F) : 0.0F;
      float var2 = Float.isFinite(var0.oy) ? class_3532.method_15363(var0.oy, -8.0F, 8.0F) : 0.0F;
      float var3 = Float.isFinite(var0.oz) ? class_3532.method_15363(var0.oz, -8.0F, 8.0F) : 0.0F;
      float var4 = Float.isFinite(var0.rx) ? class_3532.method_15363(var0.rx, -90.0F, 90.0F) : 0.0F;
      float var5 = Float.isFinite(var0.ry) ? class_3532.method_15363(var0.ry, -90.0F, 90.0F) : 0.0F;
      float var6 = Float.isFinite(var0.rz) ? class_3532.method_15363(var0.rz, -90.0F, 90.0F) : 0.0F;
      float var7 = Float.isFinite(var0.scale) ? class_3532.method_15363(var0.scale, 0.5F, 1.6F) : 1.0F;
      return new BoryaWardrobeClient.PieceTransform(var1, var2, var3, var4, var5, var6, var7);
   }

   public static BoryaWardrobeClient.PieceTransform getTransform(String var0) {
      if (var0 == null) {
         return null;
      }

      if (!extraLoaded) {
         loadExtraConfig();
      }

      BoryaWardrobeClient.PieceTransform var1 = CUSTOM_TRANSFORMS.get(var0);
      return var1 != null && !var1.isDefault() ? var1 : null;
   }

   public static BoryaWardrobeClient.PieceTransform getTransformOrDefault(String var0) {
      BoryaWardrobeClient.PieceTransform var1 = getTransform(var0);
      return var1 != null ? var1.copy() : new BoryaWardrobeClient.PieceTransform();
   }

   public static boolean hasCustomTransform(String var0) {
      return getTransform(var0) != null;
   }

   public static void setTransform(String var0, BoryaWardrobeClient.PieceTransform var1, boolean var2) {
      if (var0 != null) {
         if (!extraLoaded) {
            loadExtraConfig();
         }

         BoryaWardrobeClient.PieceTransform var3 = clampTransform(var1);
         if (var3.isDefault()) {
            CUSTOM_TRANSFORMS.remove(var0);
         } else {
            CUSTOM_TRANSFORMS.put(var0, var3);
         }

         if (var2) {
            saveExtraConfig();
         }
      }
   }

   public static void resetTransform(String var0) {
      if (var0 != null) {
         CUSTOM_TRANSFORMS.remove(var0);
         saveExtraConfig();
      }
   }

   public static void resetAllTransforms() {
      CUSTOM_TRANSFORMS.clear();
      saveExtraConfig();
   }

   public static Map<String, BoryaWardrobeClient.PieceTransform> snapshotTransforms() {
      if (!extraLoaded) {
         loadExtraConfig();
      }

      HashMap var0 = new HashMap();

      for (Entry var2 : CUSTOM_TRANSFORMS.entrySet()) {
         if (var2.getKey() != null && var2.getValue() != null && !((BoryaWardrobeClient.PieceTransform)var2.getValue()).isDefault()) {
            var0.put((String)var2.getKey(), ((BoryaWardrobeClient.PieceTransform)var2.getValue()).copy());
         }
      }

      return var0;
   }

   public static void restoreTransforms(Map<String, BoryaWardrobeClient.PieceTransform> var0) {
      CUSTOM_TRANSFORMS.clear();
      if (var0 != null) {
         for (Entry var2 : var0.entrySet()) {
            if (var2.getKey() != null && var2.getValue() != null) {
               BoryaWardrobeClient.PieceTransform var3 = clampTransform((BoryaWardrobeClient.PieceTransform)var2.getValue());
               if (!var3.isDefault()) {
                  CUSTOM_TRANSFORMS.put((String)var2.getKey(), var3);
               }
            }
         }
      }

      saveExtraConfig();
   }

   public static int getEffectiveGarmentsMask() {
      int var0 = outfitMask & 65535;
      class_310 var1 = class_310.method_1551();
      boolean var2 = var1 != null && var1.field_1755 instanceof BoryaWardrobeScreen;
      return !var2 && !BoryaDiaryClient.betaEnabled && (var0 & 32768) == 0 && !hasUserExtra ? var0 & 8 : var0 & 511 & -513;
   }

   public static int getRawGarmentsMask() {
      return outfitMask & 511 & -513;
   }

   public static int getEffectiveExtraMask() {
      if (!extraLoaded) {
         loadExtraConfig();
      }

      int var0 = outfitMask & 65535;
      class_310 var1 = class_310.method_1551();
      boolean var2 = var1 != null && var1.field_1755 instanceof BoryaWardrobeScreen;
      return !var2 && !BoryaDiaryClient.betaEnabled && (var0 & 32768) == 0 && !hasUserExtra ? 0 : extraMask & 511;
   }

   public static int getPaletteIndex() {
      return outfitMask >>> 10 & 15;
   }

   public static int getPrimaryColor() {
      return PALETTE_PRIMARY[getPaletteIndex()];
   }

   public static int getSecondaryColor() {
      return PALETTE_SECONDARY[getPaletteIndex()];
   }

   public static int getAccentColor() {
      return PALETTE_ACCENT[getPaletteIndex()];
   }

   public static boolean isWardrobeActive() {
      return getEffectiveGarmentsMask() != 0 || getEffectiveExtraMask() != 0;
   }

   public static boolean hasPiece(int var0) {
      return (var0 & 512) != 0 ? false : (getEffectiveGarmentsMask() & var0) != 0;
   }

   public static boolean hasExtra(int var0) {
      return (getEffectiveExtraMask() & var0 & 511) != 0;
   }

   public static void onOutfitSyncPacket(BoryaPetNetwork.OutfitSyncPayload var0) {
      if (var0 != null) {
         int var1 = var0.outfitMask() & 65535;
         if ((var1 & 16384) == 0) {
            var1 = var1 & 7 | 8 | 16384;
         }

         var1 &= -513;
         outfitMask = var1;
         if (var0.openScreen()) {
            class_310 var2 = class_310.method_1551();
            if (var2 != null && var2.field_1724 != null) {
               var2.method_1507(new BoryaWardrobeScreen());
            }
         }
      }
   }

   public static void onWardrobeExtraSync(int var0) {
      loadExtraConfig();
      extraMask = var0 & 511;
      hasUserExtra = extraMask != 0 || hasUserExtra;
      saveExtraConfig();
   }

   public static void syncLocalExtraOnJoin() {
      loadExtraConfig();
      if (extraMask != 0 && ClientPlayNetworking.canSend(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaUpdate28Network.WardrobeExtraSyncPayload(extraMask & 511));
      }
   }

   public static void sendTogglePiece(int var0) {
      int var1 = var0 & 511 & -513;
      if (var1 != 0) {
         int var2 = getEffectiveGarmentsMask();
         int var3 = getEffectiveExtraMask();
         boolean var4 = (var2 & var1) == 0;
         int var5 = var4 ? var2 | var1 : var2 & ~var1;
         int var6 = var3;
         if (var4) {
            if (var1 == 2) {
               var6 &= -89;
            } else if (var1 == 32) {
               var6 &= -5;
            }
         }

         sendSetFullOutfit(var5, var6, getPaletteIndex());
      }
   }

   public static void sendToggleExtra(int var0) {
      int var1 = var0 & 511;
      if (var1 != 0) {
         int var2 = getEffectiveGarmentsMask();
         int var3 = getEffectiveExtraMask();
         boolean var4 = (var3 & var1) == 0;
         int var5 = var4 ? var3 | var1 : var3 & ~var1;
         int var6 = var2;
         if (var4) {
            if ((var1 & 88) != 0) {
               var5 = var5 & -89 | var1;
               var6 &= -3;
            } else if ((var1 & 3) != 0) {
               var5 = var5 & -4 | var1;
            } else if (var1 == 4) {
               var6 &= -33;
            }
         }

         sendSetFullOutfit(var6, var5, getPaletteIndex());
      }
   }

   private static int sanitizeBackSlot(int var0, int var1) {
      return var0 & 511 & -513;
   }

   public static void sendSetGarments(int var0) {
      int var1 = sanitizeBackSlot(var0, 32);
      int var2 = outfitMask & 15360;
      sendRawMask(var1 | var2 | 16384 | 32768);
   }

   public static void sendSetPalette(int var0) {
      int var1 = (class_3532.method_15340(var0, 0, PALETTE_NAMES.length - 1) & 15) << 10;
      int var2 = getEffectiveGarmentsMask();
      sendRawMask(var2 | var1 | 16384 | 32768);
   }

   public static void sendApplyPreset(int var0, int var1) {
      sendSetFullOutfit(var0, 0, var1);
   }

   public static void sendSetFullOutfit(int var0, int var1, int var2) {
      int var3 = sanitizeBackSlot(var0, 32);
      int var4 = var1 & 511;
      if ((var4 & 88) != 0) {
         var3 &= -3;
      }

      if ((var4 & 4) != 0) {
         var3 &= -33;
      }

      int var5 = (class_3532.method_15340(var2, 0, PALETTE_NAMES.length - 1) & 15) << 10;
      sendRawMask(var3 | var5 | 16384 | 32768);
      loadExtraConfig();
      extraMask = var4;
      hasUserExtra = true;
      saveExtraConfig();
      if (ClientPlayNetworking.canSend(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaUpdate28Network.WardrobeExtraSyncPayload(var4));
      }
   }

   public static void sendSetMask(int var0) {
      if ((var0 & 31744) != 0) {
         sendRawMask(var0 | 16384 | 32768);
      } else {
         sendSetGarments(var0);
      }
   }

   private static void sendRawMask(int var0) {
      int var1 = var0 & 65535 & -513 | 16384 | 32768;
      outfitMask = var1;
      if (ClientPlayNetworking.canSend(BoryaPetNetwork.SetOutfitPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaPetNetwork.SetOutfitPayload(var1));
      }
   }

   public static BoryaWardrobeClient.SavedSlot getSavedSlot(int var0) {
      loadExtraConfig();
      return var0 >= 0 && var0 < SAVED_SLOTS.length ? SAVED_SLOTS[var0] : new BoryaWardrobeClient.SavedSlot();
   }

   public static void saveCurrentToSlot(int var0) {
      loadExtraConfig();
      if (var0 >= 0 && var0 < SAVED_SLOTS.length) {
         SAVED_SLOTS[var0] = new BoryaWardrobeClient.SavedSlot(getEffectiveGarmentsMask(), getEffectiveExtraMask(), getPaletteIndex(), true);
         saveExtraConfig();
      }
   }

   public static boolean applySavedSlot(int var0) {
      loadExtraConfig();
      if (var0 >= 0 && var0 < SAVED_SLOTS.length) {
         BoryaWardrobeClient.SavedSlot var1 = SAVED_SLOTS[var0];
         if (var1 != null && var1.occupied) {
            sendSetFullOutfit(var1.baseMask, var1.extraMask, var1.palette);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean clearSavedSlot(int var0) {
      loadExtraConfig();
      if (var0 >= 0 && var0 < SAVED_SLOTS.length) {
         BoryaWardrobeClient.SavedSlot var1 = SAVED_SLOTS[var0];
         if (var1 != null && var1.occupied) {
            SAVED_SLOTS[var0] = new BoryaWardrobeClient.SavedSlot();
            saveExtraConfig();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static BoryaWardrobeClient.ClothingPhysics getOrCreate(int var0) {
      if (STATES.size() > 64) {
         STATES.clear();
      }

      return STATES.computeIfAbsent(var0, var0x -> new BoryaWardrobeClient.ClothingPhysics());
   }

   public static void applyTouchForce(int var0, int var1, float var2, float var3, float var4, float var5) {
      if (var0 >= 0) {
         BoryaWardrobeClient.ClothingPhysics var6 = getOrCreate(var0);
         long var7 = class_156.method_658();
         var6.touchExpireMs = var7 + 90L;
         if (var5 <= 0.01F) {
            var6.touchScarfX = 0.0F;
            var6.touchScarfZ = 0.0F;
            var6.touchBeanieX = 0.0F;
            var6.touchBeanieZ = 0.0F;
            var6.touchBeanieSquish = 0.0F;
            var6.touchBellX = 0.0F;
            var6.touchBellZ = 0.0F;
            var6.touchCapePitch = 0.0F;
            var6.touchCapeRoll = 0.0F;
            var6.touchTailPitch = 0.0F;
            var6.touchTailYaw = 0.0F;
         } else {
            switch (var1) {
               case 11:
                  var6.touchBeanieZ = class_3532.method_15363(-var2 * 0.24F, -0.26F, 0.26F) * var5;
                  var6.touchBeanieX = class_3532.method_15363(-var4 * 0.2F - var3 * 0.14F, -0.22F, 0.24F) * var5;
                  var6.touchBeanieSquish = class_3532.method_15363(0.14F - var3 * 0.18F, -0.1F, 0.28F) * var5;
                  break;
               case 12:
                  var6.touchScarfX = class_3532.method_15363(-(0.32F + var4 * 0.55F + Math.max(0.0F, var3) * 0.35F), -0.95F, 0.28F) * var5;
                  var6.touchScarfZ = class_3532.method_15363(-var2 * 0.62F, -0.68F, 0.68F) * var5;
                  break;
               case 13:
                  var6.touchBellX = class_3532.method_15363(-(0.28F + var4 * 0.52F + var3 * 0.25F), -0.85F, 0.45F) * var5;
                  var6.touchBellZ = class_3532.method_15363(-var2 * 0.65F, -0.75F, 0.75F) * var5;
                  break;
               case 14:
                  var6.touchCapePitch = class_3532.method_15363(0.42F + Math.max(0.0F, var3) * 0.58F - var4 * 0.35F, 0.05F, 1.15F) * var5;
                  var6.touchCapeRoll = class_3532.method_15363(var2 * 0.48F, -0.52F, 0.52F) * var5;
                  break;
               case 15:
                  var6.touchTailPitch = class_3532.method_15363(var3 * 0.58F - var4 * 0.28F, -0.55F, 0.75F) * var5;
                  var6.touchTailYaw = class_3532.method_15363(var2 * 0.85F, -0.85F, 0.85F) * var5;
            }
         }
      }
   }

   public static void applyTouchImpulse(int var0, int var1, float var2) {
      if (var0 >= 0) {
         BoryaWardrobeClient.ClothingPhysics var3 = getOrCreate(var0);
         switch (var1) {
            case 11:
               var3.beanieSquishVel += 1.6F;
               var3.beanieTiltZVel += 1.1F * var2;
               var3.pomZVel += 3.2F * var2;
               var3.pomXVel -= 2.2F;
               break;
            case 12:
               var3.scarfFrontXVel -= 2.8F;
               var3.scarfFrontZVel += 2.4F * var2;
               var3.scarfSideXVel -= 1.8F;
               var3.scarfSideZVel -= 1.9F * var2;
               break;
            case 13:
               var3.bellZVel += 5.2F * var2;
               var3.bellXVel -= 3.6F;
               break;
            case 14:
               var3.capePitchVel += 3.4F;
               var3.capeRollVel += 2.2F * var2;
               break;
            case 15:
               var3.tailBasePitchVel += 3.8F;
               var3.tailBaseYawVel += 5.6F * var2;
         }
      }
   }

   public static void triggerPreviewWindPulse(int var0) {
      if (var0 >= 0) {
         BoryaWardrobeClient.ClothingPhysics var1 = getOrCreate(var0);
         var1.scarfFrontXVel -= 3.0F;
         var1.scarfFrontZVel += 2.6F;
         var1.scarfSideXVel -= 2.2F;
         var1.scarfSideZVel -= 2.4F;
         var1.beanieSquishVel += 1.4F;
         var1.pomZVel += 3.0F;
         var1.pomXVel -= 1.8F;
         var1.bellZVel += 4.6F;
         var1.bellXVel -= 2.8F;
         var1.capePitchVel += 3.6F;
         var1.capeRollVel += 2.4F;
         var1.tailBasePitchVel += 3.2F;
         var1.tailBaseYawVel += 4.8F;
         var1.backpackBounceVel += 2.2F;
         var1.lanternSwingZVel += 4.2F;
         var1.lanternSwingXVel -= 2.4F;
         var1.salmonBobVel += 2.8F;
      }
   }

   public static BoryaWardrobeClient.ClothingPhysics stepForRender(WalkerEntity var0, float var1) {
      BoryaWardrobeClient.ClothingPhysics var2 = getOrCreate(var0.method_5628());
      long var3 = class_156.method_658();
      class_310 var5 = class_310.method_1551();
      long var6 = var5 != null && var5.field_1724 != null && !(var5.field_1755 instanceof BoryaWardrobeScreen) && var0.method_5858(var5.field_1724) > 400.0
         ? 33L
         : 16L;
      if (var2.lastFrameMs > 0L && var3 - var2.lastFrameMs < var6) {
         return var2;
      }

      long var8 = var2.lastFrameMs <= 0L ? 16L : class_3532.method_53062(var3 - var2.lastFrameMs, var6, 50L);
      var2.lastFrameMs = var3;
      float var10 = (float)var8 * 0.001F;
      if (var3 > var2.touchExpireMs) {
         var2.touchScarfX = 0.0F;
         var2.touchScarfZ = 0.0F;
         var2.touchBeanieX = 0.0F;
         var2.touchBeanieZ = 0.0F;
         var2.touchBeanieSquish = 0.0F;
         var2.touchBellX = 0.0F;
         var2.touchBellZ = 0.0F;
         var2.touchCapePitch = 0.0F;
         var2.touchCapeRoll = 0.0F;
         var2.touchTailPitch = 0.0F;
         var2.touchTailYaw = 0.0F;
      }

      if (var3 >= var2.nextEnvCheckMs) {
         var2.nextEnvCheckMs = var3 + 1500L;
         sampleEnvironmentWind(var0, var2);
      }

      float var11 = 1.0F - (float)Math.exp(-var10 * 2.6);
      var2.smoothWindStrength = class_3532.method_16439(var11, var2.smoothWindStrength, var2.targetWindStrength);
      var2.smoothWindLift = class_3532.method_16439(var11, var2.smoothWindLift, var2.targetWindLift);
      class_243 var12 = var0.method_18798();
      double var13 = Math.toRadians(var0.field_6283);
      double var15 = -Math.sin(var13);
      double var17 = Math.cos(var13);
      double var19 = Math.cos(var13);
      double var21 = Math.sin(var13);
      float var23 = (float)(var12.field_1352 * var15 + var12.field_1350 * var17);
      float var24 = (float)(var12.field_1352 * var19 + var12.field_1350 * var21);
      float var25 = (float)var12.field_1351;
      float var26 = (float)Math.hypot(var12.field_1352, var12.field_1350);
      float var27 = 0.0F;
      if (var2.hasPrevYaw) {
         float var28 = class_3532.method_15393(var0.field_6283 - var2.prevBodyYaw);
         var27 = class_3532.method_15363(var28 / Math.max(0.008F, var10), -360.0F, 360.0F) * 0.0174533F;
      }

      var2.prevBodyYaw = var0.field_6283;
      var2.hasPrevYaw = true;
      float var77 = var2.smoothWindStrength;
      float var29 = var2.smoothWindLift;
      float var30 = 0.68F + 0.24F * class_3532.method_15374(var1 * 0.065F) + 0.16F * class_3532.method_15374(var1 * 0.17F + 1.3F);
      float var31 = var77 * var30;
      float var32 = 0.55F + class_3532.method_15374(var1 * 0.009F) * 1.15F;
      double var33 = Math.cos(var32) * var31;
      double var35 = Math.sin(var32) * var31;
      float var37 = (float)(var33 * var15 + var35 * var17);
      float var38 = (float)(var33 * var19 + var35 * var21);
      float var39 = class_3532.method_15374(var1 * (0.2F + var77 * 0.28F)) * (0.012F + var31 * 0.16F);
      float var40 = class_3532.method_15362(var1 * (0.17F + var77 * 0.24F) + 1.4F) * (0.01F + var31 * 0.14F);
      var2.clothWave = var39;
      float var41 = -(var29 * var30 * 0.72F + Math.max(0.0F, var37) * 0.34F);
      float var42 = class_3532.method_15363(-0.02F + var41 - var26 * 0.55F - Math.max(0.0F, -var25) * 0.45F + var39 * 0.85F + var2.touchScarfX, -1.28F, 0.35F);
      float var43 = class_3532.method_15363(var38 * 0.72F + var24 * 0.75F + var27 * 0.14F + var40 + var2.touchScarfZ, -0.96F, 0.96F);
      float var44 = class_3532.method_15363(-0.02F + var41 * 0.88F - var26 * 0.45F + var40 * 0.9F + var2.touchScarfX * 0.65F, -1.16F, 0.32F);
      float var45 = class_3532.method_15363(0.03F + var38 * 0.66F + var24 * 0.65F + var27 * 0.12F - var39 * 0.8F + var2.touchScarfZ * 0.75F, -0.9F, 0.92F);
      float var46 = class_3532.method_15363(var23 * 0.16F - var37 * 0.08F + var2.touchBeanieX, -0.26F, 0.26F);
      float var47 = class_3532.method_15363(-var24 * 0.16F - var27 * 0.04F - var38 * 0.09F + var2.touchBeanieZ, -0.28F, 0.28F);
      float var48 = class_3532.method_15363(-var25 * 0.18F + var2.touchBeanieSquish, -0.14F, 0.3F);
      float var49 = class_3532.method_15363(-var23 * 0.65F - var37 * 0.38F + var39 * 1.5F + var2.touchBeanieX * 1.4F, -0.68F, 0.68F);
      float var50 = class_3532.method_15363(var24 * 0.7F + var27 * 0.12F + var38 * 0.42F + var40 * 1.5F + var2.touchBeanieZ * 1.6F, -0.68F, 0.68F);
      float var51 = class_3532.method_15363(-0.02F - var23 * 0.45F - var29 * 0.18F - Math.max(0.0F, -var25) * 0.35F + var2.touchBellX, -0.9F, 0.55F);
      float var52 = class_3532.method_15363(var24 * 0.85F + var27 * 0.18F + var38 * 0.26F + var39 * 0.35F + var2.touchBellZ, -0.82F, 0.82F);
      float var53 = class_3532.method_15363(
         0.08F + Math.max(0.0F, var23) * 0.85F + Math.max(0.0F, -var25) * 0.65F + var29 * var30 * 0.45F + Math.abs(var39) * 0.65F + var2.touchCapePitch,
         0.02F,
         1.18F
      );
      float var54 = class_3532.method_15363(var24 * 0.48F - var27 * 0.18F + var38 * 0.34F + var40 * 0.55F + var2.touchCapeRoll, -0.58F, 0.58F);
      int var55 = BoryaEmoteClient.getActiveEmoteId(var0.method_5628());
      boolean var56 = BoryaPetClient.isInteractiveTouchTarget(var0.method_5628());
      boolean var57 = var0.method_6113();
      boolean var58 = var0.field_6235 > 0;
      boolean var59 = var58 || var55 == 5 || var55 == 1 || var55 == 13 || var55 == 25 || var55 == 14;
      boolean var60 = var56 || var55 == 4 || var55 == 12 || var55 == 6 || var55 == 26 || var55 == 21 || var55 == 22 || var55 == 23 || var55 == 15 || var55 == 8;
      boolean var61 = var55 == 24 || var55 == 10 || var55 == 2 || var55 == 11 || var55 == 16;
      float var65 = var1 + var0.method_5628() * 0.37F;
      float var62;
      float var63;
      float var64;
      if (var57) {
         var62 = 0.1F;
         var63 = 0.62F + class_3532.method_15374(var65 * 0.06F) * 0.06F;
         var64 = 0.0F;
      } else if (var59) {
         var62 = 1.15F;
         var63 = class_3532.method_15374(var65 * 0.62F) * 0.28F;
         var64 = 1.0F;
      } else if (var60) {
         var62 = 0.88F + class_3532.method_15374(var65 * 0.2F) * 0.1F;
         var63 = class_3532.method_15374(var65 * 0.34F) * 0.56F;
         var64 = 0.15F;
      } else if (var61) {
         var62 = 0.18F;
         var63 = class_3532.method_15374(var65 * 0.1F) * 0.18F;
         var64 = 0.0F;
      } else {
         var62 = class_3532.method_15363(0.54F + var26 * 0.38F - Math.max(0.0F, -var25) * 0.42F, 0.2F, 1.05F);
         var63 = class_3532.method_15363(class_3532.method_15374(var65 * 0.14F) * 0.32F - var27 * 0.16F + var38 * 0.26F, -0.78F, 0.78F);
         var64 = 0.0F;
      }

      var62 = class_3532.method_15363(var62 + var2.touchTailPitch, -0.25F, 1.38F);
      var63 = class_3532.method_15363(var63 + var2.touchTailYaw, -1.05F, 1.05F);
      float var66 = class_3532.method_15363(-var25 * 0.55F + class_3532.method_15379(class_3532.method_15374(var1 * 0.32F)) * var26 * 0.45F, -0.45F, 0.65F);
      float var67 = class_3532.method_15363(-var23 * 0.6F - var37 * 0.25F - Math.max(0.0F, -var25) * 0.3F, -0.75F, 0.55F);
      float var68 = class_3532.method_15363(var24 * 0.78F + var27 * 0.16F + var38 * 0.3F + var39 * 0.45F, -0.72F, 0.72F);
      float var69 = class_3532.method_15363(-var25 * 0.5F + class_3532.method_15374(var1 * 0.24F) * (0.12F + var26 * 0.65F), -0.42F, 0.52F);
      float var70 = Math.min(var10, 0.025F);
      var2.scarfFrontXVel = var2.scarfFrontXVel + ((var42 - var2.scarfFrontX) * 26.0F - var2.scarfFrontXVel * 5.4F) * var70;
      var2.scarfFrontZVel = var2.scarfFrontZVel + ((var43 - var2.scarfFrontZ) * 22.0F - var2.scarfFrontZVel * 4.9F) * var70;
      var2.scarfFrontX = class_3532.method_15363(var2.scarfFrontX + var2.scarfFrontXVel * var70, -1.35F, 0.45F);
      var2.scarfFrontZ = class_3532.method_15363(var2.scarfFrontZ + var2.scarfFrontZVel * var70, -1.02F, 1.02F);
      var2.scarfSideXVel = var2.scarfSideXVel + ((var44 - var2.scarfSideX) * 24.0F - var2.scarfSideXVel * 5.2F) * var70;
      var2.scarfSideZVel = var2.scarfSideZVel + ((var45 - var2.scarfSideZ) * 20.0F - var2.scarfSideZVel * 4.8F) * var70;
      var2.scarfSideX = class_3532.method_15363(var2.scarfSideX + var2.scarfSideXVel * var70, -1.24F, 0.4F);
      var2.scarfSideZ = class_3532.method_15363(var2.scarfSideZ + var2.scarfSideZVel * var70, -0.96F, 0.98F);
      var2.beanieTiltXVel = var2.beanieTiltXVel + ((var46 - var2.beanieTiltX) * 42.0F - var2.beanieTiltXVel * 9.5F) * var70;
      var2.beanieTiltZVel = var2.beanieTiltZVel + ((var47 - var2.beanieTiltZ) * 42.0F - var2.beanieTiltZVel * 9.5F) * var70;
      var2.beanieSquishVel = var2.beanieSquishVel + ((var48 - var2.beanieSquish) * 48.0F - var2.beanieSquishVel * 9.0F) * var70;
      var2.beanieTiltX = class_3532.method_15363(var2.beanieTiltX + var2.beanieTiltXVel * var70, -0.32F, 0.32F);
      var2.beanieTiltZ = class_3532.method_15363(var2.beanieTiltZ + var2.beanieTiltZVel * var70, -0.34F, 0.34F);
      var2.beanieSquish = class_3532.method_15363(var2.beanieSquish + var2.beanieSquishVel * var70, -0.18F, 0.34F);
      var2.pomXVel = var2.pomXVel + ((var49 - var2.pomX) * 58.0F - var2.pomXVel * 5.6F) * var70;
      var2.pomZVel = var2.pomZVel + ((var50 - var2.pomZ) * 58.0F - var2.pomZVel * 5.6F) * var70;
      var2.pomX = class_3532.method_15363(var2.pomX + var2.pomXVel * var70, -0.75F, 0.75F);
      var2.pomZ = class_3532.method_15363(var2.pomZ + var2.pomZVel * var70, -0.75F, 0.75F);
      var2.bellXVel = var2.bellXVel + ((var51 - var2.bellX) * 62.0F - var2.bellXVel * 5.0F) * var70;
      var2.bellZVel = var2.bellZVel + ((var52 - var2.bellZ) * 62.0F - var2.bellZVel * 4.6F) * var70;
      var2.bellX = class_3532.method_15363(var2.bellX + var2.bellXVel * var70, -1.05F, 0.7F);
      var2.bellZ = class_3532.method_15363(var2.bellZ + var2.bellZVel * var70, -0.98F, 0.98F);
      var2.capePitchVel = var2.capePitchVel + ((var53 - var2.capePitch) * 32.0F - var2.capePitchVel * 5.6F) * var70;
      var2.capeRollVel = var2.capeRollVel + ((var54 - var2.capeRoll) * 28.0F - var2.capeRollVel * 5.2F) * var70;
      var2.capePitch = class_3532.method_15363(var2.capePitch + var2.capePitchVel * var70, 0.0F, 1.25F);
      var2.capeRoll = class_3532.method_15363(var2.capeRoll + var2.capeRollVel * var70, -0.65F, 0.65F);
      var2.tailBasePitchVel = var2.tailBasePitchVel + ((var62 - var2.tailBasePitch) * 34.0F - var2.tailBasePitchVel * 6.4F) * var70;
      var2.tailBaseYawVel = var2.tailBaseYawVel + ((var63 - var2.tailBaseYaw) * 32.0F - var2.tailBaseYawVel * 5.8F) * var70;
      var2.tailBasePitch = class_3532.method_15363(var2.tailBasePitch + var2.tailBasePitchVel * var70, -0.35F, 1.45F);
      var2.tailBaseYaw = class_3532.method_15363(var2.tailBaseYaw + var2.tailBaseYawVel * var70, -1.15F, 1.15F);
      float var71 = var59 ? 0.6F : (var60 ? 0.32F : 0.14F);
      float var72 = var2.tailBasePitch * 0.42F + 0.18F;
      float var73 = -0.26F + var2.tailBasePitch * 0.2F;
      float var74 = var2.tailBaseYaw * 0.46F + class_3532.method_15374(var65 * var71 - 0.9F) * 0.14F;
      float var75 = var2.tailBaseYaw * 0.34F + class_3532.method_15374(var65 * var71 - 1.8F) * 0.22F;
      float var76 = 1.0F - (float)Math.exp(-var70 * 14.0);
      var2.tailMidPitch = class_3532.method_16439(var76, var2.tailMidPitch, var72);
      var2.tailMidYaw = class_3532.method_16439(var76, var2.tailMidYaw, var74);
      var2.tailTipPitch = class_3532.method_16439(var76, var2.tailTipPitch, var73);
      var2.tailTipYaw = class_3532.method_16439(var76, var2.tailTipYaw, var75);
      var2.tailPuff = class_3532.method_16439(1.0F - (float)Math.exp(-var70 * 7.5), var2.tailPuff, var64);
      var2.backpackBounceVel = var2.backpackBounceVel + ((var66 - var2.backpackBounce) * 46.0F - var2.backpackBounceVel * 7.2F) * var70;
      var2.backpackBounce = class_3532.method_15363(var2.backpackBounce + var2.backpackBounceVel * var70, -0.55F, 0.75F);
      var2.lanternSwingXVel = var2.lanternSwingXVel + ((var67 - var2.lanternSwingX) * 54.0F - var2.lanternSwingXVel * 4.8F) * var70;
      var2.lanternSwingZVel = var2.lanternSwingZVel + ((var68 - var2.lanternSwingZ) * 54.0F - var2.lanternSwingZVel * 4.8F) * var70;
      var2.lanternSwingX = class_3532.method_15363(var2.lanternSwingX + var2.lanternSwingXVel * var70, -0.85F, 0.65F);
      var2.lanternSwingZ = class_3532.method_15363(var2.lanternSwingZ + var2.lanternSwingZVel * var70, -0.82F, 0.82F);
      var2.salmonBobVel = var2.salmonBobVel + ((var69 - var2.salmonBob) * 42.0F - var2.salmonBobVel * 6.2F) * var70;
      var2.salmonBob = class_3532.method_15363(var2.salmonBob + var2.salmonBobVel * var70, -0.55F, 0.65F);
      return var2;
   }

   private static void sampleEnvironmentWind(WalkerEntity var0, BoryaWardrobeClient.ClothingPhysics var1) {
      class_1937 var2 = var0.method_37908();
      if (var2 == null) {
         var1.targetWindStrength = 0.04F;
         var1.targetWindLift = 0.0F;
      } else if (var0.method_5799()) {
         var1.targetWindStrength = 0.24F;
         var1.targetWindLift = 0.62F;
      } else if (class_1937.field_25180.equals(var2.method_27983())) {
         var1.targetWindStrength = 0.36F;
         var1.targetWindLift = 0.42F;
      } else if (class_1937.field_25181.equals(var2.method_27983())) {
         var1.targetWindStrength = 0.44F;
         var1.targetWindLift = 0.34F;
      } else {
         class_2338 var3 = var0.method_24515().method_10084();
         boolean var4 = var2.method_8311(var3);
         if (!var4) {
            var1.targetWindStrength = 0.02F;
            var1.targetWindLift = 0.0F;
         } else {
            boolean var5 = false;

            try {
               var5 = ((class_1959)var2.method_23753(var3).comp_349()).method_33599(var3);
            } catch (Throwable var9) {
            }

            boolean var6 = var2.method_8546();
            boolean var7 = var2.method_8419();
            float var8 = class_3532.method_15363((float)((var0.method_23318() - 90.0) * 0.004), 0.0F, 0.25F);
            if (var6) {
               var1.targetWindStrength = 0.96F + var8;
               var1.targetWindLift = 0.72F;
            } else if (var7 && var5) {
               var1.targetWindStrength = 0.82F + var8;
               var1.targetWindLift = 0.58F;
            } else if (var5) {
               var1.targetWindStrength = 0.58F + var8;
               var1.targetWindLift = 0.36F;
            } else if (var7) {
               var1.targetWindStrength = 0.52F + var8;
               var1.targetWindLift = 0.24F;
            } else {
               var1.targetWindStrength = 0.34F + var8;
               var1.targetWindLift = 0.16F;
            }
         }
      }
   }

   public static final class ClothingPhysics {
      public float scarfFrontX;
      public float scarfFrontXVel;
      public float scarfFrontZ;
      public float scarfFrontZVel;
      public float scarfSideX;
      public float scarfSideXVel;
      public float scarfSideZ;
      public float scarfSideZVel;
      public float beanieTiltZ;
      public float beanieTiltZVel;
      public float beanieTiltX;
      public float beanieTiltXVel;
      public float beanieSquish;
      public float beanieSquishVel;
      public float pomX;
      public float pomXVel;
      public float pomZ;
      public float pomZVel;
      public float bellX;
      public float bellXVel;
      public float bellZ;
      public float bellZVel;
      public float capePitch;
      public float capePitchVel;
      public float capeRoll;
      public float capeRollVel;
      public float tailBasePitch;
      public float tailBasePitchVel;
      public float tailBaseYaw;
      public float tailBaseYawVel;
      public float tailMidPitch;
      public float tailMidYaw;
      public float tailTipPitch;
      public float tailTipYaw;
      public float tailPuff;
      public float backpackBounce;
      public float backpackBounceVel;
      public float lanternSwingX;
      public float lanternSwingXVel;
      public float lanternSwingZ;
      public float lanternSwingZVel;
      public float salmonBob;
      public float salmonBobVel;
      public float wingFlap;
      public float wingFlapVel;
      public float smoothWindStrength;
      public float smoothWindLift;
      public float clothWave;
      float targetWindStrength;
      float targetWindLift;
      long nextEnvCheckMs;
      float touchScarfX;
      float touchScarfZ;
      float touchBeanieX;
      float touchBeanieZ;
      float touchBeanieSquish;
      float touchBellX;
      float touchBellZ;
      float touchCapePitch;
      float touchCapeRoll;
      float touchTailPitch;
      float touchTailYaw;
      long touchExpireMs;
      float prevBodyYaw;
      boolean hasPrevYaw;
      long lastFrameMs;
   }

   private static final class ExtraConfigJson {
      int extraMask;
      boolean hasUserExtra;
      BoryaWardrobeClient.SavedSlot[] slots = new BoryaWardrobeClient.SavedSlot[]{
         new BoryaWardrobeClient.SavedSlot(), new BoryaWardrobeClient.SavedSlot(), new BoryaWardrobeClient.SavedSlot()
      };
      Map<String, BoryaWardrobeClient.PieceTransform> transforms = new HashMap<>();
   }

   public static final class PieceTransform {
      public float ox;
      public float oy;
      public float oz;
      public float rx;
      public float ry;
      public float rz;
      public float scale = 1.0F;

      public PieceTransform() {
      }

      public PieceTransform(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
         this.ox = var1;
         this.oy = var2;
         this.oz = var3;
         this.rx = var4;
         this.ry = var5;
         this.rz = var6;
         this.scale = var7;
      }

      public BoryaWardrobeClient.PieceTransform copy() {
         return new BoryaWardrobeClient.PieceTransform(this.ox, this.oy, this.oz, this.rx, this.ry, this.rz, this.scale);
      }

      public boolean isDefault() {
         return Math.abs(this.ox) < 0.005F
            && Math.abs(this.oy) < 0.005F
            && Math.abs(this.oz) < 0.005F
            && Math.abs(this.rx) < 0.05F
            && Math.abs(this.ry) < 0.05F
            && Math.abs(this.rz) < 0.05F
            && Math.abs(this.scale - 1.0F) < 0.005F;
      }
   }

   public static final class SavedSlot {
      public int baseMask;
      public int extraMask;
      public int palette;
      public boolean occupied;

      public SavedSlot() {
      }

      public SavedSlot(int var1, int var2, int var3, boolean var4) {
         this.baseMask = var1 & 511;
         this.extraMask = var2 & 511;
         this.palette = class_3532.method_15340(var3, 0, BoryaWardrobeClient.PALETTE_NAMES.length - 1);
         this.occupied = var4;
      }
   }
}
