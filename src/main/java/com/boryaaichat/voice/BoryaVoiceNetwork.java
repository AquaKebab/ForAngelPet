package com.boryaaichat.voice;

import com.boryaaichat.BoryaActionBridge;
import com.boryaaichat.BoryaAiChatManager;
import com.boryaaichat.BoryaAiConfig;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;

public final class BoryaVoiceNetwork {
   private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
   private static final Map<UUID, Long> LAST_VOICE_MS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaVoiceNetwork.SkyLookHold> SKY_LOOK_HOLDS = new ConcurrentHashMap<>();

   private BoryaVoiceNetwork() {
   }

   public static void holdSkyGaze(BoryaEntity var0, ServerLevel var1, int var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.isSleeping()) {
         long var3 = var1.getGameTime() + Math.max(10, Math.min(80, var2));
         SKY_LOOK_HOLDS.put(var0.getUUID(), new BoryaVoiceNetwork.SkyLookHold(var1, var3));
         tiltUpAtSky(var0);
      }
   }

   private static void tiltUpAtSky(BoryaEntity var0) {
      try {
         var0.getLookControl().setLookAt(var0.getX(), var0.getEyeY() + 18.0, var0.getZ(), 70.0F, 85.0F);
         var0.setXRot(-65.0F);
      } catch (Throwable var2) {
      }
   }

   private static void tickSkyGazeHolds(MinecraftServer var0) {
      if (!SKY_LOOK_HOLDS.isEmpty()) {
         Iterator var1 = SKY_LOOK_HOLDS.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            BoryaVoiceNetwork.SkyLookHold var3 = (BoryaVoiceNetwork.SkyLookHold)var2.getValue();
            if (var3 != null && var3.level() != null && var3.level().getGameTime() < var3.untilTick()) {
               if (var3.level().getEntity((UUID)var2.getKey()) instanceof BoryaEntity var5
                  && var5.isAlive()
                  && !var5.isSleeping()
                  && var5.getTarget() == null) {
                  tiltUpAtSky(var5);
               } else {
                  var1.remove();
               }
            } else {
               var1.remove();
            }
         }
      }
   }

   public static void registerCommon() {
      if (REGISTERED.compareAndSet(false, true)) {
         PayloadTypeRegistry.playC2S().register(BoryaVoiceNetwork.VoiceListenStatePayload.TYPE, BoryaVoiceNetwork.VoiceListenStatePayload.CODEC);
         PayloadTypeRegistry.playC2S().register(BoryaVoiceNetwork.VoiceTranscriptPayload.TYPE, BoryaVoiceNetwork.VoiceTranscriptPayload.CODEC);
         ServerTickEvents.END_SERVER_TICK.register((EndTick)var0 -> {
            tickSkyGazeHolds(var0);
            BoryaSmartBuildTask.tickAll(var0);
            BoryaSmartOrders.tickAll(var0);
            BoryaTaskQueue.tickAll(var0);
         });
         ServerPlayNetworking.registerGlobalReceiver(BoryaVoiceNetwork.VoiceListenStatePayload.TYPE, (var0, var1) -> {
            ServerPlayer var2 = var1.player();
            if (var2 != null && var1.server() != null) {
               boolean var3 = var0.listening();
               var1.server().execute(() -> {
                  if (!var2.hasDisconnected() && var2.isAlive()) {
                     BoryaAiConfig var2x = BoryaAiConfig.get();
                     if (var2x.enabled && var2x.voiceEnabled) {
                        ServerLevel var3x = var2.level();
                        if (var3x != null) {
                           BoryaEntity var4 = BoryaActionBridge.findBoryaForPlayer(var3x, var2, Math.max(32.0, var2x.hearRadius), true);
                           if (var4 != null && var3) {
                              try {
                                 var4.getLookControl().setLookAt(var2.getX(), var2.getEyeY(), var2.getZ(), 50.0F, 50.0F);
                              } catch (Throwable var6) {
                              }

                              BoryaActionBridge.playThinkingCue(var4);
                           }
                        }
                     }
                  }
               });
            }
         });
         ServerPlayNetworking.registerGlobalReceiver(
            BoryaVoiceNetwork.VoiceTranscriptPayload.TYPE,
            (var0, var1) -> {
               ServerPlayer var2 = var1.player();
               if (var2 != null && var1.server() != null) {
                  String var3 = var0.text();
                  var1.server()
                     .execute(
                        () -> {
                           if (!var2.hasDisconnected() && var2.isAlive()) {
                              BoryaAiConfig var2x = BoryaAiConfig.get();
                              if (!var2x.enabled) {
                                 var2.sendSystemMessage(Component.literal("§e[Боря ИИ] §7ИИ-чат сейчас выключен. Включить: §f/boryaai on"));
                              } else if (!var2x.voiceEnabled) {
                                 var2.sendSystemMessage(Component.literal("§e[Боря ИИ] §7Голосовой ввод выключен. Включить: §f/boryavoice on"));
                              } else {
                                 String var3x = sanitizeTranscript(var3);
                                 if (!var3x.isEmpty()) {
                                    long var4 = System.currentTimeMillis();
                                    Long var6 = LAST_VOICE_MS.get(var2.getUUID());
                                    if (var6 == null || var4 - var6 >= 500L) {
                                       LAST_VOICE_MS.put(var2.getUUID(), var4);
                                       if (var2x.voiceShowEcho) {
                                          var2.sendSystemMessage(Component.literal("§6[Голос] §fТы §8» §7«" + var3x + "»"));
                                       }

                                       BoryaAiConfig.LOGGER.info("[BoryaAI-Voice] {} spoke: {}", var2.getName().getString(), var3x);
                                       if (isLikelyGarbledStt(var3x)) {
                                          ServerLevel var7 = var2.level();
                                          BoryaEntity var8 = var7 != null
                                             ? BoryaActionBridge.findBoryaForPlayer(var7, var2, Math.max(32.0, var2x.hearRadius), true)
                                             : null;
                                          if (var8 != null) {
                                             BoryaSmartOrders.reportToPlayer(var8, var7, var2.getUUID(), "Чёт тебя плохо расслышал — повтори ещё раз?");
                                          } else {
                                             var2.sendSystemMessage(Component.literal("§6✦ Боря §8» §fЧёт тебя плохо расслышал — повтори ещё раз?"));
                                          }
                                       } else {
                                          BoryaAiChatManager.handleChat(var2, var3x, true);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     );
               }
            }
         );
      }
   }

   public static void clearRuntimeState() {
      LAST_VOICE_MS.clear();
      SKY_LOOK_HOLDS.clear();
      BoryaSmartBuildTask.clearAll();
      BoryaSmartOrders.clearAll();
      BoryaTaskQueue.clearAll();
   }

   public static boolean isLikelyGarbledStt(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
         if (Pattern.compile("(?u)\\b([а-я]{1,2})-\\1\\b").matcher(var1).find()) {
            return true;
         }

         String[] var2 = var1.replaceAll("[^а-яa-z0-9\\s]", " ").trim().split("\\s+");
         if (var2.length == 0) {
            return true;
         }

         int var3 = 0;

         for (String var7 : var2) {
            if (var7.length() <= 2
               && !var7.equals("го")
               && !var7.equals("да")
               && !var7.equals("не")
               && !var7.equals("на")
               && !var7.equals("в")
               && !var7.equals("к")
               && !var7.equals("с")
               && !var7.equals("и")
               && !var7.equals("я")
               && !var7.equals("ты")
               && !var7.equals("он")
               && !var7.equals("мы")
               && !var7.equals("вы")
               && !var7.equals("до")
               && !var7.equals("от")
               && !var7.equals("по")
               && !var7.equals("за")
               && !var7.equals("из")
               && !var7.equals("у")
               && !var7.equals("о")
               && !var7.equals("а")
               && !var7.equals("но")
               && !var7.equals("же")
               && !var7.equals("ли")
               && !var7.equals("ну")
               && !var7.equals("ок")
               && !var7.equals("тп")
               && !var7.equals("че")
               && !var7.equals("шо")
               && !var7.equals("ща")
               && !var7.equals("ту")
               && !var7.equals("то")
               && !var7.equals("ад")
               && !var7.equals("ко")) {
               var3++;
            }
         }

         return var2.length >= 4 && var3 >= 2;
      } else {
         return true;
      }
   }

   public static String sanitizeTranscript(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ').replaceAll("\\s+", " ").trim();
      var1 = var1.replaceAll("(^|[\\s,!.?«»\"'(])Боя(?=$|[\\s,!.?«»\"')])", "$1Боря");
      var1 = var1.replaceAll("(?i)^боя(?=$|[\\s,!.?«»\"')])", "Боря");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])на\\s+руб[еи](?=$|[\\s,!.?«»\"')])", "$1наруби");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])с\\s+руби(?=$|[\\s,!.?«»\"')])", "$1сруби");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])по\\s+руби(?=$|[\\s,!.?«»\"')])", "$1поруби");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])по\\s+строй(?=$|[\\s,!.?«»\"')])", "$1построй");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])вы\\s+копай(?=$|[\\s,!.?«»\"')])", "$1выкопай");
      var1 = var1.replaceAll("(?iu)(^|[\\s,!.?«»\"'(])дев[ие](?=\\s+(?:добы|руб|наруб|сруб|принес|надо|нужн))", "$1дерево");
      if (var1.length() > 280) {
         var1 = var1.substring(0, 280).trim();
      }

      return var1;
   }

   private record SkyLookHold(ServerLevel level, long untilTick) {
   }

   public record VoiceListenStatePayload(boolean listening) implements CustomPacketPayload {
      public static final Type<BoryaVoiceNetwork.VoiceListenStatePayload> TYPE = new Type(Identifier.fromNamespaceAndPath("boryaaichat", "voice_listen"));
      public static final StreamCodec<RegistryFriendlyByteBuf, BoryaVoiceNetwork.VoiceListenStatePayload> CODEC = CustomPacketPayload.codec(
         (var0, var1) -> var1.writeBoolean(var0.listening()), var0 -> new BoryaVoiceNetwork.VoiceListenStatePayload(var0.readBoolean())
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record VoiceTranscriptPayload(String text) implements CustomPacketPayload {
      public static final Type<BoryaVoiceNetwork.VoiceTranscriptPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("boryaaichat", "voice_transcript"));
      public static final StreamCodec<RegistryFriendlyByteBuf, BoryaVoiceNetwork.VoiceTranscriptPayload> CODEC = CustomPacketPayload.codec(
         (var0, var1) -> var1.writeUtf(var0.text() == null ? "" : var0.text(), 320),
         var0 -> new BoryaVoiceNetwork.VoiceTranscriptPayload(var0.readUtf(320))
      );

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}
