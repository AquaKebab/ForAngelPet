package com.boryaaichat.client;

import com.boryaaichat.BoryaAiClient;
import com.boryaaichat.BoryaAiConfig;
import com.boryaaichat.BoryaAiMemory;
import com.boryaaichat.client.voice.BoryaMicRecorder;
import com.boryaaichat.client.voice.BoryaVoiceController;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3675;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;
import net.minecraft.class_7919;
import net.minecraft.class_3675.class_307;

public final class BoryaAiSettingsScreen extends class_437 {
   private static final String[] PROVIDERS = new String[]{
      "free", "pollinations", "groq", "gemini", "openrouter", "cerebras", "sambanova", "mistral", "nvidia", "deepseek", "openai", "ollama", "custom"
   };
   private static final String[] PRESETS = new String[]{"default", "tsundere", "sarcastic", "cute", "warrior", "custom"};
   private final class_437 parent;
   private boolean draftEnabled;
   private String draftProvider;
   private String draftPreset;
   private boolean draftActions;
   private boolean draftProactive;
   private boolean draftEcho;
   private boolean draftMpName;
   private boolean draftPersistMem;
   private boolean draftVoiceEnabled;
   private String draftVoiceMicName;
   private boolean showAdvanced;
   private boolean showApiKey = false;
   private String draftKey;
   private String draftModel;
   private String draftUrl;
   private String draftCustomPers;
   private class_4185 providerBtn;
   private class_4185 presetBtn;
   private class_4185 testBtn;
   private class_4185 voiceKeyBtn;
   private boolean capturingVoiceKey = false;
   private class_342 apiKeyBox;
   private class_342 modelBox;
   private class_342 urlBox;
   private class_342 personalityBox;
   private String statusMessage = "";
   private int statusColor = -4671288;
   private boolean testingNow = false;
   private int cardX;
   private int cardY;
   private int cardW;
   private int cardH;
   private int persRowY = -1;
   private int keyRowY = -1;
   private int modelRowY = -1;
   private int urlRowY = -1;
   private int statusY;

   public BoryaAiSettingsScreen(class_437 var1) {
      super(class_2561.method_43470("Боря: Живой ИИ-чат v3.3"));
      this.parent = var1;
      BoryaAiConfig var2 = BoryaAiConfig.get();
      this.draftEnabled = var2.enabled;
      this.draftProvider = var2.provider;
      this.draftPreset = var2.personalityPreset != null ? var2.personalityPreset : "default";
      this.draftActions = var2.allowActions;
      this.draftProactive = var2.proactiveReplies;
      this.draftEcho = var2.showChatEcho;
      this.draftMpName = var2.requireNameInMultiplayer;
      this.draftPersistMem = var2.persistMemory;
      this.draftVoiceEnabled = var2.voiceEnabled;
      this.draftVoiceMicName = var2.voiceMicName != null ? var2.voiceMicName : "";
      this.draftKey = var2.apiKey != null ? var2.apiKey : "";
      this.draftModel = var2.model != null ? var2.model : "auto";
      this.draftUrl = var2.apiUrl != null ? var2.apiUrl : "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/chat/completions";
      this.draftCustomPers = var2.customPersonality != null ? var2.customPersonality : "";
      this.showAdvanced = !"free".equalsIgnoreCase(this.draftProvider);
   }

   private void snapshotEditBoxes() {
      if (this.apiKeyBox != null) {
         this.draftKey = this.apiKeyBox.method_1882();
      }

      if (this.modelBox != null) {
         this.draftModel = this.modelBox.method_1882();
      }

      if (this.urlBox != null) {
         this.draftUrl = this.urlBox.method_1882();
      }

      if (this.personalityBox != null) {
         this.draftCustomPers = this.personalityBox.method_1882();
      }
   }

