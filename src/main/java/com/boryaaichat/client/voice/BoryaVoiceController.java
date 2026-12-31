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
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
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
   private static class_304 pushToTalkKey;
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
         pushToTalkKey = KeyBindingHelper.registerKeyBinding(new class_304("key.boryaaichat.push_to_talk", class_307.field_1668, 85, "category.boryaaichat"));
         ClientTickEvents.END_CLIENT_TICK.register(BoryaVoiceController::onClientTick);
         ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> resetAll());
      }
   }

   private static void onClientTick(class_310 var0) {
      if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         if (var0.field_1755 != null) {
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
               while (pushToTalkKey.method_1436()) {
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

   private static void finishRecording(class_310 var0, BoryaAiConfig var1) {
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
                           if (var0.field_1724 != null && var0.field_1687 != null) {
                              if (var3xx == null && var2xx != null && var2xx.ok()) {
                                 String var5xx = var2xx.text() != null ? var2xx.text().trim() : "";
                                 if (var5xx.isEmpty()) {
                                    showToast("Не расслышал — скажи чуть чётче", -4669232, 2200L);
                                 } else {
                                    if (ClientPlayNetworking.canSend(BoryaVoiceNetwork.VoiceTranscriptPayload.TYPE)) {
                                       ClientPlayNetworking.send(new BoryaVoiceNetwork.VoiceTranscriptPayload(var5xx));
                                    } else if (var0.field_1724.field_3944 != null) {
                                       var0.field_1724.field_3944.method_45730("borya " + var5xx);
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

   private static boolean isPushToTalkDown(class_310 var0) {
      if (pushToTalkKey == null || pushToTalkKey.method_1415()) {
         return false;
      }

      if (pushToTalkKey.method_1434()) {
         return true;
      }

      try {
         class_306 var1 = KeyBindingHelper.getBoundKeyOf(pushToTalkKey);
         if (var1 == null || var1.equals(class_3675.field_16237)) {
            return false;
         }

         long var2 = var0.method_22683().method_4490();
         if (var1.method_1442() == class_307.field_1668) {
            return var1.method_1444() > 0 && class_3675.method_15987(var2, var1.method_1444());
         }

         if (var1.method_1442() == class_307.field_1672) {
            return var1.method_1444() >= 0 && GLFW.glfwGetMouseButton(var2, var1.method_1444()) == 1;
         }
      } catch (Throwable var4) {
      }

      return false;
   }

   public static void setBoundKey(class_306 var0) {
      if (pushToTalkKey != null && var0 != null) {
         try {
            pushToTalkKey.method_1422(var0);
            class_304.method_1426();
            class_310 var1 = class_310.method_1551();
            if (var1 != null && var1.field_1690 != null) {
               var1.field_1690.method_1640();
            }
         } catch (Throwable var2) {
         }
      }
   }

   public static void resetBoundKeyToDefault() {
      setBoundKey(class_307.field_1668.method_1447(85));
   }

   public static String getKeyLabel() {
      if (pushToTalkKey == null) {
         return "U";
      }

      try {
         String var0 = pushToTalkKey.method_16007().getString();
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
