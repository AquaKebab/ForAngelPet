package com.boryaaddon.network;

import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;
import net.minecraft.server.MinecraftServer;

public final class BoryaUpdate28Network {
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> LAST_SERVER_LINE_MS = new ConcurrentHashMap<>();
   private static volatile int serverExtraMask = 0;
   private static volatile boolean commonRegistered = false;
   private static volatile boolean serverRegistered = false;
   private static final String[] OBS_LINES = new String[]{
      "Ого, у тебя OBS запущен! Мы что, прямо сейчас в ролик попадём? Поправлю ушки!",
      "Эй, ты нас записываешь? Скажи потом, что в кадре я получился лучше крипера!",
      "Тихо... слышу, как пишется видео! Обещаю не тупить на камеру — почти!"
   };
   private static final String[] DISCORD_LINES = new String[]{
      "Ты там в Дискорде сидишь? Передай им привет от кота, только не забудь кто тут главный напарник!",
      "Сидишь в голосовом, а со мной в чате не болтаешь... Ладно, я подслушивать не буду!"
   };
   private static final String[] OBS_AND_DISCORD_LINES = new String[]{"И с кем-то в Дискорде сидишь, и запись идёт! Вы там целый сериал снимаете?"};
   private static final String[] TELEGRAM_LINES = new String[]{
      "Опять в Телеграме переписываешься? Главное не забудь меня покормить!", "Слышал уведомление из Телеграма... Или это мне почудилось?"
   };
   private static final String[] MUSIC_LINES = new String[]{
      "Хороший трек играет? Жалко я через наушники не слышу — зато могу потанцевать!", "Ты под музыку играешь? Ну да, с ритмом и копать веселее!"
   };
   private static final String[] ALTTAB_LINES = new String[]{
      "О, вернулся! Ты так надолго свернул игру, я уже думал ты уснул за клавиатурой!",
      "Ну наконец-то! Пока ты там был в другом окне, я тут за тебя обстановку караулил!"
   };
   private static final String[] NIGHT_LINES = new String[]{
      "Уже глубокая ночь на часах... Может ещё один заход — и пора спать, а то я сам зеваю?",
      "Ого, полуночная смена? Ладно, коты ночью хорошо видят, я с тобой до конца!"
   };
   private static final String[] VR_LINES = new String[]{"Ого, ты сегодня в VR-шлеме прямо ко мне зашёл! Маши руками осторожнее — усы заденешь!"};

   private BoryaUpdate28Network() {
   }

   public static void clearAll() {
      LAST_SERVER_LINE_MS.clear();
      serverExtraMask = 0;
   }

   public static void registerCommon() {
      if (!commonRegistered) {
         commonRegistered = true;
         PayloadTypeRegistry.playC2S().register(BoryaUpdate28Network.FourthWallEventPayload.TYPE, BoryaUpdate28Network.FourthWallEventPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaUpdate28Network.FourthWallControlPayload.TYPE, BoryaUpdate28Network.FourthWallControlPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE, BoryaUpdate28Network.WardrobeExtraSyncPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE, BoryaUpdate28Network.WardrobeExtraSyncPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaUpdate28Network.RequestSkillsSyncPayload.TYPE, BoryaUpdate28Network.RequestSkillsSyncPayload.CODEC);
      }
   }

   public static void registerServerReceivers() {
      if (!serverRegistered) {
         serverRegistered = true;
         ServerPlayNetworking.registerGlobalReceiver(BoryaUpdate28Network.FourthWallEventPayload.TYPE, (var0, var1) -> {
            class_3222 var2 = var1.player();
            String var3 = var0.eventKey();
            var1.server().execute(() -> handleFourthWallEvent(var2, var3));
         });
         ServerPlayNetworking.registerGlobalReceiver(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE, (var0, var1) -> {
            int var2 = var0.extraMask() & 511;
            var1.server().execute(() -> {
               serverExtraMask = var2;
               BoryaDiaryData var2x = BoryaDiaryData.get(var1.server());
               if (var2x != null) {
                  var2x.setExtraOutfitMask(var2);
               }

               BoryaUpdate28Network.WardrobeExtraSyncPayload var3 = new BoryaUpdate28Network.WardrobeExtraSyncPayload(var2);

               for (class_3222 var5 : PlayerLookup.all(var1.server())) {
                  if (ServerPlayNetworking.canSend(var5, BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE)) {
                     ServerPlayNetworking.send(var5, var3);
                  }
               }
            });
         });
         ServerPlayNetworking.registerGlobalReceiver(BoryaUpdate28Network.RequestSkillsSyncPayload.TYPE, (var0, var1) -> {
            class_3222 var2 = var1.player();
            MinecraftServer var3 = var1.server();
            if (var2 != null && var3 != null) {
               var3.execute(() -> {
                  if (!var2.method_14239()) {
                     BoryaPetNetwork.tickServerMainBranchProgress(var3);
                     BoryaPetNetwork.forceSendWorldSkillsTo(var2, var3);

                     try {
                        AddonSkillsData var2x = AddonSkillsData.get(var3);
                        if (var2x != null) {
                           AddonNetworking.syncTo(var2, var2x);
                        }
                     } catch (Throwable var3x) {
                     }
                  }
               });
            }
         });
      }
   }