   protected void method_25426() {
      this.snapshotEditBoxes();
      this.apiKeyBox = null;
      this.modelBox = null;
      this.urlBox = null;
      this.personalityBox = null;
      this.persRowY = -1;
      this.keyRowY = -1;
      this.modelRowY = -1;
      this.urlRowY = -1;
      boolean var1 = "custom".equals(this.draftPreset);
      boolean var2 = this.field_22790 < 330;
      int var3 = this.field_22790 < 285 ? 20 : (var2 ? 21 : 23);
      int var4 = this.field_22790 < 285 ? 20 : (var2 ? 21 : 23);
      int var5 = var3 * 5 + (var1 ? var4 + 4 : 0) + (this.showAdvanced ? var3 + var4 * 3 + 6 : 0);
      this.cardW = Math.min(388, this.field_22789 - 18);
      this.cardH = Math.min(this.field_22790 - 8, 30 + var5 + 48);
      this.cardX = (this.field_22789 - this.cardW) / 2;
      this.cardY = Math.max(4, (this.field_22790 - this.cardH) / 2);
      byte var6 = 12;
      int var7 = this.cardW - var6 * 2;
      int var8 = (var7 - 6) / 2;
      int var9 = this.cardX + var6;
      int var10 = var9 + var8 + 6;
      int var11 = this.cardY + 32;
      this.method_37063(
         class_4185.method_46430(this.enabledLabel(), var1x -> {
               this.draftEnabled = !this.draftEnabled;
               var1x.method_25355(this.enabledLabel());
            })
            .method_46434(var9, var11, var8, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("Включить или выключить ИИ-чат Бори.\nВ облачном режиме нагрузка на твой ПК = 0%.")))
            .method_46431()
      );
      this.presetBtn = (class_4185)this.method_37063(
         class_4185.method_46430(this.presetLabel(), var1x -> {
               this.snapshotEditBoxes();
               this.cyclePreset();
               this.method_41843();
            })
            .method_46434(var10, var11, var8, 20)
            .method_46436(
               class_7919.method_47407(
                  class_2561.method_43470(
                     "Выбери характер Бори!\n§fОбычный §7- живой друг-кот\n§cЦундере §7- ворчит, но помогает\n§6Тролль §7- шутит и подкалывает\n§dМилый §7- добрый и ласковый\n§4Воин §7- коротко и по делу\n§eСвой §7- напиши любой характер!"
                  )
               )
            )
            .method_46431()
      );
      var11 += var3;
      if (var1) {
         byte var12 = 68;
         this.persRowY = var11 + 2;
         this.personalityBox = new class_342(this.field_22793, var9 + var12, this.persRowY, var7 - var12, 18, class_2561.method_43470("Характер"));
         this.personalityBox.method_1880(180);
         this.personalityBox.method_1852(this.draftCustomPers);
         this.personalityBox.method_47404(class_2561.method_43470("§7напр. кот-пират или скромный учёный"));
         this.method_37063(this.personalityBox);
         var11 += var4 + 4;
      }

