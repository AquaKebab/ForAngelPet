package com.boryaaichat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class BoryaAiCommands {
   private BoryaAiCommands() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(var0, var1, var2) -> {
         registerBoryaDirect(var0);
         registerBoryaAiConfig(var0);
         registerBoryaVoice(var0);
      });
   }

   private static void registerBoryaDirect(CommandDispatcher<class_2168> var0) {
      var0.register(
         (LiteralArgumentBuilder)class_2170.method_9247("borya").then(class_2170.method_9244("message", StringArgumentType.greedyString()).executes(var0x -> {
            class_3222 var1 = ((class_2168)var0x.getSource()).method_44023();
            if (var1 == null) {
               ((class_2168)var0x.getSource()).method_9213(class_2561.method_43470("Команда только для игрока."));
               return 0;
            } else {
               String var2 = StringArgumentType.getString(var0x, "message");
               var1.method_43496(class_2561.method_43470("§7[Ты -> Боре] §f" + var2));
               BoryaAiChatManager.handleChat(var1, var2, true);
               return 1;
            }
         }))
      );
   }

   private static void registerBoryaAiConfig(CommandDispatcher<class_2168> var0) {
      var0.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                  "boryaai"
                                                               )
                                                               .executes(var0x -> sendStatus((class_2168)var0x.getSource())))
                                                            .then(class_2170.method_9247("status").executes(var0x -> sendStatus((class_2168)var0x.getSource()))))
                                                         .then(
                                                            ((LiteralArgumentBuilder)class_2170.method_9247("on").requires(var0x -> var0x.method_9259(2)))
                                                               .executes(
                                                                  var0x -> {
                                                                     BoryaAiConfig var1 = BoryaAiConfig.get();
                                                                     var1.enabled = true;
                                                                     var1.save();
                                                                     ((class_2168)var0x.getSource())
                                                                        .method_9226(
                                                                           () -> class_2561.method_43470(
                                                                              "§a[Боря ИИ] Живой ИИ-чат ВКЛЮЧЕН! §7Провайдер: §f" + var1.provider
                                                                           ),
                                                                           false
                                                                        );
                                                                     return 1;
                                                                  }
                                                               )
                                                         ))
                                                      .then(
                                                         ((LiteralArgumentBuilder)class_2170.method_9247("off").requires(var0x -> var0x.method_9259(2)))
                                                            .executes(
                                                               var0x -> {
                                                                  BoryaAiConfig var1 = BoryaAiConfig.get();
                                                                  var1.enabled = false;
                                                                  var1.save();
                                                                  ((class_2168)var0x.getSource())
                                                                     .method_9226(
                                                                        () -> class_2561.method_43470(
                                                                           "§e[Боря ИИ] ИИ-чат ВЫКЛЮЧЕН. §7Боря вернулся к обычным оффлайн-репликам."
                                                                        ),
                                                                        false
                                                                     );
                                                                  return 1;
                                                               }
                                                            )
                                                      ))
                                                   .then(
                                                      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("proactive")
                                                               .requires(var0x -> var0x.method_9259(2)))
                                                            .then(
                                                               class_2170.method_9247("on")
                                                                  .executes(
                                                                     var0x -> {
                                                                        BoryaAiConfig var1 = BoryaAiConfig.get();
                                                                        var1.proactiveReplies = true;
                                                                        var1.save();
                                                                        ((class_2168)var0x.getSource())
                                                                           .method_9226(
                                                                              () -> class_2561.method_43470(
                                                                                 "§a[Боря ИИ] Самостоятельные реплики Бори на события ВКЛЮЧЕНЫ."
                                                                              ),
                                                                              false
                                                                           );
                                                                        return 1;
                                                                     }
                                                                  )
                                                            ))
                                                         .then(
                                                            class_2170.method_9247("off")
                                                               .executes(
                                                                  var0x -> {
                                                                     BoryaAiConfig var1 = BoryaAiConfig.get();
                                                                     var1.proactiveReplies = false;
                                                                     var1.save();
                                                                     ((class_2168)var0x.getSource())
                                                                        .method_9226(
                                                                           () -> class_2561.method_43470(
                                                                              "§e[Боря ИИ] Самостоятельные реплики ВЫКЛЮЧЕНЫ (отвечает только когда пишешь сам)."
                                                                           ),
                                                                           false
                                                                        );
                                                                     return 1;
                                                                  }
                                                               )
                                                         )
                                                   ))
                                                .then(
                                                   class_2170.method_9247("memory")
                                                      .executes(
                                                         var0x -> {
                                                            class_3222 var1 = ((class_2168)var0x.getSource()).method_44023();
                                                            if (var1 == null) {
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9226(
                                                                     () -> class_2561.method_43470(
                                                                        "§7[Боря ИИ] Всего фактов в памяти: §e" + BoryaAiMemory.totalFactCount()
                                                                     ),
                                                                     false
                                                                  );
                                                               return 1;
                                                            }

                                                            List var2 = BoryaAiMemory.getFactsForPlayer(var1.method_5667());
                                                            if (var2.isEmpty()) {
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9226(
                                                                     () -> class_2561.method_43470(
                                                                        "§7[Боря ИИ] Боря пока не запомнил личных фактов. Расскажи ему о себе в чате!"
                                                                     ),
                                                                     false
                                                                  );
                                                            } else {
                                                               StringBuilder var3 = new StringBuilder("§6✦ Что Боря помнит о тебе (§e" + var2.size() + "§6):\n");

                                                               for (int var4 = 0; var4 < var2.size(); var4++) {
                                                                  var3.append("§7").append(var4 + 1).append(". §f").append((String)var2.get(var4));
                                                                  if (var4 + 1 < var2.size()) {
                                                                     var3.append("\n");
                                                                  }
                                                               }

                                                               var3.append("\n§8Сбросить всё: /boryaai forget");
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9226(() -> class_2561.method_43470(var3.toString()), false);
                                                            }

                                                            return 1;
                                                         }
                                                      )
                                                ))
                                             .then(
                                                ((LiteralArgumentBuilder)class_2170.method_9247("personality").requires(var0x -> var0x.method_9259(2)))
                                                   .then(
                                                      class_2170.method_9244("preset", StringArgumentType.greedyString())
                                                         .suggests((var0x, var1) -> {
                                                            for (String var5 : new String[]{"default", "tsundere", "sarcastic", "cute", "warrior"}) {
                                                               var1.suggest(var5);
                                                            }

                                                            return var1.buildFuture();
                                                         })
                                                         .executes(
                                                            var0x -> {
                                                               String var1 = StringArgumentType.getString(var0x, "preset").trim();
                                                               BoryaAiConfig var2 = BoryaAiConfig.get();
                                                               String var3 = var1.toLowerCase(Locale.ROOT);
                                                               if (!"default".equals(var3)
                                                                  && !"tsundere".equals(var3)
                                                                  && !"sarcastic".equals(var3)
                                                                  && !"cute".equals(var3)
                                                                  && !"warrior".equals(var3)) {
                                                                  var2.personalityPreset = "custom";
                                                                  var2.customPersonality = var1;
                                                               } else {
                                                                  var2.personalityPreset = var3;
                                                                  var2.customPersonality = "";
                                                               }

                                                               var2.save();
                                                               BoryaAiClient.clearAllHistory();
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9226(
                                                                     () -> class_2561.method_43470(
                                                                        "§a[Боря ИИ] Характер обновлён: §e"
                                                                           + var2.personalityPreset
                                                                           + " §7(история диалога сброшена, факты сохранены)"
                                                                     ),
                                                                     false
                                                                  );
                                                               return 1;
                                                            }
                                                         )
                                                   )
                                             ))
                                          .then(
                                             ((LiteralArgumentBuilder)class_2170.method_9247("provider").requires(var0x -> var0x.method_9259(2)))
                                                .then(
                                                   class_2170.method_9244("name", StringArgumentType.word())
                                                      .suggests(
                                                         (var0x, var1) -> {
                                                            for (String var5 : new String[]{
                                                               "free",
                                                               "pollinations",
                                                               "groq",
                                                               "gemini",
                                                               "openrouter",
                                                               "cerebras",
                                                               "sambanova",
                                                               "mistral",
                                                               "nvidia",
                                                               "deepseek",
                                                               "openai",
                                                               "ollama",
                                                               "custom"
                                                            }) {
                                                               var1.suggest(var5);
                                                            }

                                                            return var1.buildFuture();
                                                         }
                                                      )
                                                      .executes(
                                                         var0x -> {
                                                            String var1 = StringArgumentType.getString(var0x, "name");
                                                            BoryaAiConfig var2 = BoryaAiConfig.get();
                                                            if (!var2.applyProviderPreset(var1)) {
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9213(
                                                                     class_2561.method_43470(
                                                                        "§cНеизвестный провайдер. Доступны: free, pollinations, groq, gemini, openrouter, cerebras, sambanova, mistral, nvidia, deepseek, openai, ollama, custom"
                                                                     )
                                                                  );
                                                               return 0;
                                                            } else {
                                                               BoryaAiClient.resetCircuitBreakers();
                                                               ((class_2168)var0x.getSource())
                                                                  .method_9226(
                                                                     () -> class_2561.method_43470(
                                                                        "§a[Боря ИИ] Провайдер: §f"
                                                                           + var2.provider
                                                                           + " §7| Модель: §f"
                                                                           + var2.effectiveModel()
                                                                           + (
                                                                              "ollama".equals(var2.provider)
                                                                                 ? " §c(Внимание: локальная модель грузит твой ПК!)"
                                                                                 : ""
                                                                           )
                                                                           + (
                                                                              var2.requiresApiKey() && var2.apiKey.isEmpty()
                                                                                 ? " §e(задай ключ: /boryaai key <ключ>)"
                                                                                 : ""
                                                                           )
                                                                     ),
                                                                     false
                                                                  );
                                                               return 1;
                                                            }
                                                         }
                                                      )
                                                )
                                          ))
                                       .then(
                                          ((LiteralArgumentBuilder)class_2170.method_9247("key").requires(var0x -> var0x.method_9259(2)))
                                             .then(
                                                class_2170.method_9244("apikey", StringArgumentType.greedyString())
                                                   .executes(
                                                      var0x -> {
                                                         String var1 = StringArgumentType.getString(var0x, "apikey").trim();
                                                         BoryaAiConfig var2 = BoryaAiConfig.get();
                                                         if (!"clear".equalsIgnoreCase(var1) && !"none".equalsIgnoreCase(var1) && !"-".equals(var1)) {
                                                            var2.apiKey = var1;
                                                            var2.autoDetectProviderForNewKey();
                                                            var2.save();
                                                            BoryaAiClient.resetCircuitBreakers();
                                                            ((class_2168)var0x.getSource())
                                                               .method_9226(
                                                                  () -> class_2561.method_43470(
                                                                     "§a[Боря ИИ] API-ключ сохранён: §f"
                                                                        + var2.maskedKey()
                                                                        + " §7| Провайдер: §f"
                                                                        + var2.provider
                                                                  ),
                                                                  false
                                                               );
                                                         } else {
                                                            var2.apiKey = "";
                                                            var2.save();
                                                            ((class_2168)var0x.getSource())
                                                               .method_9226(() -> class_2561.method_43470("§e[Боря ИИ] API-ключ очищен."), false);
                                                         }

                                                         return 1;
                                                      }
                                                   )
                                             )
                                       ))
                                    .then(
                                       ((LiteralArgumentBuilder)class_2170.method_9247("model").requires(var0x -> var0x.method_9259(2)))
                                          .then(class_2170.method_9244("modelName", StringArgumentType.greedyString()).executes(var0x -> {
                                             String var1 = StringArgumentType.getString(var0x, "modelName").trim();
                                             BoryaAiConfig var2 = BoryaAiConfig.get();
                                             var2.model = var1;
                                             var2.save();
                                             ((class_2168)var0x.getSource())
                                                .method_9226(() -> class_2561.method_43470("§a[Боря ИИ] Модель: §f" + var2.effectiveModel()), false);
                                             return 1;
                                          }))
                                    ))
                                 .then(
                                    ((LiteralArgumentBuilder)class_2170.method_9247("url").requires(var0x -> var0x.method_9259(2)))
                                       .then(class_2170.method_9244("endpointUrl", StringArgumentType.greedyString()).executes(var0x -> {
                                          String var1 = StringArgumentType.getString(var0x, "endpointUrl").trim();
                                          if (!var1.startsWith("http://") && !var1.startsWith("https://")) {
                                             ((class_2168)var0x.getSource())
                                                .method_9213(class_2561.method_43470("§cURL должен начинаться с http:// или https://"));
                                             return 0;
                                          } else {
                                             BoryaAiConfig var2 = BoryaAiConfig.get();
                                             var2.provider = "custom";
                                             var2.apiUrl = var1;
                                             var2.save();
                                             ((class_2168)var0x.getSource())
                                                .method_9226(() -> class_2561.method_43470("§a[Боря ИИ] Кастомный URL сохранён: §f" + var1), false);
                                             return 1;
                                          }
                                       }))
                                 ))
                              .then(
                                 ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("actions").requires(var0x -> var0x.method_9259(2)))
                                       .then(class_2170.method_9247("on").executes(var0x -> {
                                          BoryaAiConfig var1 = BoryaAiConfig.get();
                                          var1.allowActions = true;
                                          var1.save();
                                          ((class_2168)var0x.getSource())
                                             .method_9226(() -> class_2561.method_43470("§a[Боря ИИ] Выполнение приказов из речи ВКЛЮЧЕНО."), false);
                                          return 1;
                                       })))
                                    .then(
                                       class_2170.method_9247("off")
                                          .executes(
                                             var0x -> {
                                                BoryaAiConfig var1 = BoryaAiConfig.get();
                                                var1.allowActions = false;
                                                var1.save();
                                                ((class_2168)var0x.getSource())
                                                   .method_9226(
                                                      () -> class_2561.method_43470("§e[Боря ИИ] Выполнение приказов из речи ВЫКЛЮЧЕНО (только болтовня)."),
                                                      false
                                                   );
                                                return 1;
                                             }
                                          )
                                    )
                              ))
                           .then(
                              ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("echo").requires(var0x -> var0x.method_9259(2)))
                                    .then(class_2170.method_9247("on").executes(var0x -> {
                                       BoryaAiConfig var1 = BoryaAiConfig.get();
                                       var1.showChatEcho = true;
                                       var1.save();
                                       ((class_2168)var0x.getSource())
                                          .method_9226(() -> class_2561.method_43470("§a[Боря ИИ] Дублирование ответов Бори в чат ВКЛЮЧЕНО."), false);
                                       return 1;
                                    })))
                                 .then(
                                    class_2170.method_9247("off")
                                       .executes(
                                          var0x -> {
                                             BoryaAiConfig var1 = BoryaAiConfig.get();
                                             var1.showChatEcho = false;
                                             var1.save();
                                             ((class_2168)var0x.getSource())
                                                .method_9226(
                                                   () -> class_2561.method_43470("§e[Боря ИИ] Дублирование в чат ВЫКЛЮЧЕНО (только облачко Бори)."), false
                                                );
                                             return 1;
                                          }
                                       )
                                 )
                           ))
                        .then(
                           class_2170.method_9247("clear")
                              .executes(
                                 var0x -> {
                                    class_3222 var1 = ((class_2168)var0x.getSource()).method_44023();
                                    if (var1 != null) {
                                       BoryaAiMemory.clearHistoryForPlayer(var1.method_5667(), false);
                                    } else {
                                       BoryaAiMemory.clearAll(false);
                                    }

                                    ((class_2168)var0x.getSource())
                                       .method_9226(
                                          () -> class_2561.method_43470(
                                             "§a[Боря ИИ] История диалога очищена! §7(Личные факты сохранены; удалить всё: /boryaai forget)"
                                          ),
                                          false
                                       );
                                    return 1;
                                 }
                              )
                        ))
                     .then(class_2170.method_9247("forget").executes(var0x -> {
                        class_3222 var1 = ((class_2168)var0x.getSource()).method_44023();
                        if (var1 != null) {
                           BoryaAiMemory.clearHistoryForPlayer(var1.method_5667(), true);
                        } else {
                           BoryaAiMemory.clearAll(true);
                        }

                        ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§e[Боря ИИ] Боря забыл всю историю и личные факты."), false);
                        return 1;
                     })))
                  .then(((LiteralArgumentBuilder)class_2170.method_9247("reload").requires(var0x -> var0x.method_9259(2))).executes(var0x -> {
                     BoryaAiConfig.reload();
                     ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§a[Боря ИИ] Конфиг перезагружен!"), false);
                     return sendStatus((class_2168)var0x.getSource());
                  })))
               .then(
                  class_2170.method_9247("help")
                     .executes(
                        var0x -> {
                           ((class_2168)var0x.getSource())
                              .method_9226(
                                 () -> class_2561.method_43470(
                                    "§6=== Боря ИИ v3.3 — Шпаргалка ===\n§7Пиши в чат, §f/borya <текст> §7или §aзажми [U] и говори в микрофон§7:\n§e• §f«сломай этот блок» / «поставь верстак» / «поставь факел»\n§e• §f«сходи в шахту за алмазами» / «наруби дерева» / «порыбачь»\n§e• §f«дай еды» / «возьми меч» / «обними» / «дай пять»\n§7Голосовой ввод: §f/boryavoice §7| Настройки: §fESC → Настройки → ИИ-чат Бори\n§7Свой API-ключ: §aGroq / Gemini / OpenRouter §7(опционально, по умолчанию всё бесплатно)"
                                 ),
                                 false
                              );
                           return 1;
                        }
                     )
               ))
            .then(
               class_2170.method_9247("test")
                  .executes(
                     var0x -> {
                        class_2168 var1 = (class_2168)var0x.getSource();
                        MinecraftServer var2 = var1.method_9211();
                        var1.method_9226(() -> class_2561.method_43470("§7[Боря ИИ] Проверяю связь с ИИ v3.0..."), false);
                        BoryaAiClient.testPingAsync()
                           .whenComplete(
                              (var2x, var3) -> var2.execute(
                                 () -> {
                                    if (var3 == null && var2x != null && var2x.ok()) {
                                       var1.method_9226(
                                          () -> class_2561.method_43470(
                                             "§a[Боря ИИ] Связь ОК (§f"
                                                + var2x.latencyMs()
                                                + "мс§a, модель: §f"
                                                + var2x.model()
                                                + "§a)\n§6<Боря> §f"
                                                + var2x.text()
                                          ),
                                          false
                                       );
                                    } else {
                                       String var3x = var3 != null ? var3.getMessage() : (var2x != null ? var2x.error() : "ошибка");
                                       var1.method_9213(class_2561.method_43470("§c[Боря ИИ] Ошибка связи: §f" + var3x));
                                    }
                                 }
                              )
                           );
                        return 1;
                     }
                  )
            )
      );
   }

   private static int sendStatus(class_2168 var0) {
      BoryaAiConfig var1 = BoryaAiConfig.get();
      class_3222 var2 = var0.method_44023();
      int var3 = var2 != null ? BoryaAiMemory.turnCountForPlayer(var2.method_5667()) : 0;
      int var4 = var2 != null ? BoryaAiMemory.getFactsForPlayer(var2.method_5667()).size() : BoryaAiMemory.totalFactCount();
      String var5 = "§6=== Боря: Живой ИИ-чат v3.3 ===\n§7Состояние: "
         + (var1.enabled ? "§aВКЛЮЧЕН" : "§cВЫКЛЮЧЕН")
         + " §7| Голос [U]: "
         + (var1.voiceEnabled ? "§aВКЛ" : "§cВЫКЛ")
         + " §7| Характер: §e"
         + var1.personalityPreset
         + "\n§7Провайдер: §f"
         + var1.provider
         + " §7| Модель: §f"
         + var1.effectiveModel()
         + "\n§7Приказы: "
         + (var1.allowActions ? "§aда" : "§cнет")
         + " §7| Реплики сам: "
         + (var1.proactiveReplies ? "§aда" : "§cнет")
         + " §7| Память: §f"
         + var3
         + " §7репл., §e"
         + var4
         + " §7фактов\n§7Команды: §f/boryaai help §7| §f/boryavoice §7| §f/boryaai memory §7| §f/boryaai test";
      var0.method_9226(() -> class_2561.method_43470(var5), false);
      return 1;
   }

   private static void registerBoryaVoice(CommandDispatcher<class_2168> var0) {
      var0.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                 "boryavoice"
                              )
                              .executes(var0x -> sendVoiceStatus((class_2168)var0x.getSource())))
                           .then(class_2170.method_9247("status").executes(var0x -> sendVoiceStatus((class_2168)var0x.getSource()))))
                        .then(class_2170.method_9247("on").executes(var0x -> {
                           BoryaAiConfig var1 = BoryaAiConfig.get();
                           var1.voiceEnabled = true;
                           var1.save();
                           ((class_2168)var0x.getSource())
                              .method_9226(() -> class_2561.method_43470("§a[Боря Голос] Голосовой ввод (клавиша [U]) ВКЛЮЧЕН!"), false);
                           return 1;
                        })))
                     .then(class_2170.method_9247("off").executes(var0x -> {
                        BoryaAiConfig var1 = BoryaAiConfig.get();
                        var1.voiceEnabled = false;
                        var1.save();
                        ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§e[Боря Голос] Голосовой ввод ВЫКЛЮЧЕН."), false);
                        return 1;
                     })))
                  .then(((LiteralArgumentBuilder)class_2170.method_9247("echo").then(class_2170.method_9247("on").executes(var0x -> {
                     BoryaAiConfig var1 = BoryaAiConfig.get();
                     var1.voiceShowEcho = true;
                     var1.save();
                     ((class_2168)var0x.getSource())
                        .method_9226(() -> class_2561.method_43470("§a[Боря Голос] Показ распознанной фразы в чате ВКЛЮЧЕН."), false);
                     return 1;
                  }))).then(class_2170.method_9247("off").executes(var0x -> {
                     BoryaAiConfig var1 = BoryaAiConfig.get();
                     var1.voiceShowEcho = false;
                     var1.save();
                     ((class_2168)var0x.getSource())
                        .method_9226(() -> class_2561.method_43470("§e[Боря Голос] Показ распознанной фразы в чате ВЫКЛЮЧЕН."), false);
                     return 1;
                  }))))
               .then(((LiteralArgumentBuilder)class_2170.method_9247("hud").then(class_2170.method_9247("on").executes(var0x -> {
                  BoryaAiConfig var1 = BoryaAiConfig.get();
                  var1.voiceHudEnabled = true;
                  var1.save();
                  ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§a[Боря Голос] Индикатор микрофона на экране ВКЛЮЧЕН."), false);
                  return 1;
               }))).then(class_2170.method_9247("off").executes(var0x -> {
                  BoryaAiConfig var1 = BoryaAiConfig.get();
                  var1.voiceHudEnabled = false;
                  var1.save();
                  ((class_2168)var0x.getSource()).method_9226(() -> class_2561.method_43470("§e[Боря Голос] Индикатор микрофона на экране ВЫКЛЮЧЕН."), false);
                  return 1;
               }))))
            .then(
               ((LiteralArgumentBuilder)class_2170.method_9247("url").requires(var0x -> var0x.method_9259(2)))
                  .then(
                     class_2170.method_9244("endpoint", StringArgumentType.greedyString())
                        .executes(
                           var0x -> {
                              String var1 = StringArgumentType.getString(var0x, "endpoint").trim();
                              BoryaAiConfig var2 = BoryaAiConfig.get();
                              if ("reset".equalsIgnoreCase(var1) || "default".equalsIgnoreCase(var1)) {
                                 var2.voiceSttUrl = "https://doxologong-cloud-borya-proxy-c3fd.twc1.net/v1/stt";
                                 var2.save();
                                 ((class_2168)var0x.getSource())
                                    .method_9226(
                                       () -> class_2561.method_43470("§a[Боря Голос] Восстановлен стандартный STT-сервер: §f" + var2.voiceSttUrl), false
                                    );
                                 return 1;
                              } else if (!var1.startsWith("http://") && !var1.startsWith("https://")) {
                                 ((class_2168)var0x.getSource())
                                    .method_9213(class_2561.method_43470("§cURL должен начинаться с http:// или https:// (или напиши reset)"));
                                 return 0;
                              } else {
                                 var2.voiceSttUrl = var1;
                                 var2.save();
                                 ((class_2168)var0x.getSource())
                                    .method_9226(() -> class_2561.method_43470("§a[Боря Голос] STT-сервер обновлён: §f" + var2.voiceSttUrl), false);
                                 return 1;
                              }
                           }
                        )
                  )
            )
      );
   }

   private static int sendVoiceStatus(class_2168 var0) {
      BoryaAiConfig var1 = BoryaAiConfig.get();
      String var2 = var1.voiceMicName != null && !var1.voiceMicName.isBlank() ? var1.voiceMicName : "Авто (системный)";
      var0.method_9226(
         () -> class_2561.method_43470(
            "§6=== Боря: Голосовой ввод v3.3 ===\n§7Состояние: "
               + (var1.voiceEnabled ? "§aВКЛЮЧЕН" : "§cВЫКЛЮЧЕН")
               + " §7| Клавиша: §e[U] §8(менять в Управлении)\n§7Микрофон: §b"
               + var2
               + " §7| Лимит фразы: §f"
               + var1.voiceMaxSeconds
               + "с\n§7Эхо в чат: "
               + (var1.voiceShowEcho ? "§aда" : "§cнет")
               + " §7| HUD на экране: "
               + (var1.voiceHudEnabled ? "§aда" : "§cнет")
               + "\n§7Команды: §f/boryavoice on|off §7| §fecho on|off §7| §fhud on|off"
         ),
         false
      );
      return 1;
   }
}
