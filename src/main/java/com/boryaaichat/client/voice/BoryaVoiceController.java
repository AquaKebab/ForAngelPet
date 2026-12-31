package com.boryaaichat.client.voice;

import com.boryaaichat.BoryaAiConfig;
import com.boryaaichat.voice.BoryaVoiceNetwork;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import org.lwjgl.glfw.GLFW;

public final class BoryaVoiceController {
   private static final int KEY_U = 85;
   private static final long MIN_HOLD_MS = 220L;
   private static final float MIN_SPEECH_RMS = 0.0025F;
   private static final long POST_ROLL_MS = 220L;
   private static final String CLEAN_STT_PROMPT = "Боря, привет! Как дела? Пойдём дерево добывать, наруби дерево, брёвна, доски, камень, уголь, железо, алмазы, еда, рыба. Иди за мной, ко мне, стой, домой, в шахту, в портал, построй столб, верстак, сундук, факел, бей крипера.";
   private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
   private static final AtomicInteger SESSION_GEN = new AtomicInteger(0);
   private static final BoryaMicRecorder RECORDER = new BoryaMicRecorder();
   private static KeyMapping pushToTalkKey;
   private static volatile BoryaVoiceController.State state = BoryaVoiceController.State.IDLE;
   private static volatile String toastText = "";
   private static volatile int toastColor = -8656756;
   private static volatile long toastUntilMs = 0L;
   private static int listenPulseTicks = 0;
   private static long lastCooldownUntilMs = 0L;
   private static boolean disabledWarnShownForPress = false;

   private BoryaVoiceController() {
   }

