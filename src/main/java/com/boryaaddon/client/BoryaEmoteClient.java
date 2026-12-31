package com.boryaaddon.client;

import com.boryaaddon.ai.BoryaEmoteId;
import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.class_1263;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_1792;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_5272;
import net.minecraft.class_591;
import net.minecraft.class_638;
import net.minecraft.class_6395;
import net.minecraft.class_7923;

public final class BoryaEmoteClient {
   private static final Map<Integer, BoryaEmoteClient.EmoteState> ACTIVE = new ConcurrentHashMap<>();
   private static final Map<Integer, Integer> FUR_COLORS = new ConcurrentHashMap<>();
   private static final Map<Integer, String> LAST_BUBBLE_TEXT = new ConcurrentHashMap<>();
   private static final Map<Integer, Long> LAST_BUBBLE_CHANGE_MS = new ConcurrentHashMap<>();
   private static final Set<Long> LOCKED_CHESTS = ConcurrentHashMap.newKeySet();
   private static volatile String lockedChestsDim = "";
   private static final String[] COLOR_SPEAKER_LABELS = new String[]{"Боря", "Рыжий Боря", "Белый Боря", "Серый Боря", "Шоколадный Боря", "Синий Боря"};
   private static final int[] SPEECH_TEXT_COLORS = new int[]{-657931, -19866, -1, -2827036, -1526642, -8597249};
   private static final int[] SPEECH_ACCENT_COLORS = new int[]{-10166, -30694, -3348225, -6772550, -3703994, -12736769};
   private static final int[] SPEECH_BG_COLORS = new int[]{-1777332204, -1775365116, -1775948746, -1776541400, -1775561207, -1777853133};
   private static final class_2960[] FUR_TEXTURES = new class_2960[]{
      null,
      class_2960.method_60655("boryaaddon", "textures/entity/borya_color_1.png"),
      class_2960.method_60655("boryaaddon", "textures/entity/borya_color_2.png"),
      class_2960.method_60655("boryaaddon", "textures/entity/borya_color_3.png"),
      class_2960.method_60655("boryaaddon", "textures/entity/borya_color_4.png"),
      class_2960.method_60655("boryaaddon", "textures/entity/borya_color_5.png")
   };
   private static Object lastLevel;
   private static List<BoryaEntity> cachedBoryas = List.of();
   private static boolean boryaCacheInitialized = false;
   private static int clientTickCounter = 0;
   private static volatile boolean cachedHasVisibleBubble = false;
   private static final float[] SWORD_BODY_YROT = new float[]{
      0.0F,
      0.0F,
      0.6F,
      -0.24F,
      0.96F,
      -0.44F,
      1.28F,
      0.34F,
      1.58F,
      0.3F,
      1.92F,
      0.44F,
      2.26F,
      -0.34F,
      2.62F,
      -0.22F,
      3.08F,
      -0.06F,
      3.42F,
      0.1F,
      3.92F,
      0.06F,
      4.8F,
      0.0F
   };
   private static final float[] SWORD_BODY_XROT = new float[]{
      0.0F, 0.0F, 0.6F, 0.08F, 0.96F, 0.04F, 1.28F, 0.14F, 1.92F, 0.08F, 2.26F, 0.13F, 2.62F, 0.06F, 3.08F, -0.1F, 3.42F, 0.2F, 3.92F, 0.12F, 4.8F, 0.0F
   };
   private static final float[] SWORD_YDROP = new float[]{
      0.0F, 0.0F, 0.6F, 0.65F, 1.28F, 0.95F, 1.92F, 0.75F, 2.26F, 0.95F, 3.08F, 0.3F, 3.42F, 1.25F, 3.92F, 0.8F, 4.8F, 0.0F
   };
   private static final float[] SWORD_RARM_X = new float[]{
      0.0F,
      0.0F,
      0.6F,
      -1.28F,
      0.96F,
      -2.3F,
      1.28F,
      -0.48F,
      1.58F,
      -0.58F,
      1.92F,
      -0.78F,
      2.26F,
      -1.35F,
      2.62F,
      -1.25F,
      3.08F,
      -2.88F,
      3.42F,
      -0.42F,
      3.92F,
      -0.68F,
      4.8F,
      0.0F
   };
   private static final float[] SWORD_RARM_Y = new float[]{
      0.0F,
      0.0F,
      0.6F,
      -0.22F,
      0.96F,
      -0.48F,
      1.28F,
      0.6F,
      1.58F,
      0.52F,
      1.92F,
      0.68F,
      2.26F,
      -0.64F,
      2.62F,
      -0.42F,
      3.08F,
      -0.1F,
      3.42F,
      0.16F,
      3.92F,
      0.1F,
      4.8F,
      0.0F
   };
   private static final float[] SWORD_RARM_Z = new float[]{
      0.0F, 0.0F, 0.6F, 0.14F, 0.96F, 0.42F, 1.28F, -0.24F, 1.92F, -0.32F, 2.26F, 0.46F, 2.62F, 0.26F, 3.08F, 0.16F, 3.42F, -0.06F, 3.92F, 0.04F, 4.8F, 0.0F
   };
   private static final float[] SWORD_LARM_X = new float[]{
      0.0F, 0.0F, 0.6F, -0.58F, 0.96F, -0.92F, 1.28F, 0.34F, 1.92F, -0.5F, 2.26F, 0.28F, 2.62F, -0.62F, 3.08F, -2.62F, 3.42F, -0.52F, 3.92F, -0.48F, 4.8F, 0.0F
   };
   private static final float[] SWORD_LARM_Y = new float[]{
      0.0F, 0.0F, 0.6F, 0.32F, 1.28F, 0.12F, 2.26F, 0.36F, 3.08F, 0.26F, 3.42F, -0.18F, 3.92F, 0.1F, 4.8F, 0.0F
   };
   private static final float[] SWORD_LARM_Z = new float[]{0.0F, 0.0F, 0.6F, -0.24F, 1.28F, -0.38F, 2.26F, -0.3F, 3.08F, -0.18F, 3.42F, -0.08F, 4.8F, 0.0F};
   private static final float[] SWORD_HEAD_Y = new float[]{
      0.0F, 0.0F, 0.6F, 0.06F, 0.96F, 0.14F, 1.28F, -0.12F, 1.92F, -0.14F, 2.26F, 0.16F, 3.08F, 0.02F, 3.42F, 0.0F, 4.8F, 0.0F
   };
   private static final float[] SWORD_HEAD_X = new float[]{
      0.0F, 0.0F, 0.6F, 0.05F, 1.28F, 0.1F, 2.26F, 0.08F, 3.08F, -0.16F, 3.42F, 0.18F, 3.92F, 0.08F, 4.8F, 0.0F
   };
   private static final float[] STRETCH_ARM_X = new float[]{0.0F, 0.0F, 0.85F, -2.78F, 2.25F, -2.86F, 2.85F, -1.65F, 3.6F, 0.0F};
   private static final float[] STRETCH_ARM_Z = new float[]{0.0F, 0.0F, 0.85F, 0.24F, 2.25F, 0.3F, 3.6F, 0.0F};
   private static final float[] STRETCH_BODY_X = new float[]{0.0F, 0.0F, 0.85F, -0.14F, 2.25F, -0.16F, 3.0F, 0.05F, 3.6F, 0.0F};
   private static final float[] STRETCH_HEAD_X = new float[]{0.0F, 0.0F, 0.85F, -0.28F, 2.25F, -0.32F, 3.0F, 0.06F, 3.6F, 0.0F};
   private static final float[] GROOM_RARM_X = new float[]{
      0.0F, 0.0F, 0.65F, -1.78F, 1.15F, -1.52F, 1.65F, -1.84F, 2.15F, -1.5F, 2.65F, -1.82F, 3.15F, -1.48F, 3.8F, 0.0F
   };
   private static final float[] GROOM_RARM_Y = new float[]{
      0.0F, 0.0F, 0.65F, 0.54F, 1.15F, 0.66F, 1.65F, 0.48F, 2.15F, 0.66F, 2.65F, 0.5F, 3.15F, 0.58F, 3.8F, 0.0F
   };
   private static final float[] GROOM_HEAD_Z = new float[]{0.0F, 0.0F, 0.65F, -0.18F, 1.65F, -0.22F, 2.65F, -0.17F, 3.8F, 0.0F};
   private static final float[] GROOM_HEAD_X = new float[]{0.0F, 0.0F, 0.65F, 0.16F, 1.15F, 0.22F, 1.65F, 0.14F, 2.15F, 0.22F, 2.65F, 0.15F, 3.8F, 0.0F};
   private static final float[] LOOK_HEAD_Y = new float[]{0.0F, 0.0F, 0.75F, -0.58F, 1.45F, -0.52F, 2.35F, 0.58F, 2.95F, 0.52F, 3.6F, 0.0F};
   private static final float[] LOOK_HEAD_Z = new float[]{0.0F, 0.0F, 0.75F, 0.11F, 1.45F, 0.1F, 2.35F, -0.11F, 2.95F, -0.1F, 3.6F, 0.0F};
   private static final float[] LOOK_BODY_Y = new float[]{0.0F, 0.0F, 0.75F, -0.14F, 1.45F, -0.12F, 2.35F, 0.14F, 2.95F, 0.12F, 3.6F, 0.0F};