   public static void sendWardrobeExtraTo(class_3222 var0) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE)) {
         BoryaDiaryData var1 = var0.method_5682() != null ? BoryaDiaryData.get(var0.method_5682()) : null;
         if (var1 != null && var1.hasSavedExtraOutfit()) {
            serverExtraMask = var1.getExtraOutfitMask();
            ServerPlayNetworking.send(var0, new BoryaUpdate28Network.WardrobeExtraSyncPayload(serverExtraMask));
         } else if (serverExtraMask != 0) {
            ServerPlayNetworking.send(var0, new BoryaUpdate28Network.WardrobeExtraSyncPayload(serverExtraMask));
         }
      }
   }

   public static void sendControlTo(class_3222 var0, String var1) {
      if (var0 != null && ServerPlayNetworking.canSend(var0, BoryaUpdate28Network.FourthWallControlPayload.TYPE)) {
         ServerPlayNetworking.send(var0, new BoryaUpdate28Network.FourthWallControlPayload(var1));
      }
   }

   private static void handleFourthWallEvent(class_3222 var0, String var1) {
      if (var0 != null && var0.method_5805() && !var0.method_7325() && var1 != null) {
         String[] var2 = switch (var1) {
            case "obs_running" -> OBS_LINES;
            case "discord_running" -> DISCORD_LINES;
            case "obs_and_discord" -> OBS_AND_DISCORD_LINES;
            case "telegram_running" -> TELEGRAM_LINES;
            case "music_running" -> MUSIC_LINES;
            case "returned_from_alttab" -> ALTTAB_LINES;
            case "late_night" -> NIGHT_LINES;
            case "vr_active" -> VR_LINES;
            default -> null;
         };
         if (var2 != null && var2.length != 0) {
            long var11 = System.currentTimeMillis();
            Long var5 = LAST_SERVER_LINE_MS.get(var0.method_5667());
            if (var5 == null || var11 - var5 >= 60000L) {
               if (var0.method_37908() instanceof class_3218 var6) {
                  BoryaEntity var12 = BoryaMultiplayerHelper.findOwnedBorya(var6, var0, 24.0);
                  if (var12 != null
                     && var12.method_5805()
                     && !var12.погиб()
                     && !var12.вОбмороке()
                     && !var12.method_6113()
                     && var12.method_5968() == null
                     && !var12.неДоРазговоров()) {
                     LAST_SERVER_LINE_MS.put(var0.method_5667(), var11);
                     String var8 = var2[RNG.nextInt(var2.length)];
                     String var9 = "late_night".equals(var1) ? "спокойно" : ("returned_from_alttab".equals(var1) ? "радость" : "удивление");
                     int var10 = "late_night".equals(var1) ? 3 : ("returned_from_alttab".equals(var1) ? 9 : 6);
                     PortalAndDimensionHelper.facePointSmoothly(var12, var0.method_33571());
                     AddonSpeech.speakExact(var12, var8, var9, var10, null, var0.method_33571());
                  }
               }
            }
         }
      }
   }

   public record FourthWallControlPayload(String action) implements class_8710 {
      public static final class_9154<BoryaUpdate28Network.FourthWallControlPayload> TYPE = new class_9154(
         class_2960.method_60655("boryaaddon", "fourth_wall_control")
      );
      public static final class_9139<class_2540, BoryaUpdate28Network.FourthWallControlPayload> CODEC = class_9139.method_56437(
         (var0, var1) -> var0.method_10788(var1.action == null ? "" : var1.action, 32),
         var0 -> new BoryaUpdate28Network.FourthWallControlPayload(var0.method_10800(32))
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record FourthWallEventPayload(String eventKey) implements class_8710 {
      public static final class_9154<BoryaUpdate28Network.FourthWallEventPayload> TYPE = new class_9154(
         class_2960.method_60655("boryaaddon", "fourth_wall_event")
      );
      public static final class_9139<class_2540, BoryaUpdate28Network.FourthWallEventPayload> CODEC = class_9139.method_56437(
         (var0, var1) -> var0.method_10788(var1.eventKey == null ? "" : var1.eventKey, 32),
         var0 -> new BoryaUpdate28Network.FourthWallEventPayload(var0.method_10800(32))
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record RequestSkillsSyncPayload() implements class_8710 {
      public static final class_9154<BoryaUpdate28Network.RequestSkillsSyncPayload> TYPE = new class_9154(
         class_2960.method_60655("boryaaddon", "request_skills_sync")
      );
      public static final class_9139<class_2540, BoryaUpdate28Network.RequestSkillsSyncPayload> CODEC = class_9139.method_56437(
         (var0, var1) -> {}, var0 -> new BoryaUpdate28Network.RequestSkillsSyncPayload()
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public record WardrobeExtraSyncPayload(int extraMask) implements class_8710 {
      public static final class_9154<BoryaUpdate28Network.WardrobeExtraSyncPayload> TYPE = new class_9154(
         class_2960.method_60655("boryaaddon", "wardrobe_extra_sync")
      );
      public static final class_9139<class_2540, BoryaUpdate28Network.WardrobeExtraSyncPayload> CODEC = class_9139.method_56437(
         (var0, var1) -> var0.method_10804(var1.extraMask()), var0 -> new BoryaUpdate28Network.WardrobeExtraSyncPayload(var0.method_10816())
      );

      public class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }
}