      this.method_37063(
         class_4185.method_46430(this.actionsLabel(), var1x -> {
               this.draftActions = !this.draftActions;
               var1x.method_25355(this.actionsLabel());
            })
            .method_46434(var9, var11, var8, 20)
            .method_46436(
               class_7919.method_47407(
                  class_2561.method_43470("Боря сам идёт в шахту, рыбачит, ставит факелы,\nобнимается и даёт пять по обычной фразе в чате.")
               )
            )
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(this.proactiveLabel(), var1x -> {
               this.draftProactive = !this.draftProactive;
               var1x.method_25355(this.proactiveLabel());
            })
            .method_46434(var10, var11, var8, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("Боря сам реагирует на события:\nвход в Ад/Энд, грозу, низкое HP игрока.")))
            .method_46431()
      );
      var11 += var3;
      this.method_37063(
         class_4185.method_46430(this.echoLabel(), var1x -> {
               this.draftEcho = !this.draftEcho;
               var1x.method_25355(this.echoLabel());
            })
            .method_46434(var9, var11, var8, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("Дублировать ответы Бори в чат\nкроме облачка над головой.")))
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(this.mpNameLabel(), var1x -> {
               this.draftMpName = !this.draftMpName;
               var1x.method_25355(this.mpNameLabel());
            })
            .method_46434(var10, var11, var8, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("На сервере Боря отвечает только если\nпозвать его по имени или стоять рядом.")))
            .method_46431()
      );
      var11 += var3;
      this.method_37063(
         class_4185.method_46430(this.memoryLabel(), var1x -> {
               this.draftPersistMem = !this.draftPersistMem;
               var1x.method_25355(this.memoryLabel());
            })
            .method_46434(var9, var11, var8, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("Боря запоминает твоё имя и факты о тебе\nмежду сессиями (/boryaai memory).")))
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(this.advancedLabel(), var1x -> {
               this.snapshotEditBoxes();
               this.showAdvanced = !this.showAdvanced;
               this.method_41843();
            })
            .method_46434(var10, var11, var8, 20)
            .method_46436(
               class_7919.method_47407(
                  class_2561.method_43470(
                     "По умолчанию: §aБесплатный пул (10+ моделей + резерв)§r, 0% нагрузки на ПК!\nДля личного безлимита бесплатно (без карты):\n§eGroq §7(console.groq.com) · §bGemini §7(aistudio.google.com)\n§aOpenRouter §7(:free модели) · §dCerebras / SambaNova / Mistral"
                  )
               )
            )
            .method_46431()
      );
      var11 += var3;
      int var28 = (var7 - 10) / 3;
      int var13 = var9 + var28 + 5;
      int var14 = var13 + var28 + 5;
      int var15 = var9 + var7 - var14;
      this.method_37063(
         class_4185.method_46430(this.voiceLabel(), var1x -> {
               this.capturingVoiceKey = false;
               if (this.voiceKeyBtn != null) {
                  this.voiceKeyBtn.method_25355(this.voiceKeyLabel());
               }

               this.draftVoiceEnabled = !this.draftVoiceEnabled;
               var1x.method_25355(this.voiceLabel());
            })
            .method_46434(var9, var11, var28, 20)
            .method_46436(
               class_7919.method_47407(
                  class_2561.method_43470(
                     "Зажми клавишу §e["
                        + BoryaVoiceController.getKeyLabel()
                        + "] §7и говори с Борей голосом!\nРечь распознаётся в облаке (0% нагрузки на твой ПК)."
                  )
               )
            )
            .method_46431()
      );
      this.voiceKeyBtn = (class_4185)this.method_37063(
         class_4185.method_46430(this.voiceKeyLabel(), var1x -> {
               this.capturingVoiceKey = !this.capturingVoiceKey;
               var1x.method_25355(this.voiceKeyLabel());
               if (this.capturingVoiceKey) {
                  this.statusMessage = "Нажми любую клавишу или кнопку мыши (ESC — отмена, Backspace — U)";
                  this.statusColor = -10133;
               } else {
                  this.statusMessage = "";
               }
            })
            .method_46434(var13, var11, var28, 20)
            .method_46436(
               class_7919.method_47407(
                  class_2561.method_43470(
                     "Нажми, чтобы перебиндить клавишу голосового чата.\nРаботают любые клавиши клавиатуры и боковые кнопки мыши!\n§7Backspace — сбросить обратно на [U]."
                  )
               )
            )
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(this.micLabel(), var1x -> {
               this.capturingVoiceKey = false;
               if (this.voiceKeyBtn != null) {
                  this.voiceKeyBtn.method_25355(this.voiceKeyLabel());
               }

               this.cycleMicrophone();
               var1x.method_25355(this.micLabel());
            })
            .method_46434(var14, var11, var15, 20)
            .method_46436(
               class_7919.method_47407(class_2561.method_43470("Выбери микрофон для общения с Борей.\n«Авто» берёт системный микрофон по умолчанию."))
            )
            .method_46431()
      );
      var11 += var3;
      if (this.showAdvanced) {
         int var25 = var11 + 3;
         this.providerBtn = (class_4185)this.method_37063(
            class_4185.method_46430(this.providerLabel(), var1x -> this.cycleProvider())
               .method_46434(var9, var25, var8, 20)
               .method_46436(
                  class_7919.method_47407(
                     class_2561.method_43470(
                        "Нажми, чтобы выбрать провайдер ИИ.\n§aБесплатный / Pollinations§7 - без ключа!\n§eGroq / Gemini / OpenRouter / Cerebras / SambaNova§7 - бесплатные личные ключи.\n§cOllama§7 - локально на ПК (сильно грузит CPU/GPU!)."
                     )
                  )
               )
               .method_46431()
         );
         this.method_37063(class_4185.method_46430(this.keyVisLabel(), var1x -> {
            this.showApiKey = !this.showApiKey;
            var1x.method_25355(this.keyVisLabel());
            this.updateApiKeyFormatter();
         }).method_46434(var10, var25, var8, 20).method_46431());
         int var26 = var25 + var3;
         byte var16 = 68;
         int var17 = var9 + var16;
         int var18 = var7 - var16;
         this.keyRowY = var26;
         this.apiKeyBox = new class_342(this.field_22793, var17, var26, var18, 18, class_2561.method_43470("API-ключ"));
         this.apiKeyBox.method_1880(256);
         this.apiKeyBox.method_1852(this.draftKey);
         this.method_37063(this.apiKeyBox);
         this.updateApiKeyFormatter();
         this.refreshProviderHint();
         int var27 = var26 + var4;
         this.modelRowY = var27;
         byte var19 = 54;
         this.modelBox = new class_342(this.field_22793, var17, var27, var18 - var19 - 4, 18, class_2561.method_43470("Модель"));
         this.modelBox.method_1880(160);
         this.modelBox.method_1852(this.draftModel);
         this.modelBox.method_47404(class_2561.method_43470("§8auto (подбирается сама)"));
         this.method_37063(this.modelBox);
         this.method_37063(
            class_4185.method_46430(class_2561.method_43470("§eМодель▸"), var1x -> this.cycleModelPreset())
               .method_46434(var17 + var18 - var19, var27 - 1, var19, 20)
               .method_46436(
                  class_7919.method_47407(
                     class_2561.method_43470("Переключить проверенную бесплатную модель\nдля выбранного провайдера (auto = авто-ротация).")
                  )
               )
               .method_46431()
         );
         var11 = var27 + var4;
         this.urlRowY = var11;
         this.urlBox = new class_342(this.field_22793, var17, var11, var18, 18, class_2561.method_43470("URL"));
         this.urlBox.method_1880(256);
         this.urlBox.method_1852(this.draftUrl);
         this.method_37063(this.urlBox);
      }

      this.statusY = Math.max(var11 + 4, this.cardY + this.cardH - 36);
      int var29 = Math.max(this.statusY + 12, this.cardY + this.cardH - 23);
      int var30 = (var7 - 12) / 3;
      this.testBtn = (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43470("§e⚡ Проверить"), var1x -> this.runLiveTest())
            .method_46434(var9, var29, var30, 20)
            .method_46436(class_7919.method_47407(class_2561.method_43470("Проверить связь и получить тестовый ответ Бори!")))
            .method_46431()
      );
      this.method_37063(class_4185.method_46430(class_2561.method_43470("§7Сброс памяти"), var1x -> {
         BoryaAiClient.clearAllIncludingFacts();
         this.statusMessage = "✓ Память и факты очищены!";
         this.statusColor = -8656756;
         this.method_41843();
      }).method_46434(var9 + var30 + 6, var29, var30, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_43470("§a✓ Сохранить"), var1x -> {
         this.applyToConfigAndSave();
         this.method_25419();
      }).method_46434(var9 + (var30 + 6) * 2, var29, var7 - (var30 + 6) * 2, 20).method_46431());
   }

   private void cyclePreset() {
      int var1 = 0;

      for (int var2 = 0; var2 < PRESETS.length; var2++) {
         if (PRESETS[var2].equalsIgnoreCase(this.draftPreset)) {
            var1 = var2;
            break;
         }
      }

      this.draftPreset = PRESETS[(var1 + 1) % PRESETS.length];
      this.statusMessage = "Характер: " + presetDisplayName(this.draftPreset);
      this.statusColor = -10133;
   }

   private void cycleProvider() {
      this.snapshotEditBoxes();
      int var1 = 0;

      for (int var2 = 0; var2 < PROVIDERS.length; var2++) {
         if (PROVIDERS[var2].equalsIgnoreCase(this.draftProvider)) {
            var1 = var2;
            break;
         }
      }

      this.draftProvider = PROVIDERS[(var1 + 1) % PROVIDERS.length];
      if (this.providerBtn != null) {
         this.providerBtn.method_25355(this.providerLabel());
      }

      if (!"custom".equals(this.draftProvider)) {
         this.draftUrl = BoryaAiConfig.defaultUrlForProvider(this.draftProvider);
         this.draftModel = "auto";
         if (this.urlBox != null) {
            this.urlBox.method_1852(this.draftUrl);
         }

         if (this.modelBox != null) {
            this.modelBox.method_1852(this.draftModel);
         }
      }

      if ("ollama".equals(this.draftProvider)) {
         this.statusMessage = "⚠ Ollama работает на твоём ПК и сильно грузит CPU/GPU!";
         this.statusColor = -21931;
      } else if ("free".equals(this.draftProvider)) {
         this.statusMessage = "✓ Бесплатный облачный пул (10+ моделей + резерв, 0% CPU)";
         this.statusColor = -8656756;
      } else if ("pollinations".equals(this.draftProvider)) {
         this.statusMessage = "✓ Прямой бесплатный канал без ключа (1 ответ / 45 сек)";
         this.statusColor = -8656756;
      } else {
         this.statusMessage = "Выбран " + providerDisplayName(this.draftProvider) + " (авто-ротация моделей при auto)";
         this.statusColor = -10133;
      }

      this.refreshProviderHint();
   }

   private void cycleModelPreset() {
      this.snapshotEditBoxes();
      String[] var1 = BoryaAiConfig.modelCascadeForProvider(this.draftProvider);
      if (var1.length != 0) {
         String[] var2;
         if ("auto".equalsIgnoreCase(var1[0])) {
            var2 = var1;
         } else {
            var2 = new String[var1.length + 1];
            var2[0] = "auto";
            System.arraycopy(var1, 0, var2, 1, var1.length);
         }

         int var3 = -1;

         for (int var4 = 0; var4 < var2.length; var4++) {
            if (var2[var4].equalsIgnoreCase(this.draftModel)) {
               var3 = var4;
               break;
            }
         }

         this.draftModel = var2[(var3 + 1) % var2.length];
         if (this.modelBox != null) {
            this.modelBox.method_1852(this.draftModel);
         }

         this.statusMessage = "Модель: " + trimTo(this.draftModel, 44);
         this.statusColor = -10133;
      }
   }

   private void refreshProviderHint() {
      if (this.apiKeyBox != null) {
         if ("free".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§aключ не нужен (10+ моделей + резерв!)"));
         } else if ("pollinations".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§aключ не нужен (1 ответ / 45 сек)"));
         } else if ("ollama".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§cлокально на ПК (грузит CPU/GPU!)"));
         } else if ("groq".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§egsk_... §7(бесплатно console.groq.com)"));
         } else if ("gemini".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§bAIza... §7(бесплатно aistudio.google.com)"));
         } else if ("openrouter".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§ask-or-... §7(5 :free моделей, openrouter.ai)"));
         } else if ("cerebras".equals(this.draftProvider)) {
            this.apiKeyBox.method_47404(class_2561.method_43470("§dcsk-... §7(бесплатно cloud.cerebras.ai)"));
         } else {
            this.apiKeyBox.method_47404(class_2561.method_43470("§7вставь API-ключ (" + providerDisplayName(this.draftProvider) + ")"));
         }
      }
   }

   private void updateApiKeyFormatter() {
      if (this.apiKeyBox != null) {
         if (this.showApiKey) {
            this.apiKeyBox.method_1854((var0, var1) -> class_5481.method_30747(var0, class_2583.field_24360));
         } else {
            this.apiKeyBox.method_1854((var0, var1) -> {
               String var2 = "•".repeat(var0.length());
               return class_5481.method_30747(var2, class_2583.field_24360);
            });
         }
      }
   }

   private void applyToConfigAndSave() {
      this.snapshotEditBoxes();
      BoryaAiConfig var1 = BoryaAiConfig.get();
      boolean var2 = !this.draftPreset.equalsIgnoreCase(var1.personalityPreset)
         || !this.draftCustomPers.trim().equals(var1.customPersonality != null ? var1.customPersonality.trim() : "");
      String var3 = var1.apiKey != null ? var1.apiKey : "";
      String var4 = this.draftKey.trim();
      var1.enabled = this.draftEnabled;
      var1.provider = this.draftProvider;
      var1.personalityPreset = this.draftPreset;
      var1.allowActions = this.draftActions;
      var1.proactiveReplies = this.draftProactive;
      var1.showChatEcho = this.draftEcho;
      var1.requireNameInMultiplayer = this.draftMpName;
      var1.persistMemory = this.draftPersistMem;
      var1.voiceEnabled = this.draftVoiceEnabled;
      var1.voiceMicName = this.draftVoiceMicName != null ? this.draftVoiceMicName.trim() : "";
      var1.apiKey = var4;
      var1.model = this.draftModel.trim();
      var1.apiUrl = this.draftUrl.trim();
      var1.customPersonality = "custom".equals(this.draftPreset) ? this.draftCustomPers.trim() : "";
      if (!var4.isEmpty() && !var4.equals(var3)) {
         var1.autoDetectProviderForNewKey();
         this.draftProvider = var1.provider;
         this.draftUrl = var1.apiUrl;
         this.draftModel = var1.model;
      }

      var1.save();
      BoryaAiClient.resetCircuitBreakers();
      if (var2) {
         BoryaAiClient.clearAllHistory();
      }
   }

   private void runLiveTest() {
      if (!this.testingNow) {
         this.applyToConfigAndSave();
         this.testingNow = true;
         this.testBtn.field_22763 = false;
         this.statusMessage = "⏳ Проверяю связь с ИИ v3.0...";
         this.statusColor = -10133;
         BoryaAiClient.testPingAsync().whenComplete((var1, var2) -> {
            if (this.field_22787 != null) {
               this.field_22787.execute(() -> {
                  this.testingNow = false;
                  if (this.testBtn != null) {
                     this.testBtn.field_22763 = true;
                  }

                  if (var2 == null && var1 != null && var1.ok()) {
                     this.statusMessage = "✓ (" + var1.latencyMs() + "мс): «" + trimTo(var1.text(), 40) + "»";
                     this.statusColor = -8656756;
                  } else {
                     String var3 = var2 != null ? var2.getMessage() : (var1 != null ? var1.error() : "нет связи");
                     this.statusMessage = "✕ Ошибка: " + trimTo(var3, 48);
                     this.statusColor = -34182;
                  }
               });
            }
         });
      }
   }

   private static String trimTo(String var0, int var1) {
      if (var0 == null) {
         return "";
      } else {
         return var0.length() <= var1 ? var0 : var0.substring(0, var1 - 1) + "…";
      }
   }

   private class_2561 enabledLabel() {
      return class_2561.method_43470("ИИ-чат: " + (this.draftEnabled ? "§aВКЛЮЧЕН" : "§cВЫКЛЮЧЕН"));
   }

   private class_2561 presetLabel() {
      return class_2561.method_43470("Характер: §e" + presetDisplayName(this.draftPreset));
   }

   private class_2561 actionsLabel() {
      return class_2561.method_43470("Приказы: " + (this.draftActions ? "§aВКЛ" : "§cВЫКЛ"));
   }

   private class_2561 proactiveLabel() {
      return class_2561.method_43470("Реплики сам: " + (this.draftProactive ? "§aВКЛ" : "§7ВЫКЛ"));
   }

   private class_2561 echoLabel() {
      return class_2561.method_43470("В чат: " + (this.draftEcho ? "§aВКЛ" : "§cВЫКЛ"));
   }

   private class_2561 mpNameLabel() {
      return class_2561.method_43470("Сервер по имени: " + (this.draftMpName ? "§aДА" : "§7НЕТ"));
   }

   private class_2561 memoryLabel() {
      int var1 = BoryaAiMemory.totalFactCount();
      String var2 = var1 > 0 ? " §7(" + var1 + ")" : "";
      return class_2561.method_43470("Память: " + (this.draftPersistMem ? "§aВКЛ" : "§7ВЫКЛ") + var2);
   }

   private class_2561 advancedLabel() {
      return class_2561.method_43470(this.showAdvanced ? "§e▲ Скрыть API" : "§7⚙ Модели / Ключ API");
   }

   private class_2561 voiceLabel() {
      return class_2561.method_43470("Голос: " + (this.draftVoiceEnabled ? "§aВКЛ" : "§cВЫКЛ"));
   }

   private class_2561 voiceKeyLabel() {
      if (this.capturingVoiceKey) {
         return class_2561.method_43470("§e> Нажми... <");
      }

      String var1 = trimTo(BoryaVoiceController.getKeyLabel(), 9);
      return class_2561.method_43470("Кнопка: §e[" + var1 + "]");
   }

   private class_2561 micLabel() {
      String var1 = this.draftVoiceMicName != null && !this.draftVoiceMicName.isBlank() ? trimTo(this.draftVoiceMicName, 9) : "Авто";
      return class_2561.method_43470("Мик: §b" + var1);
   }

   private void cycleMicrophone() {
      ArrayList var1 = new ArrayList();
      var1.add("");
      var1.addAll(BoryaMicRecorder.listInputDevices());
      int var2 = 0;

      for (int var3 = 0; var3 < var1.size(); var3++) {
         if (((String)var1.get(var3)).equalsIgnoreCase(this.draftVoiceMicName)) {
            var2 = var3;
            break;
         }
      }

      this.draftVoiceMicName = (String)var1.get((var2 + 1) % var1.size());
      String var4 = this.draftVoiceMicName.isEmpty() ? "Авто (системный)" : this.draftVoiceMicName;
      this.statusMessage = "Микрофон: " + trimTo(var4, 42);
      this.statusColor = -8656756;
   }

   private class_2561 providerLabel() {
      return class_2561.method_43470("ИИ: §6" + providerDisplayName(this.draftProvider));
   }

   private class_2561 keyVisLabel() {
      return class_2561.method_43470(this.showApiKey ? "§7Скрыть ключ" : "§7Показать ключ");
   }

   private static String presetDisplayName(String var0) {
      if (var0 == null) {
         return "Обычный";
      }

      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "tsundere" -> "Цундере";
         case "sarcastic" -> "Тролль";
         case "cute" -> "Милый";
         case "warrior" -> "Воин";
         case "custom" -> "Свой...";
         default -> "Обычный";
      };
   }

   private static String providerDisplayName(String var0) {
      if (var0 == null) {
         return "Бесплатный";
      }

      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "free" -> "Бесплатный";
         case "pollinations" -> "Pollinations";
         case "groq" -> "Groq";
         case "gemini" -> "Gemini";
         case "openrouter" -> "OpenRouter";
         case "cerebras" -> "Cerebras";
         case "sambanova" -> "SambaNova";
         case "mistral" -> "Mistral";
         case "nvidia" -> "NVIDIA";
         case "deepseek" -> "DeepSeek";
         case "openai" -> "OpenAI";
         case "ollama" -> "Ollama (ПК!)";
         case "custom" -> "Свой URL";
         default -> var0;
      };
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      var1.method_25296(0, 0, this.field_22789, this.field_22790, -1207301614, -872020468);
      var1.method_25294(this.cardX - 2, this.cardY - 2, this.cardX + this.cardW + 2, this.cardY + this.cardH + 2, 1711276032);
      var1.method_25296(this.cardX, this.cardY, this.cardX + this.cardW, this.cardY + this.cardH, -350939615, -351400169);
      int var5 = this.draftEnabled ? -2513098 : -9736576;
      var1.method_25294(this.cardX, this.cardY, this.cardX + this.cardW, this.cardY + 2, var5);
      var1.method_25294(this.cardX, this.cardY + this.cardH - 1, this.cardX + this.cardW, this.cardY + this.cardH, -1999001802);
      var1.method_25294(this.cardX, this.cardY, this.cardX + 1, this.cardY + this.cardH, -1999001802);
      var1.method_25294(this.cardX + this.cardW - 1, this.cardY, this.cardX + this.cardW, this.cardY + this.cardH, -1999001802);
      var1.method_25294(this.cardX + 1, this.cardY + 2, this.cardX + this.cardW - 1, this.cardY + 24, 1428299822);
      var1.method_51439(this.field_22793, class_2561.method_43470("§6✦ §lБоря: Живой ИИ-чат §ev3.3"), this.cardX + 12, this.cardY + 9, -1, true);
      String var6 = this.draftEnabled ? "§a● ВКЛ §7· " + providerDisplayName(this.draftProvider) : "§c● ВЫКЛ §7· Оффлайн";
      int var7 = this.field_22793.method_1727(var6);
      var1.method_51439(this.field_22793, class_2561.method_43470(var6), this.cardX + this.cardW - var7 - 12, this.cardY + 9, -1, true);
      int var8 = this.cardX + 12;
      if (this.persRowY > 0) {
         var1.method_51433(this.field_22793, "Свой стиль:", var8, this.persRowY + 5, -10133, false);
      }

      if (this.showAdvanced) {
         if (this.keyRowY > 0) {
            var1.method_51433(this.field_22793, "API-ключ:", var8, this.keyRowY + 5, -3091228, false);
         }

         if (this.modelRowY > 0) {
            var1.method_51433(this.field_22793, "Модель:", var8, this.modelRowY + 5, -3091228, false);
         }

         if (this.urlRowY > 0) {
            var1.method_51433(this.field_22793, "URL API:", var8, this.urlRowY + 5, -3091228, false);
         }
      }

      String var9 = this.statusMessage.isEmpty() ? "§a10+ бесплатных моделей + резерв §8· 0% нагрузки на ПК" : this.statusMessage;
      var1.method_25300(this.field_22793, var9, this.field_22789 / 2, this.statusY, this.statusMessage.isEmpty() ? -7696736 : this.statusColor);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      super.method_25394(var1, var2, var3, var4);
   }

   public boolean method_25404(int var1, int var2, int var3) {
      if (!this.capturingVoiceKey) {
         return super.method_25404(var1, var2, var3);
      }

      this.capturingVoiceKey = false;
      if (var1 == 256) {
         this.statusMessage = "Переназначение отменено";
         this.statusColor = -4669232;
      } else if (var1 != 259 && var1 != 261) {
         BoryaVoiceController.setBoundKey(class_3675.method_15985(var1, var2));
         this.statusMessage = "Клавиша ГС назначена: [" + BoryaVoiceController.getKeyLabel() + "]";
         this.statusColor = -8656756;
      } else {
         BoryaVoiceController.resetBoundKeyToDefault();
         this.statusMessage = "Клавиша ГС сброшена на [" + BoryaVoiceController.getKeyLabel() + "]";
         this.statusColor = -8656756;
      }

      if (this.voiceKeyBtn != null) {
         this.voiceKeyBtn.method_25355(this.voiceKeyLabel());
      }

      return true;
   }

   public boolean method_25402(double var1, double var3, int var5) {
      if (!this.capturingVoiceKey) {
         return super.method_25402(var1, var3, var5);
      }

      this.capturingVoiceKey = false;
      if (var5 == 0 && this.voiceKeyBtn != null && this.voiceKeyBtn.method_25405(var1, var3)) {
         this.statusMessage = "Переназначение отменено";
         this.statusColor = -4669232;
      } else {
         BoryaVoiceController.setBoundKey(class_307.field_1672.method_1447(var5));
         this.statusMessage = "Кнопка ГС назначена: [" + BoryaVoiceController.getKeyLabel() + "]";
         this.statusColor = -8656756;
      }

      if (this.voiceKeyBtn != null) {
         this.voiceKeyBtn.method_25355(this.voiceKeyLabel());
      }

      return true;
   }

   public void method_25419() {
      this.capturingVoiceKey = false;
      this.applyToConfigAndSave();
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }
}