   public static void registerClient() {
      if (REGISTERED.compareAndSet(false, true)) {
         pushToTalkKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.boryaaichat.push_to_talk", Type.KEYSYM, 85, "category.boryaaichat"));
         ClientTickEvents.END_CLIENT_TICK.register(BoryaVoiceController::onClientTick);
         ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> resetAll());
      }
   }

   private static void onClientTick(Minecraft var0) {
      if (var0 != null && var0.player != null && var0.level != null) {
         if (var0.screen != null) {
            if (state == BoryaVoiceController.State.RECORDING) {
               SESSION_GEN.incrementAndGet();
               RECORDER.cancel();
               state = BoryaVoiceController.State.IDLE;
               sendListenState(false);
            }

            disabledWarnShownForPress = false;
         } else {
            boolean var1 = isPushToTalkDown(var0);
            if (pushToTalkKey != null) {
               while (pushToTalkKey.consumeClick()) {
               }
            }

            BoryaAiConfig var2 = BoryaAiConfig.get();
            if (state == BoryaVoiceController.State.RECORDING) {
               if (var1 && !RECORDER.isMaxDurationReached()) {
                  listenPulseTicks++;
                  if (listenPulseTicks >= 25) {
                     listenPulseTicks = 0;
                     sendListenState(true);
                  }
               } else {
                  finishRecording(var0, var2);
               }
            } else if (state != BoryaVoiceController.State.TRANSCRIBING) {
               if (!var1) {
                  disabledWarnShownForPress = false;
               } else if (var2.enabled && var2.voiceEnabled) {
                  long var6 = System.currentTimeMillis();
                  if (var6 >= lastCooldownUntilMs) {
                     String var5 = RECORDER.start(var2.voiceMicName, var2.voiceMaxSeconds);
                     if (var5 != null) {
                        lastCooldownUntilMs = var6 + 1200L;
                        showToast(var5, -34182, 2800L);
                     } else {
                        SESSION_GEN.incrementAndGet();
                        state = BoryaVoiceController.State.RECORDING;
                        listenPulseTicks = 0;
                        clearToast();
                        sendListenState(true);
                     }
                  }
               } else {
                  if (!disabledWarnShownForPress) {
                     disabledWarnShownForPress = true;
                     String var3 = !var2.enabled ? "ИИ-чат выключен (/boryaai on)" : "Голос выключен (/boryavoice on)";
                     showToast(var3, -21931, 2200L);
                  }
               }
            }
         }
      } else {
         if (state == BoryaVoiceController.State.RECORDING) {
            SESSION_GEN.incrementAndGet();
            RECORDER.cancel();
            state = BoryaVoiceController.State.IDLE;
         }

         disabledWarnShownForPress = false;
      }
   }

   private static void finishRecording(Minecraft var0, BoryaAiConfig var1) {
      int var2 = SESSION_GEN.get();
      long var3 = RECORDER.getElapsedMs();
      state = BoryaVoiceController.State.TRANSCRIBING;
      sendListenState(false);
      lastCooldownUntilMs = System.currentTimeMillis() + 450L;
      if (var3 < 220L) {
         RECORDER.cancel();
         state = BoryaVoiceController.State.IDLE;
         showToast("Удерживай [" + getKeyLabel() + "], пока говоришь", -10133, 2000L);
      } else {
         String var5 = buildSceneSttPrompt();
         RECORDER.stopAndBuildWavAsync(220L).whenComplete((var4, var5x) -> {
            if (var2 == SESSION_GEN.get()) {
               if (var5x == null && var4 != null && var4.ok()) {
                  if (var4.peakRms() < 0.0025F) {
                     var0.execute(() -> {
                        if (var2 == SESSION_GEN.get()) {
                           state = BoryaVoiceController.State.IDLE;
                           showToast("Микрофон не услышал голос (проверь в настройках)", -10133, 2800L);
                        }
                     });
                  } else {
                     BoryaVoiceSttClient.transcribeAsync(var4.wavBytes(), var1, var5).whenComplete((var2xx, var3xx) -> var0.execute(() -> {
                        if (var2 == SESSION_GEN.get()) {
                           state = BoryaVoiceController.State.IDLE;
                           if (var0.player != null && var0.level != null) {
                              if (var3xx == null && var2xx != null && var2xx.ok()) {
                                 String var5xx = var2xx.text() != null ? var2xx.text().trim() : "";
                                 if (var5xx.isEmpty()) {
                                    showToast("Не расслышал — скажи чуть чётче", -4669232, 2200L);
                                 } else {
                                    if (ClientPlayNetworking.canSend(BoryaVoiceNetwork.VoiceTranscriptPayload.TYPE)) {
                                       ClientPlayNetworking.send(new BoryaVoiceNetwork.VoiceTranscriptPayload(var5xx));
                                    } else if (var0.player.connection != null) {
                                       var0.player.connection.sendCommand("borya " + var5xx);
                                    }

                                    showToast("«" + trimTo(var5xx, 44) + "»", -8656756, 2600L);
                                 }
                              } else {
                                 String var4x = var3xx != null ? "Ошибка сети STT" : (var2xx != null ? var2xx.error() : "Ошибка STT");
                                 showToast(var4x, -34182, 3200L);
                              }
                           }
                        }
                     }));
                  }
               } else {
                  var0.execute(() -> {
                     if (var2 == SESSION_GEN.get()) {
                        state = BoryaVoiceController.State.IDLE;
                        String var2xx = var4 != null && var4.error() != null ? var4.error() : "Ошибка записи";
                        showToast(var2xx, -34182, 2600L);
                     }
                  });
               }
            }
         });
      }
   }

   private static String buildSceneSttPrompt() {
      return "Боря, привет! Как дела? Пойдём дерево добывать, наруби дерево, брёвна, доски, камень, уголь, железо, алмазы, еда, рыба. Иди за мной, ко мне, стой, домой, в шахту, в портал, построй столб, верстак, сундук, факел, бей крипера.";
   }

   private static void sendListenState(boolean var0) {
      try {
         if (ClientPlayNetworking.canSend(BoryaVoiceNetwork.VoiceListenStatePayload.TYPE)) {
            ClientPlayNetworking.send(new BoryaVoiceNetwork.VoiceListenStatePayload(var0));
         }
      } catch (Throwable var2) {
      }
   }

   private static void resetAll() {
      SESSION_GEN.incrementAndGet();
      RECORDER.cancel();
      state = BoryaVoiceController.State.IDLE;
      listenPulseTicks = 0;
      disabledWarnShownForPress = false;
      clearToast();
   }

   private static void showToast(String var0, int var1, long var2) {
      toastText = var0 != null ? var0 : "";
      toastColor = var1;
      toastUntilMs = System.currentTimeMillis() + var2;
   }

   private static void clearToast() {
      toastText = "";
      toastUntilMs = 0L;
   }

   private static String trimTo(String var0, int var1) {
      if (var0 == null) {
         return "";
      } else {
         return var0.length() <= var1 ? var0 : var0.substring(0, var1 - 1) + "…";
      }
   }

   public static BoryaVoiceController.State getState() {
      return state;
   }

   public static float getCurrentRms() {
      return RECORDER.getCurrentRms();
   }

   public static long getElapsedMs() {
      return RECORDER.getElapsedMs();
   }

   public static int getMaxSeconds() {
      return BoryaAiConfig.get().voiceMaxSeconds;
   }

   public static String getToastText() {
      return System.currentTimeMillis() <= toastUntilMs ? toastText : "";
   }

   public static int getToastColor() {
      return toastColor;
   }

   private static boolean isPushToTalkDown(Minecraft var0) {
      if (pushToTalkKey == null || pushToTalkKey.isUnbound()) {
         return false;
      }

      if (pushToTalkKey.isDown()) {
         return true;
      }

      try {
         Key var1 = KeyBindingHelper.getBoundKeyOf(pushToTalkKey);
         if (var1 == null || var1.equals(InputConstants.UNKNOWN)) {
            return false;
         }

         long var2 = var0.getWindow().handle();
         if (var1.getType() == Type.KEYSYM) {
            return var1.getValue() > 0 && InputConstants.isKeyDown(var2, var1.getValue());
         }

         if (var1.getType() == Type.MOUSE) {
            return var1.getValue() >= 0 && GLFW.glfwGetMouseButton(var2, var1.getValue()) == 1;
         }
      } catch (Throwable var4) {
      }

      return false;
   }

   public static void setBoundKey(Key var0) {
      if (pushToTalkKey != null && var0 != null) {
         try {
            pushToTalkKey.setKey(var0);
            KeyMapping.resetMapping();
            Minecraft var1 = Minecraft.getInstance();
            if (var1 != null && var1.options != null) {
               var1.options.save();
            }
         } catch (Throwable var2) {
         }
      }
   }

   public static void resetBoundKeyToDefault() {
      setBoundKey(Type.KEYSYM.getOrCreate(85));
   }

   public static String getKeyLabel() {
      if (pushToTalkKey == null) {
         return "U";
      }

      try {
         String var0 = pushToTalkKey.getTranslatedKeyMessage().getString();
         return var0 != null && !var0.isBlank() ? var0 : "U";
      } catch (Throwable var1) {
         return "U";
      }
   }

   public enum State {
      IDLE,
      RECORDING,
      TRANSCRIBING;
   }
}