   private BoryaEmoteClient() {
   }

   public static void clearAll() {
      ACTIVE.clear();
      FUR_COLORS.clear();
      LAST_BUBBLE_TEXT.clear();
      LAST_BUBBLE_CHANGE_MS.clear();
      LOCKED_CHESTS.clear();
      lockedChestsDim = "";
      lastLevel = null;
      cachedBoryas = List.of();
      boryaCacheInitialized = false;
      cachedHasVisibleBubble = false;
   }

   public static void onLockedChestsPacket(BoryaPetNetwork.LockedChestsSyncPayload var0) {
      if (var0 != null) {
         LOCKED_CHESTS.clear();
         lockedChestsDim = var0.dimId() != null ? var0.dimId() : "";
         if (var0.positions() != null) {
            LOCKED_CHESTS.addAll(var0.positions());
         }
      }
   }

   public static boolean isChestLockedClient(class_638 var0, class_2338 var1) {
      if (var0 != null && var1 != null && !LOCKED_CHESTS.isEmpty()) {
         String var2 = var0.method_27983().method_29177().toString();
         if (!var2.equals(lockedChestsDim)) {
            return false;
         }

         if (LOCKED_CHESTS.contains(var1.method_10063())) {
            return true;
         }

         class_2680 var3 = var0.method_8320(var1);
         if (var3.method_26204() instanceof class_2281 && var3.method_28498(class_2281.field_10770)) {
            class_2745 var4 = (class_2745)var3.method_11654(class_2281.field_10770);
            if (var4 != class_2745.field_12569) {
               class_2338 var5 = var1.method_10093(class_2281.method_9758(var3));
               if (LOCKED_CHESTS.contains(var5.method_10063())) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isStoragePingBlock(class_310 var0, class_2338 var1, class_2680 var2) {
      if (var0 == null || var0.field_1687 == null || var1 == null || var2 == null) {
         return false;
      } else if (var0.field_1687.method_8321(var1) instanceof class_1263) {
         String var4 = class_7923.field_41175.method_10221(var2.method_26204()).method_12832().toLowerCase(Locale.ROOT);
         return !var4.equals("furnace") && !var4.equals("blast_furnace") && !var4.equals("smoker");
      } else {
         String var3 = class_7923.field_41175.method_10221(var2.method_26204()).method_12832().toLowerCase(Locale.ROOT);
         return var3.contains("chest") || var3.equals("barrel") || var3.contains("shulker_box");
      }
   }

   public static List<PingWheelScreen.PingOption> augmentBlockPingOptions(
      List<PingWheelScreen.PingOption> var0, class_310 var1, class_2338 var2, class_2680 var3
   ) {
      if (var0 != null && isStoragePingBlock(var1, var2, var3)) {
         boolean var4 = isChestLockedClient(var1.field_1687, var2);
         var0.add(new PingWheelScreen.PingOption("toggle_chest_lock", var4 ? "Разрешить сундук" : "Не трогай сундук", var4 ? -10688886 : -1548963));
      }

      return var0;
   }

   public static String formatBlockPingTitle(String var0, class_310 var1, class_2338 var2, class_2680 var3) {
      return var0 != null && isStoragePingBlock(var1, var2, var3) && isChestLockedClient(var1.field_1687, var2) ? var0 + " (запрещён)" : var0;
   }

   public static int getFurColor(class_1297 var0) {
      if (!(var0 instanceof BoryaEntity)) {
         return 0;
      }

      Integer var1 = FUR_COLORS.get(var0.method_5628());
      return var1 != null && var1 >= 0 && var1 < SPEECH_TEXT_COLORS.length ? var1 : 0;
   }

   public static int getSpeechTextColor(int var0) {
      int var1 = var0 >= 0 && var0 < SPEECH_TEXT_COLORS.length ? var0 : 0;
      return SPEECH_TEXT_COLORS[var1];
   }

   public static int getSpeechAccentColor(int var0) {
      int var1 = var0 >= 0 && var0 < SPEECH_ACCENT_COLORS.length ? var0 : 0;
      return SPEECH_ACCENT_COLORS[var1];
   }

   public static int getSpeechBgColor(int var0) {
      int var1 = var0 >= 0 && var0 < SPEECH_BG_COLORS.length ? var0 : 0;
      return SPEECH_BG_COLORS[var1];
   }

   public static String getSpeakerLabel(BoryaEntity var0) {
      if (var0 == null) {
         return "Боря";
      }

      if (var0.method_16914() && var0.method_5797() != null) {
         String var1 = var0.method_5797().getString();
         if (var1 != null && !var1.isBlank()) {
            return var1.trim();
         }
      }

      int var2 = getFurColor(var0);
      return COLOR_SPEAKER_LABELS[var2 >= 0 && var2 < COLOR_SPEAKER_LABELS.length ? var2 : 0];
   }

   public static List<BoryaEntity> getCachedBoryas(class_638 var0) {
      if (var0 == null) {
         return List.of();
      }

      if (lastLevel != var0 || !boryaCacheInitialized) {
         refreshBoryaCache(var0);
      }

      return cachedBoryas;
   }

   private static void refreshBoryaCache(class_638 var0) {
      if (var0 == null) {
         cachedBoryas = List.of();
         boryaCacheInitialized = false;
         cachedHasVisibleBubble = false;
      } else {
         ArrayList var1 = new ArrayList(2);
         boolean var2 = false;

         for (class_1297 var4 : var0.method_18112()) {
            if (var4 instanceof BoryaEntity var5 && var5.method_5805()) {
               var1.add(var5);
               if (!var2 && !var5.method_5767()) {
                  Bubble var6 = var5.bubble();
                  if (var6 != null) {
                     String var7 = var6.текст();
                     if (var7 != null && !var7.isEmpty()) {
                        var2 = true;
                     }
                  }
               }
            }
         }

         cachedBoryas = var1;
         boryaCacheInitialized = true;
         cachedHasVisibleBubble = var2;
      }
   }

   public static boolean hasMultipleBoryas(class_638 var0) {
      return getCachedBoryas(var0).size() >= 2;
   }

   public static boolean hasAnyVisibleBubble() {
      return cachedHasVisibleBubble;
   }

   public static long trackBubbleRecency(BoryaEntity var0, String var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = var0.method_5628();
         String var3 = LAST_BUBBLE_TEXT.get(var2);
         long var4 = class_156.method_658();
         if (!var1.equals(var3)) {
            LAST_BUBBLE_TEXT.put(var2, var1);
            LAST_BUBBLE_CHANGE_MS.put(var2, var4);
            return var4;
         } else {
            return LAST_BUBBLE_CHANGE_MS.getOrDefault(var2, var4);
         }
      } else {
         return 0L;
      }
   }

   private static void syncLevel(class_310 var0) {
      if (var0 != null && var0.field_1687 != null) {
         if (lastLevel != var0.field_1687) {
            ACTIVE.clear();
            FUR_COLORS.clear();
            LAST_BUBBLE_TEXT.clear();
            LAST_BUBBLE_CHANGE_MS.clear();
            cachedBoryas = List.of();
            boryaCacheInitialized = false;
            cachedHasVisibleBubble = false;
            lastLevel = var0.field_1687;
         }
      }
   }

   public static void onFurColorPacket(BoryaPetNetwork.FurColorPayload var0) {
      if (var0 != null) {
         syncLevel(class_310.method_1551());
         int var1 = var0.furColor();
         if (var1 > 0 && var1 < FUR_TEXTURES.length) {
            FUR_COLORS.put(var0.boryaId(), var1);
         } else {
            FUR_COLORS.remove(var0.boryaId());
         }
      }
   }

   public static class_2960 getBoryaTextureOrNull(WalkerEntity var0) {
      if (!(var0 instanceof BoryaEntity)) {
         return null;
      }

      Integer var1 = FUR_COLORS.get(var0.method_5628());
      return var1 != null && var1 > 0 && var1 < FUR_TEXTURES.length ? FUR_TEXTURES[var1] : null;
   }

   public static void onEmotePacket(BoryaPetNetwork.EmotePayload var0) {
      if (var0 != null) {
         syncLevel(class_310.method_1551());
         long var1 = class_156.method_658();
         if (var0.emoteId() != 0 && var0.durationTicks() > 0) {
            BoryaEmoteClient.EmoteState var7 = ACTIVE.get(var0.boryaId());
            int var4 = var0.emoteId();
            boolean var5 = var4 == 1 || var4 == 13 || var4 == 14 || var4 == 5;
            if (var7 == null || !BoryaEmoteId.isFullBodyAnim(var7.emoteId) || var7.cancelStartMs >= 0L || BoryaEmoteId.isFullBodyAnim(var4) || var5) {
               if (var7 == null || !BoryaEmoteId.isMoodPose(var4) || BoryaEmoteId.isMoodPose(var7.emoteId) || var1 >= var7.endMs) {
                  float var6 = class_3532.method_15363(var0.durationTicks() * 50.0F, 700.0F, 12000.0F);
                  if (var7 != null && var7.emoteId == var4 && var7.cancelStartMs < 0L && !BoryaEmoteId.isFullBodyAnim(var4) && var1 < var7.endMs) {
                     var7.endMs = Math.max(var7.endMs, var1 + (long)var6);
                  } else {
                     ACTIVE.put(var0.boryaId(), new BoryaEmoteClient.EmoteState(var4, var1, var6));
                  }
               }
            }
         } else {
            BoryaEmoteClient.EmoteState var3 = ACTIVE.get(var0.boryaId());
            if (var3 != null && var3.cancelStartMs < 0L) {
               var3.cancelStartMs = var1;
            }
         }
      }
   }

   public static int getFurColorIndex(int var0) {
      return FUR_COLORS.getOrDefault(var0, 0);
   }

   public static int getActiveEmoteId(int var0) {
      BoryaEmoteClient.EmoteState var1 = ACTIVE.get(var0);
      if (var1 != null && var1.cancelStartMs < 0L) {
         return class_156.method_658() >= var1.endMs ? 0 : var1.emoteId;
      } else {
         return 0;
      }
   }

   public static float getActiveEmoteProgress(int var0, int var1) {
      BoryaEmoteClient.EmoteState var2 = ACTIVE.get(var0);
      if (var2 != null && var2.emoteId == var1 && var2.cancelStartMs < 0L) {
         long var3 = class_156.method_658();
         return var3 < var2.endMs && var2.endMs > var2.startMs
            ? class_3532.method_15363((float)(var3 - var2.startMs) / (float)(var2.endMs - var2.startMs), 0.0F, 1.0F)
            : -1.0F;
      } else {
         return -1.0F;
      }
   }

   public static void tickClient(class_310 var0) {
      if (var0 != null && var0.field_1687 != null) {
         BoryaCoopBranchClient.tick(var0);
         syncLevel(var0);
         if (boryaCacheInitialized && ++clientTickCounter % 10 != 0) {
            boolean var1 = false;

            for (BoryaEntity var3 : cachedBoryas) {
               if (var3 != null && var3.method_5805() && !var3.method_31481() && !var3.method_5767()) {
                  Bubble var4 = var3.bubble();
                  if (var4 != null) {
                     String var5 = var4.текст();
                     if (var5 != null && !var5.isEmpty()) {
                        var1 = true;
                        break;
                     }
                  }
               }
            }

            cachedHasVisibleBubble = var1;
         } else {
            refreshBoryaCache(var0.field_1687);
         }

         if (var0.method_1493()) {
            for (BoryaEmoteClient.EmoteState var8 : ACTIVE.values()) {
               var8.startMs += 50L;
               var8.endMs += 50L;
               if (var8.cancelStartMs >= 0L) {
                  var8.cancelStartMs += 50L;
               }
            }
         } else {
            long var6 = class_156.method_658();
            Iterator var9 = ACTIVE.entrySet().iterator();

            while (var9.hasNext()) {
               BoryaEmoteClient.EmoteState var10 = (BoryaEmoteClient.EmoteState)((Entry)var9.next()).getValue();
               if (var10.cancelStartMs >= 0L && var6 - var10.cancelStartMs >= 240L) {
                  var9.remove();
               } else if (var6 >= var10.endMs + 100L) {
                  var9.remove();
               }
            }
         }
      } else {
         ACTIVE.clear();
         BoryaCoopBranchClient.reset();
         lastLevel = null;
         cachedBoryas = List.of();
         boryaCacheInitialized = false;
         cachedHasVisibleBubble = false;
      }
   }

   private static float smoothstep(float var0) {
      var0 = class_3532.method_15363(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private static float sampleTrack(float var0, float[] var1) {
      int var2 = var1.length / 2;
      if (var2 <= 0) {
         return 0.0F;
      }

      if (var0 <= var1[0]) {
         return var1[1];
      }

      int var3 = (var2 - 1) * 2;
      if (var0 >= var1[var3]) {
         return var1[var3 + 1];
      }

      for (int var4 = 0; var4 < var2 - 1; var4++) {
         float var5 = var1[var4 * 2];
         float var6 = var1[(var4 + 1) * 2];
         if (var0 >= var5 && var0 <= var6) {
            float var7 = var6 - var5;
            float var8 = var7 > 1.0E-4F ? smoothstep((var0 - var5) / var7) : 1.0F;
            return class_3532.method_16439(var8, var1[var4 * 2 + 1], var1[(var4 + 1) * 2 + 1]);
         }
      }

      return var1[var3 + 1];
   }

   private static void syncAllOuterLayers(class_591<?> var0) {
      var0.field_3394.method_17138(var0.field_3398);
      var0.field_3483.method_17138(var0.field_3391);
      var0.field_3484.method_17138(var0.field_27433);
      var0.field_3486.method_17138(var0.field_3401);
      var0.field_3482.method_17138(var0.field_3397);
      var0.field_3479.method_17138(var0.field_3392);
   }

   private static void attachShouldersToBodyYaw(class_591<?> var0, float var1) {
      float var2 = class_3532.method_15362(var1);
      float var3 = class_3532.method_15374(var1);
      var0.field_3401.field_3657 = -5.0F * var2;
      var0.field_3401.field_3655 = 5.0F * var3;
      var0.field_27433.field_3657 = 5.0F * var2;
      var0.field_27433.field_3655 = -5.0F * var3;
   }

   public static void applyEarsToModel(class_591<?> var0, WalkerEntity var1, float var2, float var3, float var4, float var5, float var6) {
      if (var0 != null && var1 != null) {
         var0.field_3394.field_3665 = true;
         if (!(var5 > 0.01F) && !var1.method_6113()) {
            float var7 = 0.0F;
            BoryaEmoteClient.EmoteState var8 = ACTIVE.get(var1.method_5628());
            int var9 = 0;
            float var10 = 0.0F;
            float var11 = var4 * 0.05F;
            if (var8 != null) {
               long var12 = class_156.method_658();
               float var14 = (float)(var12 - var8.startMs);
               float var15 = (float)(var8.endMs - var12);
               if (BoryaEmoteId.isAfkAnim(var8.emoteId)
                  && (var3 > 0.09F || var1.method_5765() || var1.method_6115() || var1.field_6252)
                  && var8.cancelStartMs < 0L) {
                  var8.cancelStartMs = var12;
               }

               if (var14 >= 0.0F && var15 > 0.0F) {
                  float var16 = smoothstep(var14 / 260.0F);
                  float var17 = smoothstep(var15 / 340.0F);
                  var10 = Math.min(var16, var17);
                  if (var8.cancelStartMs >= 0L) {
                     float var18 = 1.0F - smoothstep((float)(var12 - var8.cancelStartMs) / 220.0F);
                     var10 *= var18;
                  }

                  var9 = var8.emoteId;
                  var11 = var14 * 0.001F;
               }
            }

            if (var9 == 0 && var1.method_5805()) {
               if (var1.method_5771() || var1.method_5809()) {
                  var9 = 1;
                  var10 = 1.0F;
               } else if (!var1.method_5765() && !var1.method_24828() && !var1.method_5799() && var1.method_18798().field_1351 < -0.55) {
                  var9 = 13;
                  var10 = 0.9F;
               } else if (var1.method_40071()) {
                  var9 = 2;
                  var10 = 0.85F;
               }
            }

            if (BoryaEmoteId.isFullBodyAnim(var9) && var10 > 0.004F && !var1.method_5765()) {
               switch (var9) {
                  case 17:
                     float var27 = sampleTrack(var11, SWORD_BODY_YROT);
                     float var30 = sampleTrack(var11, SWORD_BODY_XROT);
                     float var34 = sampleTrack(var11, SWORD_YDROP) * var10;
                     float var37 = sampleTrack(var11, SWORD_RARM_X);
                     float var39 = sampleTrack(var11, SWORD_RARM_Y);
                     float var40 = sampleTrack(var11, SWORD_RARM_Z);
                     float var41 = sampleTrack(var11, SWORD_LARM_X);
                     float var19 = sampleTrack(var11, SWORD_LARM_Y);
                     float var20 = sampleTrack(var11, SWORD_LARM_Z);
                     float var21 = sampleTrack(var11, SWORD_HEAD_Y);
                     float var22 = sampleTrack(var11, SWORD_HEAD_X);
                     var0.field_3398.field_3656 += var34;
                     var0.field_3391.field_3656 += var34;
                     var0.field_27433.field_3656 += var34;
                     var0.field_3401.field_3656 += var34;
                     var0.field_3397.field_3656 += var34 * 0.72F;
                     var0.field_3392.field_3656 += var34 * 0.72F;
                     var0.field_3391.field_3675 = class_3532.method_16439(var10, var0.field_3391.field_3675, var27);
                     var0.field_3391.field_3654 = class_3532.method_16439(var10, var0.field_3391.field_3654, var30);
                     attachShouldersToBodyYaw(var0, var0.field_3391.field_3675);
                     var0.field_3401.field_3654 = class_3532.method_16439(var10, var0.field_3401.field_3654, var37);
                     var0.field_3401.field_3675 = class_3532.method_16439(var10, var0.field_3401.field_3675, var39 + var0.field_3391.field_3675);
                     var0.field_3401.field_3674 = class_3532.method_16439(var10, var0.field_3401.field_3674, var40);
                     var0.field_27433.field_3654 = class_3532.method_16439(var10, var0.field_27433.field_3654, var41);
                     var0.field_27433.field_3675 = class_3532.method_16439(var10, var0.field_27433.field_3675, var19 + var0.field_3391.field_3675);
                     var0.field_27433.field_3674 = class_3532.method_16439(var10, var0.field_27433.field_3674, var20);
                     float var23 = class_3532.method_15363(var34 * 0.24F, 0.0F, 0.3F);
                     var0.field_3397.field_3654 = class_3532.method_16439(var10, var0.field_3397.field_3654, -var23);
                     var0.field_3392.field_3654 = class_3532.method_16439(var10, var0.field_3392.field_3654, var23 * 0.85F);
                     var0.field_3397.field_3674 = class_3532.method_16439(var10, var0.field_3397.field_3674, -0.05F);
                     var0.field_3392.field_3674 = class_3532.method_16439(var10, var0.field_3392.field_3674, 0.05F);
                     var0.field_3398.field_3675 = class_3532.method_16439(var10, var0.field_3398.field_3675, var21);
                     var0.field_3398.field_3654 = class_3532.method_16439(var10, var0.field_3398.field_3654, var22);
                     var0.field_3398.field_3674 = class_3532.method_16439(var10, var0.field_3398.field_3674, -var27 * 0.14F);
                     syncAllOuterLayers(var0);
                     return;
                  case 18:
                     float var26 = sampleTrack(var11, STRETCH_ARM_X);
                     float var29 = sampleTrack(var11, STRETCH_ARM_Z);
                     float var33 = sampleTrack(var11, STRETCH_BODY_X);
                     float var36 = sampleTrack(var11, STRETCH_HEAD_X);
                     float var38 = class_3532.method_15363(-var33 * 2.4F, 0.0F, 0.45F) * var10;
                     var0.field_3398.field_3656 -= var38;
                     var0.field_3391.field_3656 -= var38 * 0.7F;
                     var0.field_27433.field_3656 -= var38;
                     var0.field_3401.field_3656 -= var38;
                     var0.field_3391.field_3654 = class_3532.method_16439(var10, var0.field_3391.field_3654, var33);
                     var0.field_3398.field_3654 = class_3532.method_16439(var10, var0.field_3398.field_3654, var36);
                     var0.field_3398.field_3674 = class_3532.method_16439(var10, var0.field_3398.field_3674, class_3532.method_15374(var11 * 2.2F) * 0.04F);
                     var0.field_3401.field_3654 = class_3532.method_16439(var10, var0.field_3401.field_3654, var26);
                     var0.field_27433.field_3654 = class_3532.method_16439(var10, var0.field_27433.field_3654, var26);
                     var0.field_3401.field_3674 = class_3532.method_16439(var10, var0.field_3401.field_3674, var29);
                     var0.field_27433.field_3674 = class_3532.method_16439(var10, var0.field_27433.field_3674, -var29);
                     syncAllOuterLayers(var0);
                     return;
                  case 19:
                     float var25 = sampleTrack(var11, GROOM_RARM_X);
                     float var28 = sampleTrack(var11, GROOM_RARM_Y);
                     float var32 = sampleTrack(var11, GROOM_HEAD_Z);
                     float var35 = sampleTrack(var11, GROOM_HEAD_X);
                     var0.field_3401.field_3654 = class_3532.method_16439(var10, var0.field_3401.field_3654, var25);
                     var0.field_3401.field_3675 = class_3532.method_16439(var10, var0.field_3401.field_3675, var28);
                     var0.field_3401.field_3674 = class_3532.method_16439(var10, var0.field_3401.field_3674, -0.22F);
                     var0.field_27433.field_3654 = class_3532.method_16439(var10, var0.field_27433.field_3654, -0.14F);
                     var0.field_27433.field_3674 = class_3532.method_16439(var10, var0.field_27433.field_3674, -0.06F);
                     var0.field_3398.field_3654 = class_3532.method_16439(var10, var0.field_3398.field_3654, var35);
                     var0.field_3398.field_3675 = class_3532.method_16439(var10, var0.field_3398.field_3675, -0.12F);
                     var0.field_3398.field_3674 = class_3532.method_16439(var10, var0.field_3398.field_3674, var32);
                     syncAllOuterLayers(var0);
                     return;
                  case 20:
                     float var24 = sampleTrack(var11, LOOK_HEAD_Y);
                     float var13 = sampleTrack(var11, LOOK_HEAD_Z);
                     float var31 = sampleTrack(var11, LOOK_BODY_Y);
                     var0.field_3391.field_3675 = class_3532.method_16439(var10, var0.field_3391.field_3675, var31);
                     attachShouldersToBodyYaw(var0, var0.field_3391.field_3675);
                     var0.field_3398.field_3675 = class_3532.method_16439(var10, var0.field_3398.field_3675, var24);
                     var0.field_3398.field_3674 = class_3532.method_16439(var10, var0.field_3398.field_3674, var13);
                     var0.field_3398.field_3654 = class_3532.method_16439(var10, var0.field_3398.field_3654, -0.04F);
                     var0.field_27433.field_3654 = class_3532.method_16439(var10, var0.field_27433.field_3654, -0.34F);
                     var0.field_27433.field_3674 = class_3532.method_16439(var10, var0.field_27433.field_3674, -0.22F);
                     var0.field_3401.field_3674 = class_3532.method_16439(var10, var0.field_3401.field_3674, 0.08F);
                     syncAllOuterLayers(var0);
                     return;
               }
            }

            if (var9 != 0 && var10 > 0.005F) {
               switch (var9) {
                  case 1:
                  case 5:
                  case 13:
                     var7 = class_3532.method_15374(var11 * 10.0F) * 0.05F * var10;
                     break;
                  case 2:
                     var7 = class_3532.method_15374(var11 * 12.0F) * 0.04F * var10;
                     break;
                  case 3:
                     var7 = class_3532.method_15374(var11 * 11.0F) * 0.09F * var10;
                  case 4:
                  case 6:
                  case 9:
                  case 10:
                  case 11:
                  case 15:
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  case 21:
                  case 22:
                  default:
                     break;
                  case 7:
                  case 8:
                     var7 = 0.11F * var10;
                     break;
                  case 12:
                     var7 = class_3532.method_15374(var11 * 6.5F) * 0.08F * var10;
                     break;
                  case 14:
                     var7 = 0.08F * var10;
                     break;
                  case 23:
                     var7 = class_3532.method_15374(var11 * 1.4F) * 0.085F * var10;
                     break;
                  case 24:
                     var0.field_3398.field_3654 = class_3532.method_15363(var0.field_3398.field_3654 + 0.22F * var10, -1.2F, 1.0F);
                     var0.field_3391.field_3654 += 0.06F * var10;
                     if (!var1.field_6252 && !var1.method_6115()) {
                        var0.field_27433.field_3654 += 0.08F * var10;
                        var0.field_3401.field_3654 += 0.08F * var10;
                        var0.field_27433.field_3674 += 0.04F * var10;
                        var0.field_3401.field_3674 -= 0.04F * var10;
                     }

                     syncAllOuterLayers(var0);
                     break;
                  case 25:
                     var0.field_3398.field_3654 = class_3532.method_15363(var0.field_3398.field_3654 + 0.1F * var10, -1.2F, 1.0F);
                     var7 = 0.055F * var10;
                     if (!var1.field_6252 && !var1.method_6115() && var3 < 0.35F) {
                        var0.field_3401.field_3674 += 0.1F * var10;
                        var0.field_27433.field_3674 -= 0.1F * var10;
                        var0.field_3401.field_3654 -= 0.12F * var10;
                        var0.field_27433.field_3654 -= 0.12F * var10;
                     }

                     syncAllOuterLayers(var0);
                     break;
                  case 26:
                     if (!var1.field_6252 && !var1.method_6115()) {
                        var0.field_3401.field_3654 = class_3532.method_16439(var10, var0.field_3401.field_3654, -2.05F);
                        var0.field_3401.field_3674 = class_3532.method_16439(
                           var10, var0.field_3401.field_3674, 0.22F + class_3532.method_15374(var11 * 11.5F) * 0.26F
                        );
                        var0.field_3486.method_17138(var0.field_3401);
                     }

                     var7 = 0.09F * var10;
               }
            }

            if (Math.abs(var7) > 0.001F) {
               var0.field_3398.field_3674 = var7;
            }

            var0.field_3394.method_17138(var0.field_3398);
         } else {
            var0.field_3394.method_17138(var0.field_3398);
         }
      }
   }

   public static void safeRegisterItemProperty(class_1792 var0, class_2960 var1, class_6395 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         try {
            for (Method var6 : class_5272.class.getDeclaredMethods()) {
               if (var6.getParameterCount() == 3) {
                  Class[] var7 = var6.getParameterTypes();
                  if (var7[0] == class_1792.class && var7[1] == class_2960.class && var7[2] == class_6395.class) {
                     var6.setAccessible(true);
                     var6.invoke(null, var0, var1, var2);
                     return;
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   private static final class EmoteState {
      final int emoteId;
      long startMs;
      long endMs;
      long cancelStartMs = -1L;

      EmoteState(int var1, long var2, float var4) {
         this.emoteId = var1;
         this.startMs = var2;
         this.endMs = var2 + (long)var4;
      }
   }
}
