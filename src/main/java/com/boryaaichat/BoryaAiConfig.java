package com.boryaaichat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BoryaAiConfig {
   public static final Logger LOGGER = LoggerFactory.getLogger("borya-ai-chat");
   public static final String FREE_PROXY_URL = "https://borya-ai-chat.borya-cat-friends.workers.dev/v1/chat/completions";
   public static final String FREE_PROXY_URL_2 = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
   public static final String FREE_PROXY_URL_DIRECT = "https://borya-voice-stt.doxologong.workers.dev/v1/chat/completions";
   public static final String FREE_POLLINATIONS_URL = "https://text.pollinations.ai/openai";
   public static final String DEFAULT_VOICE_STT_URL = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
   public static final String FALLBACK_VOICE_STT_URL = "https://borya-voice-stt.doxologong.workers.dev/v1/stt";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   public int configVersion = 12;
   public String clientId = "";
   public boolean enabled = true;
   public String provider = "free";
   public String apiUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
   public String apiKey = "";
   public String model = "auto";
   public int maxHistoryPairs = 14;
   public double hearRadius = 28.0;
   public boolean requireNameInMultiplayer = true;
   public boolean allowActions = true;
   public boolean showChatEcho = true;
   public boolean proactiveReplies = true;
   public boolean proactiveUseAiOnFree = false;
   public boolean persistMemory = true;
   public int timeoutSeconds = 16;
   public int cooldownMs = 700;
   public double temperature = 0.56;
   public int maxTokens = 150;
   public String personalityPreset = "default";
   public String customPersonality = "";
   public boolean voiceEnabled = true;
   public String voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
   public String voiceMicName = "";
   public int voiceMaxSeconds = 12;
   public boolean voiceShowEcho = true;
   public boolean voiceHudEnabled = true;
   private static volatile BoryaAiConfig instance;

   public static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("borya-ai-chat.json");
   }

   public static synchronized BoryaAiConfig get() {
      if (instance == null) {
         instance = load();
      }

      return instance;
   }

   public static synchronized BoryaAiConfig reload() {
      instance = load();
      return instance;
   }

   private static BoryaAiConfig load() {
      Path var0 = configPath();
      BoryaAiConfig var1 = new BoryaAiConfig();

      try {
         if (Files.exists(var0)) {
            String var2 = Files.readString(var0, StandardCharsets.UTF_8);
            BoryaAiConfig var3 = (BoryaAiConfig)GSON.fromJson(var2, BoryaAiConfig.class);
            if (var3 != null) {
               var1 = var3;
               if (var1.configVersion < 2) {
                  var1.showChatEcho = true;
                  var1.configVersion = 2;
               }

               if (var1.configVersion < 3) {
                  var1.proactiveReplies = true;
                  var1.persistMemory = true;
                  var1.configVersion = 3;
               }

               if (var1.configVersion < 4) {
                  if (var1.temperature > 0.78) {
                     var1.temperature = 0.72;
                  }

                  var1.configVersion = 4;
               }

               if (var1.configVersion < 5) {
                  if ("free".equalsIgnoreCase(var1.provider)) {
                     if (var1.maxHistoryPairs >= 8) {
                        var1.maxHistoryPairs = 4;
                     }

                     if (var1.maxTokens >= 190) {
                        var1.maxTokens = 120;
                     }

                     if (var1.cooldownMs < 700) {
                        var1.cooldownMs = 700;
                     }

                     if ("@cf/meta/llama-3.3-70b-instruct-fp8-fast".equalsIgnoreCase(var1.model)) {
                        var1.model = "auto";
                     }
                  }

                  var1.proactiveUseAiOnFree = false;
                  var1.configVersion = 5;
               }

               if (var1.configVersion < 6) {
                  if ("free".equalsIgnoreCase(var1.provider)) {
                     if (var1.maxHistoryPairs > 4) {
                        var1.maxHistoryPairs = 4;
                     }

                     if (var1.maxTokens > 130) {
                        var1.maxTokens = 120;
                     }

                     if (var1.timeoutSeconds > 12) {
                        var1.timeoutSeconds = 11;
                     }

                     if ("@cf/google/gemma-4-26b-a4b-it".equalsIgnoreCase(var1.model) || "@cf/zai-org/glm-4.7-flash".equalsIgnoreCase(var1.model)) {
                        var1.model = "auto";
                     }
                  }

                  var1.configVersion = 6;
               }

               if (var1.configVersion < 7) {
                  if (var1.timeoutSeconds < 15) {
                     var1.timeoutSeconds = 16;
                  }

                  if ("@cf/ibm-granite/granite-4.0-h-micro".equalsIgnoreCase(var1.model)) {
                     var1.model = "auto";
                  }

                  var1.configVersion = 7;
               }

               if (var1.configVersion < 8) {
                  if (var1.maxHistoryPairs < 6) {
                     var1.maxHistoryPairs = 6;
                  }

                  if (var1.maxTokens < 150) {
                     var1.maxTokens = 150;
                  }

                  var1.configVersion = 8;
               }

               if (var1.configVersion < 9) {
                  var1.voiceEnabled = true;
                  var1.voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
                  var1.voiceMicName = "";
                  var1.voiceMaxSeconds = 12;
                  var1.voiceShowEcho = true;
                  var1.voiceHudEnabled = true;
                  var1.configVersion = 9;
               }

               if (var1.configVersion < 10) {
                  if (var1.maxHistoryPairs < 14) {
                     var1.maxHistoryPairs = 14;
                  }

                  if (var1.temperature > 0.64) {
                     var1.temperature = 0.56;
                  }

                  var1.persistMemory = true;
                  var1.configVersion = 10;
               }

               if (var1.configVersion < 11) {
                  if (var1.voiceSttUrl == null || var1.voiceSttUrl.isBlank() || var1.voiceSttUrl.contains("borya-voice-stt.doxologong.workers.dev")) {
                     var1.voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
                  }

                  if ("free".equalsIgnoreCase(var1.provider) && (var1.apiUrl == null || var1.apiUrl.isBlank() || var1.apiUrl.contains("workers.dev"))) {
                     var1.apiUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
                  }

                  var1.configVersion = 11;
               }

               if (var1.configVersion < 12) {
                  if (var1.voiceSttUrl == null || var1.voiceSttUrl.isBlank() || var1.voiceSttUrl.contains("workers.dev")) {
                     var1.voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
                  }

                  if ("free".equalsIgnoreCase(var1.provider) && (var1.apiUrl == null || var1.apiUrl.isBlank() || var1.apiUrl.contains("workers.dev"))) {
                     var1.apiUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
                  }

                  var1.configVersion = 12;
               }
            }
         }
      } catch (Throwable var4) {
         LOGGER.warn("[BoryaAI] Failed to read config {}, using defaults: {}", var0, var4.toString());
      }

      var1.sanitize();
      var1.save();
      return var1;
   }

   public synchronized void save() {
      this.sanitize();
      BoryaActionBridge.syncAiMuteFlag(this.enabled);
      Path var1 = configPath();

      try {
         if (var1.getParent() != null) {
            Files.createDirectories(var1.getParent());
         }

         Files.writeString(var1, GSON.toJson(this), StandardCharsets.UTF_8);
      } catch (Throwable var3) {
         LOGGER.warn("[BoryaAI] Failed to save config {}: {}", var1, var3.toString());
      }
   }

   public void sanitize() {
      if (this.provider == null || this.provider.isBlank()) {
         this.provider = "free";
      }

      this.provider = this.provider.trim().toLowerCase(Locale.ROOT);
      if (this.apiUrl != null && !this.apiUrl.isBlank()) {
         this.apiUrl = this.apiUrl.trim();
      } else {
         this.apiUrl = defaultUrlForProvider(this.provider);
      }

      if (this.apiKey == null) {
         this.apiKey = "";
      } else {
         this.apiKey = this.apiKey.trim();
      }

      if (this.model != null && !this.model.isBlank()) {
         this.model = this.model.trim();
      } else {
         this.model = "auto";
      }

      if (this.personalityPreset != null && !this.personalityPreset.isBlank()) {
         this.personalityPreset = this.personalityPreset.trim().toLowerCase(Locale.ROOT);
      } else {
         this.personalityPreset = "default";
      }

      if (this.customPersonality == null) {
         this.customPersonality = "";
      }

      this.maxHistoryPairs = Math.max(4, Math.min(24, this.maxHistoryPairs));
      this.hearRadius = Math.max(6.0, Math.min(64.0, this.hearRadius));
      this.timeoutSeconds = Math.max(4, Math.min(20, this.timeoutSeconds));
      this.cooldownMs = Math.max(400, Math.min(15000, this.cooldownMs));
      this.temperature = Math.max(0.1, Math.min(1.05, this.temperature));
      this.maxTokens = Math.max(64, Math.min(220, this.maxTokens));
      if (this.voiceSttUrl != null && !this.voiceSttUrl.isBlank() && !this.voiceSttUrl.contains("borya-voice-stt.doxologong.workers.dev")) {
         this.voiceSttUrl = this.voiceSttUrl.trim();
      } else {
         this.voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
      }

      if (this.clientId != null && !this.clientId.isBlank()) {
         this.clientId = this.clientId.trim();
      } else {
         this.clientId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
      }

      if (this.voiceMicName == null) {
         this.voiceMicName = "";
      } else {
         this.voiceMicName = this.voiceMicName.trim();
      }

      this.voiceMaxSeconds = Math.max(3, Math.min(20, this.voiceMaxSeconds));
   }

   public void autoDetectProviderForNewKey() {
      if (this.apiKey != null && !this.apiKey.isBlank()) {
         String var1 = this.apiKey.trim();
         if ("free".equals(this.provider) || "pollinations".equals(this.provider)) {
            String var2 = null;
            if (var1.startsWith("gsk_")) {
               var2 = "groq";
            } else if (var1.startsWith("AIza")) {
               var2 = "gemini";
            } else if (var1.startsWith("sk-or-")) {
               var2 = "openrouter";
            } else if (var1.startsWith("csk-")) {
               var2 = "cerebras";
            } else if (var1.startsWith("nvapi-")) {
               var2 = "nvidia";
            } else if (var1.startsWith("sk-proj-") || var1.startsWith("sk-")) {
               var2 = "openai";
            }

            if (var2 != null) {
               this.provider = var2;
               this.apiUrl = defaultUrlForProvider(var2);
               this.model = "auto";
            }
         }
      }
   }

   public boolean applyProviderPreset(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim().toLowerCase(Locale.ROOT);
         switch (var2) {
            case "free":
            case "pollinations":
            case "groq":
            case "gemini":
            case "openrouter":
            case "cerebras":
            case "mistral":
            case "sambanova":
            case "nvidia":
            case "deepseek":
            case "openai":
            case "ollama":
            case "custom":
               this.provider = var2;
               if (!"custom".equals(var2)) {
                  this.apiUrl = defaultUrlForProvider(var2);
                  this.model = "auto";
               }

               this.save();
               return true;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   public static String defaultUrlForProvider(String var0) {
      if (var0 == null) {
         return "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
      }

      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "pollinations" -> "https://text.pollinations.ai/openai";
         case "groq" -> "https://api.groq.com/openai/v1/chat/completions";
         case "gemini" -> "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
         case "openrouter" -> "https://openrouter.ai/api/v1/chat/completions";
         case "cerebras" -> "https://api.cerebras.ai/v1/chat/completions";
         case "mistral" -> "https://api.mistral.ai/v1/chat/completions";
         case "sambanova" -> "https://api.sambanova.ai/v1/chat/completions";
         case "nvidia" -> "https://integrate.api.nvidia.com/v1/chat/completions";
         case "apiship" -> "https://api.apiship.space/v1/chat/completions";
         case "deepseek" -> "https://api.deepseek.com/v1/chat/completions";
         case "openai" -> "https://api.openai.com/v1/chat/completions";
         case "ollama" -> "http://127.0.0.1:11434/v1/chat/completions";
         default -> "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
      };
   }

   public static String[] modelCascadeForProvider(String var0) {
      if (var0 == null) {
         return new String[]{"auto"};
      }

      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "free" -> new String[]{
            "auto",
            "@cf/google/gemma-4-26b-a4b-it",
            "@cf/mistralai/mistral-small-3.1-24b-instruct",
            "@cf/meta/llama-4-scout-17b-16e-instruct",
            "@cf/zai-org/glm-4.7-flash",
            "@cf/meta/llama-3.3-70b-instruct-fp8-fast",
            "@cf/meta/llama-3.2-11b-vision-instruct",
            "@cf/utter-project/eurollm-9b-it"
         };
         case "pollinations" -> new String[]{"openai", "openai-fast"};
         case "groq" -> new String[]{"llama-3.3-70b-versatile", "llama-3.1-8b-instant", "meta-llama/llama-4-scout-17b-16e-instruct", "qwen/qwen3-32b"};
         case "gemini" -> new String[]{"gemini-2.5-flash-lite", "gemini-2.5-flash", "gemma-3-27b-it"};
         case "openrouter" -> new String[]{
            "google/gemma-3-12b-it:free",
            "meta-llama/llama-3.3-70b-instruct:free",
            "mistralai/mistral-small-3.1-24b-instruct:free",
            "qwen/qwen3-14b:free",
            "deepseek/deepseek-chat-v3-0324:free"
         };
         case "cerebras" -> new String[]{"llama3.1-8b", "llama-3.3-70b", "qwen-3-32b"};
         case "mistral" -> new String[]{"mistral-small-latest", "open-mistral-nemo"};
         case "sambanova" -> new String[]{"Meta-Llama-3.3-70B-Instruct", "Meta-Llama-3.1-8B-Instruct", "Qwen2.5-72B-Instruct"};
         case "nvidia" -> new String[]{"meta/llama-3.3-70b-instruct", "google/gemma-3-27b-it"};
         case "apiship" -> new String[]{"gpt-4o-mini", "deepseek-chat", "llama-3.3-70b-instruct"};
         case "deepseek" -> new String[]{"deepseek-chat"};
         case "openai" -> new String[]{"gpt-4o-mini"};
         case "ollama" -> new String[]{"llama3.2", "qwen2.5:3b", "gemma2:2b"};
         default -> new String[]{"auto"};
      };
   }

   public String effectiveModel() {
      if (this.model != null && !this.model.isBlank() && !"auto".equalsIgnoreCase(this.model)) {
         return this.model;
      }

      String[] var1 = modelCascadeForProvider(this.provider);
      return var1.length > 0 ? var1[0] : "auto";
   }

   public boolean requiresApiKey() {
      return !"free".equals(this.provider) && !"pollinations".equals(this.provider) && !"ollama".equals(this.provider);
   }

   public String maskedKey() {
      if (this.apiKey != null && !this.apiKey.isEmpty()) {
         return this.apiKey.length() <= 8 ? "****" : this.apiKey.substring(0, 4) + "..." + this.apiKey.substring(this.apiKey.length() - 4);
      } else {
         return "(не задан)";
      }
   }
}
