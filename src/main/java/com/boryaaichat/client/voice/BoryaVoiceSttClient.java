package com.boryaaichat.client.voice;

import com.boryaaichat.BoryaAiConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpTimeoutException;
import java.net.http.HttpClient.Version;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class BoryaVoiceSttClient {
   private static final String MINIMAL_RETRY_PROMPT = "Боря, дерево, камень.";
   private static final String[] CLIENT_HALLUCINATIONS = new String[]{
      "субтитры сделал",
      "субтитры создавал",
      "редактор субтитров",
      "продолжение следует",
      "спасибо за просмотр",
      "подписывайтесь на канал",
      "amara.org",
      "dimatorzok"
   };
   private static final String[] PROMPT_ECHO_MARKERS = new String[]{
      "постройся наверх, столб, портал", "наруби дерево, бревна, доски, камень", "иди за мной, ко мне, стой, домой, в шахту"
   };
   private static final ExecutorService HTTP_EXEC = Executors.newCachedThreadPool(var0 -> {
      Thread var1 = new Thread(var0, "BoryaVoice-HTTP");
      var1.setDaemon(true);
      return var1;
   });
   private static final HttpClient HTTP = HttpClient.newBuilder().version(Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(12L)).executor(HTTP_EXEC).build();

   private BoryaVoiceSttClient() {
   }

   public static CompletableFuture<BoryaVoiceSttClient.SttResult> transcribeAsync(byte[] var0, BoryaAiConfig var1) {
      return transcribeAsync(var0, var1, "");
   }

   public static CompletableFuture<BoryaVoiceSttClient.SttResult> transcribeAsync(byte[] var0, BoryaAiConfig var1, String var2) {
      if (var0 != null && var0.length >= 1000) {
         String var3 = var1 != null && var1.voiceSttUrl != null && !var1.voiceSttUrl.isBlank()
            ? var1.voiceSttUrl.trim()
            : "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
         String var4 = var1 != null && var1.clientId != null ? var1.clientId.trim() : "";
         return sendOnce(var0, var3, var2, var4)
            .thenCompose(
               var4x -> {
                  if (!var4x.ok()) {
                     boolean var9 = var4x.error() != null
                        && (
                           var4x.error().contains("не ответил")
                              || var4x.error().contains("Нет связи")
                              || var4x.error().contains("блокирует")
                              || var4x.error().contains("Ошибка STT (5")
                              || var4x.error().contains("Слишком часто")
                        );
                     if (var9) {
                        CompletableFuture var10 = CompletableFuture.runAsync(
                           () -> {}, CompletableFuture.delayedExecutor(350L, TimeUnit.MILLISECONDS, HTTP_EXEC)
                        );
                        return var10.<BoryaVoiceSttClient.SttResult>thenCompose(
                              var4xx -> CompletableFuture.supplyAsync(() -> sendViaUrlConnection(var0, var3, var2, var4), HTTP_EXEC)
                           )
                           .thenCompose(
                              var4xx -> {
                                 if (var4xx.ok()) {
                                    return CompletableFuture.completedFuture(var4xx);
                                 } else if (!var3.equalsIgnoreCase("https://borya-voice-stt.doxologong.workers.dev/v1/stt") && !var3.contains("workers.dev")) {
                                    BoryaAiConfig.LOGGER.info("[BoryaAI-Voice] Primary proxy failed ({}), trying direct fallback", var4xx.error());
                                    return CompletableFuture.<BoryaVoiceSttClient.SttResult>supplyAsync(
                                          () -> sendViaUrlConnection(var0, "https://borya-voice-stt.doxologong.workers.dev/v1/stt", var2, var4), HTTP_EXEC
                                       )
                                       .thenApply(var1xxx -> (BoryaVoiceSttClient.SttResult)(var1xxx.ok() ? var1xxx : var4xx));
                                 } else {
                                    return CompletableFuture.completedFuture(var4xx);
                                 }
                              }
                           );
                     } else {
                        return CompletableFuture.completedFuture(var4x);
                     }
                  } else {
                     boolean var5 = isPromptEcho(var4x.text());
                     boolean var6 = var4x.text().isEmpty() && var0.length >= 10000;
                     boolean var7 = var2 != null && !var2.isBlank() && !"Боря, дерево, камень.".equals(var2);
                     if ((var5 || var6) && var7) {
                        BoryaAiConfig.LOGGER.info("[BoryaAI-Voice] Retrying STT with minimal prompt (echo={}, empty={})", var5, var6);
                        CompletableFuture var8 = CompletableFuture.runAsync(() -> {}, CompletableFuture.delayedExecutor(550L, TimeUnit.MILLISECONDS, HTTP_EXEC));
                        return var8.<BoryaVoiceSttClient.SttResult>thenCompose(var3xx -> sendOnce(var0, var3, "Боря, дерево, камень.", var4))
                           .thenApply(var2xx -> {
                              if (var2xx.ok() && !var2xx.text().isEmpty() && !isPromptEcho(var2xx.text())) {
                                 return (BoryaVoiceSttClient.SttResult)var2xx;
                              } else {
                                 return var5 ? new BoryaVoiceSttClient.SttResult(true, "", null, var4x.model()) : var4x;
                              }
                           });
                     } else {
                        return var5
                           ? CompletableFuture.completedFuture(new BoryaVoiceSttClient.SttResult(true, "", null, var4x.model()))
                           : CompletableFuture.completedFuture(var4x);
                     }
                  }
               }
            );
      } else {
         return CompletableFuture.completedFuture(new BoryaVoiceSttClient.SttResult(true, "", null, ""));
      }
   }

   private static byte[] buildRequestPayloadBytes(byte[] var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         JsonObject var2 = new JsonObject();
         var2.addProperty("audio_base64", Base64.getEncoder().encodeToString(var0));
         var2.addProperty("language", "ru");
         var2.addProperty("prompt", var1.length() > 380 ? var1.substring(0, 380) : var1);
         return var2.toString().getBytes(StandardCharsets.UTF_8);
      } else {
         return var0;
      }
   }

   private static BoryaVoiceSttClient.SttResult parseHttpResponse(int var0, String var1) {
      String var2 = var1 != null ? var1 : "";
      if (var0 == 429) {
         return new BoryaVoiceSttClient.SttResult(false, "", "Слишком часто — подожди секунду", "");
      }

      if (var0 >= 400) {
         BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] STT HTTP {}: {}", var0, var2);
         return new BoryaVoiceSttClient.SttResult(false, "", "Ошибка STT (" + var0 + ")", "");
      }

      try {
         JsonElement var3 = JsonParser.parseString(var2);
         if (!var3.isJsonObject()) {
            return new BoryaVoiceSttClient.SttResult(false, "", "Пустой ответ STT", "");
         } else {
            JsonObject var4 = var3.getAsJsonObject();
            boolean var5 = !var4.has("ok") || var4.get("ok").getAsBoolean();
            String var6 = var4.has("model") && var4.get("model").isJsonPrimitive() ? var4.get("model").getAsString() : "";
            if (!var5) {
               String var10 = var4.has("error") && var4.get("error").isJsonPrimitive() ? var4.get("error").getAsString() : "ошибка STT";
               return new BoryaVoiceSttClient.SttResult(false, "", var10, var6);
            } else {
               String var7 = var4.has("text") && var4.get("text").isJsonPrimitive() ? var4.get("text").getAsString() : "";
               String var8 = cleanText(var7);
               return new BoryaVoiceSttClient.SttResult(true, var8, null, var6);
            }
         }
      } catch (Throwable var9) {
         BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] STT JSON parse error: {}", var9.toString());
         return new BoryaVoiceSttClient.SttResult(false, "", "Некорректный ответ STT", "");
      }
   }

   private static BoryaVoiceSttClient.SttResult sendViaUrlConnection(byte[] var0, String var1, String var2, String var3) {
      HttpURLConnection var4 = null;

      try {
         boolean var5 = var2 != null && !var2.isBlank();
         byte[] var6 = buildRequestPayloadBytes(var0, var2);
         var4 = (HttpURLConnection)URI.create(var1).toURL().openConnection();
         var4.setRequestMethod("POST");
         var4.setConnectTimeout(12000);
         var4.setReadTimeout(24000);
         var4.setDoOutput(true);
         var4.setUseCaches(false);
         var4.setRequestProperty("Content-Type", var5 ? "application/json; charset=utf-8" : "audio/wav");
         var4.setRequestProperty("Accept", "application/json");
         var4.setRequestProperty("X-Borya-Lang", "ru");
         if (var3 != null && !var3.isEmpty()) {
            var4.setRequestProperty("X-Borya-Client-Id", var3);
         }

         var4.setRequestProperty("User-Agent", "BoryaAiChat/3.4.4");
         var4.setRequestProperty("Connection", "close");
         var4.setFixedLengthStreamingMode(var6.length);

         try (OutputStream var7 = var4.getOutputStream()) {
            var7.write(var6);
         }

         int var20 = var4.getResponseCode();
         InputStream var8 = var20 >= 200 && var20 < 400 ? var4.getInputStream() : var4.getErrorStream();
         String var9 = var8 != null ? new String(var8.readAllBytes(), StandardCharsets.UTF_8) : "";
         return parseHttpResponse(var20, var9);
      } catch (Throwable var18) {
         BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] STT UrlConn error ({}): {}", var1, var18.toString());
         if (var1.contains("workers.dev")) {
            return new BoryaVoiceSttClient.SttResult(false, "", "Нет связи с workers.dev (проверь VPN/Zapret)", "");
         } else {
            return var18 instanceof SocketTimeoutException
               ? new BoryaVoiceSttClient.SttResult(false, "", "Сервер распознавания не ответил", "")
               : new BoryaVoiceSttClient.SttResult(false, "", "Нет связи с сервером голоса (проверь интернет/антивирус)", "");
         }
      } finally {
         if (var4 != null) {
            var4.disconnect();
         }
      }
   }

   private static CompletableFuture<BoryaVoiceSttClient.SttResult> sendOnce(byte[] var0, String var1, String var2, String var3) {
      HttpRequest var4;
      try {
         boolean var5 = var2 != null && !var2.isBlank();
         byte[] var6 = buildRequestPayloadBytes(var0, var2);
         Builder var7 = HttpRequest.newBuilder(URI.create(var1))
            .timeout(Duration.ofSeconds(24L))
            .header("Content-Type", var5 ? "application/json; charset=utf-8" : "audio/wav")
            .header("Accept", "application/json")
            .header("X-Borya-Lang", "ru")
            .header("User-Agent", "BoryaAiChat/3.4.4")
            .POST(BodyPublishers.ofByteArray(var6));
         if (var3 != null && !var3.isEmpty()) {
            var7.header("X-Borya-Client-Id", var3);
         }

         var4 = var7.build();
      } catch (Throwable var8) {
         return CompletableFuture.completedFuture(new BoryaVoiceSttClient.SttResult(false, "", "Некорректный STT URL", ""));
      }

      return HTTP.sendAsync(var4, BodyHandlers.ofString())
         .handle(
            (var1x, var2x) -> {
               if (var2x != null) {
                  Throwable var3x = var2x.getCause() != null ? var2x.getCause() : var2x;
                  BoryaAiConfig.LOGGER.warn("[BoryaAI-Voice] STT HTTP error ({}): {}", var1, var3x.toString());
                  if (!(var3x instanceof HttpConnectTimeoutException) && !(var3x instanceof HttpTimeoutException)) {
                     return var1.contains("workers.dev")
                        ? new BoryaVoiceSttClient.SttResult(false, "", "Нет связи с workers.dev (проверь VPN/Zapret)", "")
                        : new BoryaVoiceSttClient.SttResult(false, "", "Нет связи с сервером голоса", "");
                  } else {
                     return var1.contains("workers.dev")
                        ? new BoryaVoiceSttClient.SttResult(false, "", "Провайдер блокирует workers.dev (нужен VPN/Zapret)", "")
                        : new BoryaVoiceSttClient.SttResult(false, "", "Сервер распознавания не ответил", "");
                  }
               } else {
                  return parseHttpResponse(var1x.statusCode(), var1x.body());
               }
            }
         );
   }

   private static boolean isPromptEcho(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е');

         for (String var5 : PROMPT_ECHO_MARKERS) {
            if (var1.contains(var5)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static String cleanText(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ').replaceAll("\\s+", " ").trim();
      if (var1.isEmpty()) {
         return "";
      }

      String var2 = var1.toLowerCase(Locale.ROOT).replace('ё', 'е');

      for (String var6 : CLIENT_HALLUCINATIONS) {
         if (var2.contains(var6)) {
            return "";
         }
      }

      return var1.length() > 280 ? var1.substring(0, 280).trim() : var1;
   }

   public record SttResult(boolean ok, String text, String error, String model) {
   }
}
