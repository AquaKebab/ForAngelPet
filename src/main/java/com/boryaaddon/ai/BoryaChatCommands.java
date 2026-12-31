package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Wood;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1308;
import net.minecraft.class_1542;
import net.minecraft.class_1560;
import net.minecraft.class_1569;
import net.minecraft.class_1590;
import net.minecraft.class_1628;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1753;
import net.minecraft.class_1787;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1819;
import net.minecraft.class_1820;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_4836;
import net.minecraft.class_7260;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;

public final class BoryaChatCommands {
   private static final Random CMD_RNG = new Random();

   private BoryaChatCommands() {
   }

   public static boolean tryExecute(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      if (BoryaBaseFixesHelper.tryHandleManualHomeChat(var0, var1, var2, var3)) {
         return true;
      }

      if (RainWaterHelper.tryHandleRainOrWaterCall(var0, var1, var2, var3, var4)) {
         return true;
      }

      if (PortalAndDimensionHelper.tryHandlePortalChat(var0, var1, var2, var3, var4)) {
         return true;
      }

      if (BoryaTaczCompatHelper.tryHandleChat(var0, var1, var2, var3, var4)) {
         return true;
      }

      boolean var5 = hasNegationWord(var3, var4);
      boolean var6 = var4.length <= 3;
      boolean var7 = hasAny(var3, var4, new String[]{"хватит"}, null)
         && !var3.contains("не хватит")
         && !var3.contains("не хватает")
         && !var3.contains("мне хватит")
         && !var3.contains("ему хватит")
         && !var3.contains("тебе хватит");
      boolean var8 = hasAny(
            var3,
            var4,
            new String[]{
               "стой тут",
               "стой здесь",
               "стой на месте",
               "стой боря",
               "боря стой",
               "жди тут",
               "жди здесь",
               "жди меня",
               "подожди тут",
               "подожди здесь",
               "подожди меня",
               "подожди секунду",
               "не ходи",
               "не иди",
               "не беги",
               "не двигайся",
               "не шевелись",
               "не лезь",
               "не копай",
               "не ломай",
               "не руби",
               "не рыбачь",
               "не лови",
               "не сортируй",
               "не трогай",
               "можешь не ходить",
               "оставайся тут",
               "оставайся здесь",
               "будь тут",
               "будь здесь",
               "хватит работать",
               "хватит рыбачить",
               "хватит копать",
               "хватит рубить",
               "хватит сортировать",
               "бросай это",
               "брось это",
               "заканчивай",
               "отмена дела",
               "можешь отдыхать",
               "делай что хочешь"
            },
            new String[]{"стоп", "замри", "останов", "отбой", "перестан", "прекрат", "жди"}
         )
         || var7
         || var6 && hasAny(var3, var4, new String[]{"стой", "хватит", "отмена", "свободен", "боря хватит", "хватит боря", "боря свободен"}, null)
         || var5 && hasAny(var3, var4, (String[])null, new String[]{"копа", "рыбач", "руби", "лома", "сортир", "атак", "бей"});
      if (!var3.contains("не стой") && var8) {
         ElytraFlightHelper.forceLandIfFlying(var0);
         CoreBugFixHooks.stopAllCancellableTasks(var0, var1, var2, false);
         BoryaFollowHelper.stopFollowing(var0, var1, var2, false);
         AddonSpeech.speakExact(var0, "понял, торможу! стою тут на месте и ничего не трогаю", "спокойно", 9, (String)null, var2.method_33571());
         return true;
      }

      if (!var5 && CraftWorkLogic.tryHandleChatCraft(var0, var1, var2, var3, var4)) {
         return true;
      }

      if (hasAny(
            var3,
            var4,
            new String[]{
               "освободи руки",
               "убери из рук",
               "убери из руки",
               "спрячь из рук",
               "положи в сундук",
               "убери в сундук",
               "сложи в сундук",
               "выложи в сундук",
               "скинь в сундук",
               "сбрось в сундук",
               "сложи вещи",
               "выложи вещи",
               "сбрось хлам",
               "убери хлам",
               "разгрузи мешок",
               "разгрузись",
               "убери оружие",
               "спрячь оружие",
               "убери меч",
               "спрячь меч",
               "убери кирку",
               "убери топор",
               "убери удочку",
               "положи обратно",
               "убери обратно"
            },
            new String[]{"вылож", "разгруз"}
         )
         && !hasAny(var3, var4, new String[]{"убери этот блок", "убери блок", "убери камень", "убери землю", "убери дерево"}, (String[])null)) {
         return handlePutAwayOrStash(var0, var1, var2, var3, var4);
      }

      if (hasAny(
         var3,
         var4,
         new String[]{
            "рассортируй сундук",
            "сортируй сундук",
            "сортировка сундук",
            "порядок в сундук",
            "наведи порядок",
            "навести порядок",
            "разбери сундук",
            "разбери вещи",
            "разложи вещи",
            "разложи все по сундук",
            "разложи по сундук",
            "разложи по полочкам",
            "приберись в сундук",
            "прибери сундук",
            "уберись в сундук",
            "отсортируй сундук",
            "отсортируй вещи",
            "рассортируй вещи",
            "рассортируй все",
            "сортируй вещи",
            "сложи по порядку",
            "разложи по категориям"
         },
         new String[]{"рассортир", "отсортир", "сортир"}
      )) {
         return handleChestSortCommand(var0, var1, var2, var3);
      }

      boolean var9 = !var5
         && hasAny(
            var3,
            var4,
            new String[]{
               "принеси еды",
               "приниси еды",
               "принеси еду",
               "приниси еду",
               "найди еды",
               "найди еду",
               "поищи еды",
               "поищи еду",
               "добудь еды",
               "добудь еду",
               "надобудь еды",
               "добыть еды",
               "добывай еды",
               "добывай еду",
               "сходи за едой",
               "иди за едой",
               "пошли за едой",
               "принеси пожрать",
               "приниси пожрать",
               "найди пожрать",
               "добудь пожрать",
               "принеси поесть",
               "приниси поесть",
               "найди поесть",
               "добудь поесть",
               "поищи покушать",
               "добудь покушать",
               "добудь мяса",
               "добудь мясо",
               "найди мяса",
               "найди мясо",
               "принеси мяса",
               "приниси мяса",
               "принеси мясо",
               "приниси мясо",
               "наохоть еды",
               "поохоться за едой",
               "иди поохоться",
               "сходи поохоться"
            },
            null
         );
      if (var9) {
         BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
         boolean var19 = var3.contains("принеси") || var3.contains("приниси");
         return BoryaFoodForageHelper.startFoodForage(var0, var1, var2, var19);
      }

      boolean var10 = hasAny(
         var3,
         var4,
         new String[]{
            "копай над собой",
            "сломай над собой",
            "добудь над собой",
            "копай потолок",
            "копай под собой",
            "сломай под собой",
            "добудь под собой",
            "копай вниз",
            "наруби дерева",
            "наруби дерево",
            "руби дерево",
            "руби дерева",
            "руби лес",
            "добудь дерева",
            "добудь дерево",
            "добыть дерева",
            "добыть дерево",
            "наруби дров",
            "наруби бревен",
            "сруби дерево",
            "поруби дерево",
            "сходи за деревом",
            "иди за деревом",
            "пошли за деревом",
            "сходи за дровами",
            "иди за дровами",
            "принеси дерева",
            "принеси дерево",
            "приниси дерева",
            "принеси бревен",
            "принеси дров",
            "принеси дрова",
            "найди дерево",
            "найди дерева",
            "принеси угля",
            "принеси железа",
            "принеси камня",
            "сломай это",
            "сломай этот",
            "сломай эту",
            "добудь это",
            "добудь этот",
            "добудь эту",
            "выкопай это",
            "выкопай этот",
            "скопай это",
            "скопай этот",
            "убери этот блок",
            "снеси этот блок",
            "добудь уголь",
            "добудь железо",
            "добудь алмаз",
            "добудь золото",
            "добудь медь",
            "добудь изумруд",
            "добудь редстоун",
            "добудь лазурит",
            "добудь камень",
            "добудь руду",
            "скопай уголь",
            "скопай железо",
            "скопай алмаз",
            "скопай золото",
            "скопай медь",
            "скопай руду",
            "выкопай уголь",
            "выкопай железо",
            "выкопай алмаз",
            "выкопай руду",
            "покопай уголь",
            "покопай железо",
            "покопай камень"
         },
         new String[]{
            "добуд",
            "добыт",
            "добыва",
            "надобуд",
            "скопа",
            "выкопа",
            "накопа",
            "раскопа",
            "прокопа",
            "покопа",
            "наруб",
            "сруб",
            "поруб",
            "руби",
            "слома",
            "разлома",
            "разбе",
            "выдолб"
         }
      );
      if (var10 && !var5) {
         return handleTargetedMineCommand(var0, var1, var2, var3, var4);
      }

      if ((
            hasAny(
                  var3,
                  var4,
                  new String[]{
                     "дай мне",
                     "отдай мне",
                     "скинь мне",
                     "кинь мне",
                     "брось мне",
                     "поделись",
                     "дай еды",
                     "дай поесть",
                     "дай перекус",
                     "дай рыбу",
                     "отдай рыбу",
                     "скинь рыбу",
                     "отдай улов",
                     "дай руду",
                     "отдай руду",
                     "скинь руду",
                     "отдай уголь",
                     "дай уголь",
                     "дай угля",
                     "отдай железо",
                     "дай железо",
                     "дай железа",
                     "отдай алмаз",
                     "дай алмаз",
                     "отдай золото",
                     "дай золото",
                     "дай факел",
                     "отдай факел",
                     "скинь факел",
                     "дай удочку",
                     "отдай удочку",
                     "скинь удочку",
                     "дай кирку",
                     "отдай кирку",
                     "дай меч",
                     "отдай меч",
                     "дай топор",
                     "отдай топор",
                     "дай блоки",
                     "дай камня",
                     "дай камень",
                     "дай булыжник",
                     "дай дерева",
                     "дай дерево",
                     "дай доски",
                     "дай стрелы",
                     "отдай все",
                     "выкинь хлам",
                     "скинь хлам",
                     "выбрось хлам"
                  },
                  new String[]{"отда", "скинь", "скину", "выброс", "выкин", "подел"}
               )
               || startsWithGiveVerb(var4)
                  && !var3.contains("дай свет")
                  && !var3.contains("дай пять")
                  && !var3.contains("дай обним")
                  && !var3.contains("дай загадк")
         )
         && handleGiveItemCommand(var0, var1, var2, var3, var4)) {
         return true;
      }

      if (!var5
         && hasAny(
            var3,
            var4,
            new String[]{
               "идем за рыбой",
               "пойдем за рыбой",
               "пошли за рыбой",
               "иди за рыбой",
               "го за рыбой",
               "налови рыбы",
               "лови рыбу",
               "полови рыбу",
               "пошли на рыбалку",
               "идем на рыбалку",
               "пойдем на рыбалку",
               "давай на рыбалку",
               "го на рыбалку",
               "иди на рыбалку",
               "пора на рыбалку",
               "иди рыбачь",
               "иди порыбачь",
               "давай порыбачим",
               "порыбачь у воды",
               "закинь удочку",
               "забрось удочку"
            },
            new String[]{"порыбач", "налов"}
         )) {
         if (!AddonSkillsData.has(AddonSkill.FISH_CAST)) {
            AddonSpeech.speakExact(var0, "я ещё не умею рыбачить! открой Первый заброс в ветке Рыбалка (K)", "вопрос", 8, (String)null, var2.method_33571());
            return true;
         } else {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            AddonBoryaState.startOrder(var0, AddonBoryaState.Order.FISH, 9600L);
            speakCommandReply(
               var0,
               var1,
               pick(
                  "Ура, на рыбалку! Щас найду бережок и закину удочку!",
                  "Обожаю рыбалку! Пошел ловить свежую рыбку!",
                  "Мяу, рыбалка! Скоро натаскаю вкусного улова!",
                  "Понял! Бегу к воде с удочкой, жди треску и лосося!"
               ),
               "Хмф, ладно, схожу на рыбалку, рыбка мне как раз настроение поднимет!",
               "радость",
               4,
               var2.method_33571()
            );
            return true;
         }
      } else if (!var5
         && hasAny(
            var3,
            var4,
            new String[]{
               "иди в огород",
               "идем в огород",
               "займись огородом",
               "почисти огород",
               "собери урожай",
               "посади огород",
               "посади семена",
               "вспаши огород",
               "вспаши грядки",
               "проверь огород",
               "на грядки",
               "поработай в огороде",
               "собери пшеницу",
               "собери морковь",
               "собери картошку",
               "убери урожай",
               "полей огород",
               "удобри грядки"
            },
            (String[])null
         )) {
         if (!AddonSkillsData.has(AddonSkill.GARDEN_HARVEST)) {
            AddonSpeech.speakExact(var0, "открой первый навык в Садовничестве (K) и я займусь грядками!", "вопрос", 8, (String)null, var2.method_33571());
            return true;
         } else {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            AddonBoryaState.startOrder(var0, AddonBoryaState.Order.GARDEN, 4800L);
            speakCommandReply(
               var0,
               var1,
               pick("Понял, иду наводить порядок в огороде!", "Бегу проверять грядки и собирать урожай!", "Окей, займусь огородом, все посажу и соберу!"),
               "Ладно, присмотрю за грядками, хоть и ворчу!",
               "радость",
               9,
               var2.method_33571()
            );
            return true;
         }
      } else if (!var5
         && hasAny(
            var3,
            var4,
            new String[]{
               "покорми животных",
               "ухаживай за животными",
               "иди к животным",
               "постриги овец",
               "подстриги овец",
               "займись скотом",
               "займись животными",
               "покорми скот",
               "покорми коров",
               "покорми овец",
               "покорми свиней",
               "покорми куриц",
               "проверь животных",
               "подои коров",
               "собери молоко"
            },
            (String[])null
         )) {
         if (!AddonSkillsData.has(AddonSkill.HERD_FEED)) {
            AddonSpeech.speakExact(var0, "открой первый навык в Животноводстве (K) и я пойду к зверям!", "вопрос", 8, (String)null, var2.method_33571());
            return true;
         } else {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            AddonBoryaState.startOrder(var0, AddonBoryaState.Order.HERD, 4800L);
            speakCommandReply(
               var0,
               var1,
               pick("Ладно, бегу кормить и проверять зверюшек!", "Понял, пошел к животным на ферму!", "Уже бегу к нашим пушистым друзьям на ферму!"),
               "Хмф, пойду покормлю зверюшек, они хотя бы меня не толкают!",
               "радость",
               9,
               var2.method_33571()
            );
            return true;
         }
      } else if (var5
         || !hasAny(
               var3,
               var4,
               new String[]{
                  "сходи в шахту",
                  "сходить в шахту",
                  "пойди в шахту",
                  "пойти в шахту",
                  "иди в шахту",
                  "отправляйся в шахту",
                  "отправься в шахту",
                  "спустись в шахту",
                  "спускайся в шахту",
                  "залезь в шахту",
                  "покопай в шахте",
                  "копай в шахте",
                  "поработай в шахте",
                  "добудь в шахте",
                  "накопай в шахте",
                  "сбегай в шахту",
                  "сгоняй в шахту",
                  "в шахту сходи",
                  "в шахту иди",
                  "в шахту сгоняй",
                  "сходи за рудой",
                  "иди за рудой",
                  "иди копай руду",
                  "накопай руды",
                  "покопай руды",
                  "пора в шахту",
                  "давай в шахту"
               },
               (String[])null
            )
            && (!var3.equals("в шахту") && !var3.equals("боря в шахту") && !var3.equals("в шахту боря") || !MineProgress.взят("сам"))) {
         if (var5
            || !hasAny(
                  var3,
                  var4,
                  new String[]{
                     "идем в шахту",
                     "пойдем в шахту",
                     "пошли в шахту",
                     "го в шахту",
                     "погнали в шахту",
                     "в шахту со мной",
                     "идем копать руду",
                     "пойдем в пещеру",
                     "пошли в пещеру",
                     "го в пещеру",
                     "погнали в пещеру",
                     "спустимся в шахту",
                     "покопаем в шахте",
                     "пошли копать в шахту"
                  },
                  (String[])null
               )
               && !var3.equals("в шахту")
               && !var3.equals("боря в шахту")
               && !var3.equals("в шахту боря")) {
            if ((
                  var5
                     || !hasAny(
                        var3,
                        var4,
                        new String[]{
                           "иди домой",
                           "вали домой",
                           "беги домой",
                           "возвращайся домой",
                           "вернись домой",
                           "пора домой",
                           "домой боря",
                           "боря домой",
                           "пошли домой",
                           "идем домой",
                           "на базу",
                           "иди на базу"
                        },
                        (String[])null
                     )
               )
               && !var3.equals("домой")) {
               if (var5
                  || !hasAny(
                        var3,
                        var4,
                        new String[]{
                           "иди спать",
                           "иди спи",
                           "ложись спать",
                           "спать боря",
                           "боря спи",
                           "боря спать",
                           "ложись в кровать",
                           "пора баиньки",
                           "пора спать",
                           "поспи боря",
                           "боря поспи"
                        },
                        (String[])null
                     )
                     && !var3.equals("спать")
                     && !var3.equals("ложись")
                     && !var3.equals("поспи")) {
                  if (!var5 && BoryaAfkAnimHelper.tryHandleChat(var0, var1, var2, var3)) {
                     return true;
                  }

                  if ((
                        var5
                           || !hasAny(
                              var3,
                              var4,
                              new String[]{
                                 "идем за мной",
                                 "иди за мной",
                                 "пойдем за мной",
                                 "пошли за мной",
                                 "пошли со мной",
                                 "пойдем со мной",
                                 "идем со мной",
                                 "го со мной",
                                 "го за мной",
                                 "айда за мной",
                                 "айда со мной",
                                 "следуй за мной",
                                 "беги за мной",
                                 "за мной боря",
                                 "боря за мной",
                                 "за мной",
                                 "ко мне",
                                 "иди ко мне",
                                 "беги ко мне",
                                 "иди сюда",
                                 "беги сюда",
                                 "подойди сюда",
                                 "подойди ко мне",
                                 "сюда боря",
                                 "боря сюда",
                                 "боря идем",
                                 "боря пошли",
                                 "боря пойдем",
                                 "идем боря",
                                 "пошли боря",
                                 "пойдем боря",
                                 "не отставай",
                                 "двигай за мной",
                                 "погнали со мной",
                                 "пошли гулять",
                                 "пойдем гулять",
                                 "идем гулять",
                                 "погнали дальше",
                                 "пошли дальше"
                              },
                              new String[]{"подойд", "подтяг"}
                           )
                     )
                     && !var3.equals("пойдем")
                     && !var3.equals("пошли")
                     && !var3.equals("идем")
                     && !var3.equals("сюда")
                     && !var3.equals("айда")
                     && !var3.equals("погнали")
                     && !var3.equals("вперед")
                     && !var3.equals("го")) {
                     if (!var5
                        && hasAny(
                           var3,
                           var4,
                           new String[]{
                              "возьми меч",
                              "достань меч",
                              "возьми кирку",
                              "достань кирку",
                              "возьми топор",
                              "достань топор",
                              "возьми лопату",
                              "возьми мотыгу",
                              "возьми лук",
                              "достань лук",
                              "возьми щит",
                              "подними щит",
                              "возьми удочку",
                              "достань удочку",
                              "возьми факел",
                              "достань факел",
                              "возьми еду"
                           },
                           (String[])null
                        )) {
                        return handleEquipCommand(var0, var2, var4);
                     }

                     if ((
                           var5
                              || !hasAny(
                                 var3,
                                 var4,
                                 new String[]{"поешь боря", "боря поешь", "иди поешь", "покушай", "подкрепись", "съешь что нибудь", "похилься", "подлечись"},
                                 new String[]{"покуш", "подкреп", "похил", "подлеч"}
                              )
                        )
                        && !var3.equals("поешь")) {
                        if (hasAny(
                           var3,
                           var4,
                           new String[]{
                              "поищи руд", "найди руд", "найди алмаз", "поищи алмаз", "чуешь руд", "понюхай руд", "где алмаз", "где руда", "сканируй руд"
                           },
                           (String[])null
                        )) {
                           if (!AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE)) {
                              AddonSpeech.speakExact(
                                 var0, "для чутья на руду открой Кошачье чутьё в Дружбе (K)!", "вопрос", 8, (String)null, var2.method_33571()
                              );
                              return true;
                           } else {
                              FriendshipPerks.scanAndAnnounceOre(var0, var1, true);
                              return true;
                           }
                        } else if (!var5
                           && hasAny(
                              var3,
                              var4,
                              new String[]{"поставь факел", "факел поставь", "факел сюда", "дай свет", "освети тут", "поставь свет", "тут темно поставь"},
                              (String[])null
                           )) {
                           class_2338 var23 = var0.method_24515();
                           if (!var1.method_8320(var23).method_26215()
                              || !var1.method_8320(var23.method_10074()).method_26206(var1, var23.method_10074(), class_2350.field_11036)) {
                              var23 = var2.method_24515();
                           }

                           class_1263 var26 = var0.bag();

                           for (int var28 = 0; var28 < var26.method_5439(); var28++) {
                              class_1799 var14 = var26.method_5438(var28);
                              if (!var14.method_7960()
                                 && var14.method_31574(class_1802.field_8810)
                                 && var1.method_8320(var23).method_26215()
                                 && var1.method_8320(var23.method_10074()).method_26206(var1, var23.method_10074(), class_2350.field_11036)) {
                                 var14.method_7934(1);
                                 if (var14.method_7960()) {
                                    var26.method_5447(var28, class_1799.field_8037);
                                 }

                                 var26.method_5431();
                                 var1.method_8652(var23, class_2246.field_10336.method_9564(), 3);
                                 var0.method_6104(class_1268.field_5808);
                                 var1.method_8396((class_1657)null, var23, class_3417.field_14718, class_3419.field_15245, 0.75F, 1.0F);
                                 AddonSpeech.speakExact(
                                    var0, "готово, поставил факел! сразу светлее стало", "радость", 9, (String)null, class_243.method_24953(var23)
                                 );
                                 return true;
                              }
                           }

                           AddonSpeech.speakExact(var0, "у меня в мешке факелов нет! закинь штучку и я освещу", "вопрос", 8, (String)null, var2.method_33571());
                           return true;
                        } else if (!var5
                           && hasAny(
                              var3,
                              var4,
                              new String[]{
                                 "бей его",
                                 "убей его",
                                 "бей врага",
                                 "убей моба",
                                 "бей моба",
                                 "атакуй врага",
                                 "разберись с ним",
                                 "разберись с ними",
                                 "защищай меня",
                                 "охраняй меня",
                                 "прикрой меня",
                                 "помоги с мобами",
                                 "бей зомби",
                                 "бей скелета",
                                 "бей крипера",
                                 "бей паука"
                              },
                              new String[]{"атаку", "фас", "напада", "охраня"}
                           )) {
                           if (!CoreBugFixHooks.canBoryaFight()) {
                              AddonSpeech.speakExact(
                                 var0, "я пока не умею драться! открой навык «Бой» во вкладке Боря (K)", "испуг", 16, (String)null, var2.method_33571()
                              );
                              return true;
                           }

                           List var22 = var1.method_8390(
                              class_1308.class,
                              var2.method_5829().method_1009(20.0, 6.0, 20.0),
                              var2x -> {
                                 if (!var2x.method_5805() || !(var2x instanceof class_1569)) {
                                    return false;
                                 } else if (var2x instanceof class_7260) {
                                    return false;
                                 } else if (var2x instanceof class_1590 || var2x instanceof class_4836) {
                                    return var2x.method_5968() == var2 || var2x.method_5968() == var0;
                                 } else if (var2x instanceof class_1560 var4x) {
                                    return var4x.method_7028() || var4x.method_5968() == var2 || var4x.method_5968() == var0;
                                 } else {
                                    return var2x instanceof class_1628 var3x && var3x.method_5718() >= 0.5F
                                       ? var3x.method_5968() == var2 || var3x.method_5968() == var0
                                       : true;
                                 }
                              }
                           );
                           if (!var22.isEmpty()) {
                              class_1308 var25 = (class_1308)var22.get(0);
                              double var27 = var25.method_5858(var2);

                              for (class_1308 var16 : var22) {
                                 double var17 = var16.method_5858(var2);
                                 if (var17 < var27) {
                                    var27 = var17;
                                    var25 = var16;
                                 }
                              }

                              CoreBugFixHooks.cancelAllPhase8Tasks(var0);
                              BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
                              AddonBoryaState.stopOrder(var0);
                              var0.method_5980(var25);
                              var0.method_5942().method_6340();
                              var0.sendTo(var25.method_24515());
                              AddonSpeech.speakExact(var0, "В АТАКУ!! щас разберусь с ним!", "злой", 11, (String)null, var25.method_33571());
                           } else {
                              var0.flip("ходить за мной", true);
                              BoryaFollowHelper.onFollowStarted(var0);
                              AddonSpeech.speakExact(
                                 var0, "врагов рядом пока не вижу, но я начеку и прикрою тебя!", "спокойно", 3, (String)null, var2.method_33571()
                              );
                           }

                           return true;
                        } else if (hasAny(
                           var3,
                           var4,
                           new String[]{
                              "посмотри сюда", "глянь сюда", "смотри сюда", "смотри на меня", "посмотри на меня", "повернись ко мне", "глянь на меня"
                           },
                           (String[])null
                        )) {
                           class_243 var21 = var2.method_33571();
                           if (var3.contains("сюда")) {
                              class_239 var24 = var2.method_5745(12.0, 0.0F, false);
                              if (var24 instanceof class_3965 var13 && var24.method_17783() == class_240.field_1332) {
                                 var21 = class_243.method_24953(var13.method_17777());
                              }
                           }

                           var0.method_5988().method_6230(var21.field_1352, var21.field_1351, var21.field_1350, 60.0F, 60.0F);
                           var0.eyes().разглядывать(var21, 70);
                           AddonSpeech.speakExact(var0, "смотрю во все глаза! что там такое?", "вопрос", 6, (String)null, var21);
                           return true;
                        } else {
                           return false;
                        }
                     } else {
                        return handleEatCommand(var0, var1, var2);
                     }
                  } else {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var0);
                     BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
                     BoryaFollowHelper.startFollowReliably(var0, var1, var2, true);
                     return true;
                  }
               } else {
                  BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
                  BoryaPortalAndSleepHelper.requestSleep(var0, var1, var2);
                  return true;
               }
            } else {
               ElytraFlightHelper.forceLandIfFlying(var0);
               CoreBugFixHooks.cancelAllPhase8Tasks(var0);
               BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
               AddonBoryaState.stopOrder(var0);
               var0.flip("ходить за мной", false);
               BoryaFollowHelper.onSentHome(var0);
               HomeMemory.Дом var20 = var0.дом().дом();
               if (var20 != null) {
                  var0.method_5942().method_6340();
                  var0.sendTo(class_2338.method_49637(var20.x(), var20.низ() + 1, var20.z()));
                  AddonSpeech.speakExact(var0, "ладно, потопал домой отдыхать!", "спокойно", 9, (String)null, var2.method_33571());
               } else {
                  AddonSpeech.speakExact(var0, "я бы пошёл домой, но пока не знаю где наш дом!", "вопрос", 8, (String)null, var2.method_33571());
               }

               return true;
            }
         } else {
            if (!OpenSkills.шахта()) {
               AddonSpeech.speakExact(var0, "я ещё боюсь шахт! открой навык Шахта во вкладке Боря (K)", "испуг", 16, (String)null, var2.method_33571());
               return true;
            }

            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
            AddonBoryaState.stopOrder(var0);
            if (var0.шахта() instanceof MineLockAccessor var12 && var1.method_8311(var0.method_24515().method_10084())) {
               var12.boryaaddon$clearStuckMineLock();
            }

            var0.flip("ходить за мной", true);
            BoryaFollowHelper.onFollowStarted(var0);
            var0.sendTo(var2.method_24515());
            AddonSpeech.speakExact(var0, "погнали в шахту! кирка наготове, веди!", "радость", 9, (String)null, var2.method_33571());
            return true;
         }
      } else {
         return startSoloMineTrip(var0, var1, var2, null);
      }
   }

   private static boolean handlePutAwayOrStash(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      boolean var5 = var3.contains("сундук")
         || var3.contains("бочк")
         || var3.contains("сложи вещи")
         || var3.contains("выложи")
         || var3.contains("разгруз")
         || var3.contains("хлам");
      BoryaChatCommands.ItemFilter var6 = detectItemFilter(var4);
      if (var6 != null && var6.id.equals("rod") && AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.FISH)) {
         AddonBoryaState.stopOrder(var0);
      }

      if (var5) {
         class_2338 var14 = AddonBoryaState.findNearestStorageWithSpace(var1, var0.method_24515(), 16);
         if (var14 == null) {
            var14 = AddonBoryaState.findNearestStorageWithSpace(var1, var2.method_24515(), 16);
         }

         if (var14 != null) {
            class_1263 var17 = AddonBoryaState.resolveStorageContainer(var1, var14);
            if (var17 != null) {
               Predicate var9 = var6 != null
                  ? var6.pred
                  : var0x -> !var0x.method_7963()
                     && !var0x.method_57826(class_9334.field_50075)
                     && !var0x.method_31574(class_1802.field_8810)
                     && !var0x.method_31574(class_1802.field_8107);
               int var10 = 0;
               class_1799 var11 = AddonBoryaState.of(var0).holdingVisualProp ? class_1799.field_8037 : var0.method_6047();
               if (!var11.method_7960() && var9.test(var11)) {
                  class_1799 var12 = AddonBoryaState.insertInto(var17, var11.method_7972());
                  int var13 = var11.method_7947() - var12.method_7947();
                  if (var13 > 0) {
                     var10 += var13;
                     var0.method_6122(class_1268.field_5808, var12);
                  }
               }

               var10 += AddonBoryaState.depositMatchingToContainer(var0.bag(), var17, var9, 0);
               if (var10 > 0) {
                  var17.method_5431();
                  var1.method_8396((class_1657)null, var14, class_3417.field_14823, class_3419.field_15245, 0.6F, 1.0F);
                  String var19 = var6 != null ? var6.ruAcc : "лишние вещи";
                  AddonSpeech.speakExact(
                     var0, "положил " + var19 + " в сундук, всего " + var10 + "!", "радость", 9, (String)null, class_243.method_24953(var14)
                  );
               } else {
                  String var20 = var6 != null ? var6.ruGen : "лишних вещей";
                  AddonSpeech.speakExact(var0, "у меня сейчас нет " + var20 + ", чтобы убрать в сундук!", "спокойно", 3, (String)null, var2.method_33571());
               }

               return true;
            }
         }

         AddonSpeech.speakExact(var0, "рядом нет сундука со свободным местом!", "вопрос", 8, (String)null, var2.method_33571());
         return true;
      } else {
         class_1799 var7 = AddonBoryaState.of(var0).holdingVisualProp ? class_1799.field_8037 : var0.method_6047();
         if (var6 == null) {
            if (!var7.method_7960()) {
               class_1799 var16 = var0.stow(var7.method_7972());
               var0.method_6122(class_1268.field_5808, var16);
               AddonSpeech.speakExact(var0, "убрал всё из лап в мешок, руки свободны!", "спокойно", 9, (String)null, var2.method_33571());
            } else {
               AddonSpeech.speakExact(var0, "у меня лапы и так пустые!", "спокойно", 4, (String)null, var2.method_33571());
            }

            return true;
         } else {
            if (!var7.method_7960() && var6.pred.test(var7)) {
               class_1799 var15 = var0.stow(var7.method_7972());
               var0.method_6122(class_1268.field_5808, var15);
               AddonSpeech.speakExact(var0, "понял, убрал " + var6.ruAcc + " в мешок!", "спокойно", 9, (String)null, var2.method_33571());
               return true;
            }

            boolean var8 = !AddonBoryaState.findInBagOrChest(var0, var6.pred, 0).method_7960();
            if (var8) {
               AddonSpeech.speakExact(
                  var0, "я и так не держу " + var6.ruAcc + ", она спокойно лежит в мешке!", "спокойно", 4, (String)null, var2.method_33571()
               );
            } else {
               AddonSpeech.speakExact(var0, "у меня в руках и в мешке нет " + var6.ruGen + "!", "вопрос", 8, (String)null, var2.method_33571());
            }

            return true;
         }
      }
   }

   private static boolean handleChestSortCommand(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
      BoryaSmartChestHelper.requestSmartStashOrder(var0, var1, var2, true);
      return true;
   }

   private static boolean handleGiveItemCommand(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      boolean var5 = var3.contains("отдай все")
         || var3.contains("отдай всё")
         || var3.contains("весь лут")
         || var3.contains("всю добычу")
         || var3.contains("отдай добычу")
         || var3.contains("дай добычу")
         || var3.contains("скинь добычу")
         || var3.contains("выложи добычу")
         || var3.contains("отдай ресурсы")
         || var3.contains("дай ресурсы")
         || var3.contains("отдай вещи")
         || var3.contains("скинь ресурсы")
         || var3.contains("накопал")
         || var3.contains("добыл")
         || var3.contains("выкопал")
         || var3.contains("насобирал")
         || var3.contains("отдай мне все")
         || var3.contains("отдай мне всё");
      if (!var5) {
         BoryaChatCommands.ItemFilter var11 = detectItemFilter(var4);
         if (var11 == null) {
            return false;
         }

         if (var11.id.equals("food") && !var3.contains("всю") && !var3.contains("все")) {
            class_1799 var14 = takeFromBag(var0.bag(), var11.pred, 3);
            if (!var14.method_7960()) {
               tossToPlayer(var1, var0, var2, var14);
               AddonSpeech.speakExact(var0, "лови перекус! подкрепись как следует!", "радость", 9, (String)null, var2.method_33571());
            } else {
               BoryaFoodForageHelper.startFoodForage(var0, var1, var2, false);
            }

            return true;
         } else {
            int var12 = 0;
            class_1799 var15 = AddonBoryaState.of(var0).holdingVisualProp ? class_1799.field_8037 : var0.method_6047();
            if (!var15.method_7960() && var11.pred.test(var15)) {
               var12 += var15.method_7947();
               tossToPlayer(var1, var0, var2, var15.method_7972());
               var0.method_6122(class_1268.field_5808, class_1799.field_8037);
            }

            var12 += tossAllMatching(var1, var0, var2, var11.pred);
            if (var12 > 0) {
               AddonSpeech.speakExact(var0, "держи " + var11.ruAcc + ", всего " + var12 + "!", "радость", 9, (String)null, var2.method_33571());
            } else {
               AddonSpeech.speakExact(var0, "у меня сейчас нет " + var11.ruGen + "!", "вопрос", 8, (String)null, var2.method_33571());
            }

            return true;
         }
      } else {
         int var6 = 0;
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         if (var7 != null && !var7.targetedMineCollected.isEmpty()) {
            for (class_1799 var9 : var7.targetedMineCollected) {
               if (var9 != null && !var9.method_7960()) {
                  var6 += var9.method_7947();
                  tossToPlayer(var1, var0, var2, var9.method_7972());
               }
            }

            var7.targetedMineCollected.clear();
         }

         var6 += tossAllMatching(
            var1, var0, var2, var0x -> !var0x.method_7963() && !var0x.method_31574(class_1802.field_8107) && !var0x.method_31574(class_1802.field_8810), true
         );
         if (var6 > 0) {
            AddonSpeech.speakExact(
               var0, "держи всю добычу, всего " + var6 + "! оставил себе только инструменты и факелы", "радость", 9, (String)null, var2.method_33571()
            );
         } else {
            AddonSpeech.speakExact(var0, "в мешке пусто, только мои инструменты!", "вопрос", 8, (String)null, var2.method_33571());
         }

         return true;
      }
   }

   private static boolean handleEquipCommand(BoryaEntity var0, class_3222 var1, String[] var2) {
      BoryaChatCommands.ItemFilter var3 = detectItemFilter(var2);
      if (var3 == null) {
         return false;
      }

      AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
      if (var4.holdingVisualProp) {
         AddonBoryaState.stopOrder(var0);
         CoreBugFixHooks.stopActiveTasksSafely(var0);
      }

      class_1799 var5 = var4.holdingVisualProp ? class_1799.field_8037 : var0.method_6047();
      if (!var5.method_7960() && var3.pred.test(var5)) {
         AddonSpeech.speakExact(var0, "я и так держу " + var3.ruAcc + " в лапах!", "спокойно", 9, (String)null, var1.method_33571());
         return true;
      }

      class_1263 var6 = var0.bag();
      boolean var7 = false;

      for (int var8 = 0; var8 < var6.method_5439(); var8++) {
         class_1799 var9 = var6.method_5438(var8);
         if (!var9.method_7960() && var3.pred.test(var9)) {
            if (CoreBugFixHooks.canBoryaUseToolOrWeapon(var9)) {
               class_1799 var10 = var5.method_7972();
               var4.holdingVisualProp = false;
               var0.method_6122(class_1268.field_5808, var9.method_7972());
               var6.method_5447(var8, class_1799.field_8037);
               if (!var10.method_7960()) {
                  AddonBoryaState.stowOrDrop(var0, var10);
               }

               var6.method_5431();
               AddonSpeech.speakExact(var0, "достал " + var3.ruAcc + "! готов!", "радость", 9, (String)null, var1.method_33571());
               return true;
            }

            var7 = true;
         }
      }

      if (var7) {
         AddonSpeech.speakExact(
            var0,
            "у меня есть такой предмет в мешке, но я им ещё не умею пользоваться — прокачай навык в дереве (K)!",
            "вопрос",
            8,
            (String)null,
            var1.method_33571()
         );
         return true;
      } else {
         AddonSpeech.speakExact(var0, "в мешке нет " + var3.ruGen + "!", "вопрос", 8, (String)null, var1.method_33571());
         return true;
      }
   }

   private static boolean handleEatCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      double var3 = var0.meters().value("сытость");
      if (var3 >= 9.0 && var0.method_6032() >= var0.method_6063() - 0.5F) {
         AddonSpeech.speakExact(var0, "спасибо за заботу, но я и так сыт и полон сил!", "радость", 4, (String)null, var2.method_33571());
         return true;
      }

      if (!CoreBugFixHooks.isAnimatedEating(var0) && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         class_1263 var5 = var0.bag();
         int var6 = -1;
         if (var5 != null) {
            for (int var7 = 0; var7 < var5.method_5439(); var7++) {
               class_1799 var8 = var5.method_5438(var7);
               if (!var8.method_7960() && BoryaCookingHelper.isReadyToEatFood(var8)) {
                  var6 = var7;
                  break;
               }
            }

            if (var6 < 0) {
               for (int var9 = 0; var9 < var5.method_5439(); var9++) {
                  class_1799 var10 = var5.method_5438(var9);
                  if (!var10.method_7960() && FriendshipPerks.isSafeGiftFood(var10)) {
                     var6 = var9;
                     break;
                  }
               }
            }
         }

         if (var6 >= 0) {
            CoreBugFixHooks.startAnimatedEat(var0, var1, var6, false, "ням-ням! вкусно, спасибо что напомнил!", var2.method_33571());
         } else {
            AddonSpeech.speakExact(var0, "с радостью бы перекусил, но еды в мешке нет!", "ворчит", 12, (String)null, var2.method_33571());
         }

         return true;
      } else {
         AddonSpeech.speakExact(var0, "я уже жую, секундочку!", "радость", 4, (String)null, var2.method_33571());
         return true;
      }
   }

   private static boolean startSoloMineTrip(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (!class_1937.field_25179.equals(var1.method_27983())) {
         AddonSpeech.speakExact(var0, "в этом измерении обычную шахту не выкопать — давай в обычном мире!", "вопрос", 8, (String)null, var2.method_33571());
         return true;
      }

      if (!OpenSkills.шахта()) {
         String var7 = var3 != null
            ? "рядом на поверхности нет " + var3 + ", а в шахту я ещё боюсь — открой навык Шахта во вкладке Боря (K)!"
            : "я ещё боюсь шахт! открой навык Шахта во вкладке Боря (K)";
         AddonSpeech.speakExact(var0, var7, "испуг", 16, (String)null, var2.method_33571());
         return true;
      }

      if (!MineProgress.взят("сам")) {
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         BoryaFollowHelper.onClearedStayMode(var0);
         var0.flip("ходить за мной", true);
         BoryaFollowHelper.onFollowStarted(var0);
         AddonSpeech.speakExact(
            var0,
            "один в шахту я ещё не умею (нужен навык «Сам ходит в шахту» в K), но пошли вместе — иду за тобой!",
            "радость",
            9,
            (String)null,
            var2.method_33571()
         );
         return true;
      }

      if (!var0.естьКирка()) {
         AddonSpeech.speakExact(var0, "у меня сейчас нет кирки! дай кирку и я сразу сгоняю в шахту!", "вопрос", 8, (String)null, var2.method_33571());
         return true;
      }

      if (var0.свояШахта() != null && var0.свояШахта().вПоходе()) {
         AddonSpeech.speakExact(var0, "я уже в походе за рудой в шахте! скоро вернусь с добычей!", "радость", 9, (String)null, var2.method_33571());
         return true;
      }

      if (var0.method_6032() <= var0.method_6063() / 2.0F) {
         AddonSpeech.speakExact(var0, "я сейчас ранен, в шахту опасно! дай перекусить и подлечиться!", "грусть", 14, (String)null, var2.method_33571());
         return true;
      }

      if (!Tiredness.устал(var0) && !Tiredness.отдыхает(var0)) {
         if (var0.meters().value("сытость") < 3.0 && !BoryaCookingHelper.hasReadyFoodInBag(var0)) {
            AddonSpeech.speakExact(
               var0, "я голодный и еды с собой нет — дай перекусить, и сразу пойду в шахту!", "вопрос", 8, (String)null, var2.method_33571()
            );
            return true;
         }

         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         BoryaFollowHelper.onSentHome(var0);
         BoryaFollowHelper.onClearedStayMode(var0);
         if (var0.method_5765()) {
            var0.method_5848();
         }

         if (var0.шахта() instanceof MineLockAccessor var5
            && (var1.method_8311(var0.method_24515().method_10084()) || var0.method_23318() >= var1.method_8615() - 10)) {
            var5.boryaaddon$clearStuckMineLock();
         }

         if (var0.свояШахта() != null && var0.свояШахта().поход() != null && !var0.свояШахта().вПоходе()) {
            var0.свояШахта().кончить(false);
         }

         CoreBugFixHooks.stopActiveTasksSafely(var0);
         var0.flip("ходить за мной", false);
         if (Wood.дождь(var1, var0)) {
            if (var0.свояШахта() != null) {
               var0.свояШахта().послеДождя(var2.method_5667(), var1.method_8510());
            }

            AddonSpeech.speakExact(
               var0, "сейчас дождь льёт — подожду под крышей и сразу пойду в шахту, как закончится!", "спокойно", 4, (String)null, var2.method_33571()
            );
            return true;
         } else {
            BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
            Wheel.вШахтуПойти(var0, var2.method_5667(), var1.method_8510());
            boolean var8 = var0.свояШахта() != null && var0.свояШахта().поход() != null;
            if (var8) {
               BoryaSmartMineHelper.watchSoloMineStart(var0, var1, var2, var3);
            }

            if (!var8) {
               List var6 = TargetedMineLogic.findSafeResourceBlocks(
                  var1,
                  var0,
                  var0.method_24515(),
                  24,
                  var0x -> var0x.method_26164(class_3481.field_29193)
                     || var0x.method_26164(class_3481.field_28988)
                     || var0x.method_26164(class_3481.field_29195)
                     || var0x.method_26164(class_3481.field_23062)
                     || var0x.method_26164(class_3481.field_28989)
                     || var0x.method_26164(class_3481.field_28990)
                     || var0x.method_26164(class_3481.field_28991)
                     || var0x.method_26164(class_3481.field_29194),
                  12,
                  false
               );
               if (var6.isEmpty()) {
                  var6 = TargetedMineLogic.findSafeResourceBlocks(
                     var1,
                     var0,
                     var0.method_24515(),
                     16,
                     var0x -> var0x.method_27852(class_2246.field_10340) || var0x.method_27852(class_2246.field_28888),
                     8,
                     false
                  );
               }

               if (!var6.isEmpty()) {
                  startTargetMine(var0, var6, var3 != null ? var3 : "руду в шахте", var2, true);
                  return true;
               }
            }

            String var9 = var3 != null
               ? "рядом " + var3 + " не видно, но я сгоняю в шахту и накопаю! кирка наготове!"
               : "понял, сбегаю в шахту за рудой! кирка наготове, скоро вернусь с добычей!";
            AddonSpeech.speakExact(var0, var9, "радость", 9, (String)null, var2.method_33571());
            return true;
         }
      } else {
         AddonSpeech.speakExact(
            var0, "я сейчас слишком устал, дай немного передохнуть или поспать — и сразу схожу в шахту!", "грусть", 14, (String)null, var2.method_33571()
         );
         return true;
      }
   }

   private static boolean handleTargetedMineCommand(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      boolean var5 = var3.contains("себе") || var3.contains("в мешок");
      boolean var6 = !var5;
      int var7 = parseRequestedCount(var4);
      if (var3.contains("над собой") || var3.contains("потолок") || var3.contains("сверху")) {
         class_2338 var27 = var0.method_24515().method_10086(2);
         if (var1.method_8320(var27).method_26215()) {
            var27 = var2.method_24515().method_10086(2);
         }

         if (var1.method_8320(var27).method_26215() || !(var1.method_8320(var27).method_26214(var1, var27) >= 0.0F)) {
            AddonSpeech.speakExact(var0, "над головой пусто, ломать нечего!", "вопрос", 8, (String)null, var2.method_33571());
            return true;
         } else if (TargetedMineLogic.isProtectedHouseBlock(var1, var0, var27, true)) {
            AddonSpeech.speakExact(var0, "не буду ломать наш дом или крышу!", "ворчит", 13, (String)null, var2.method_33571());
            return true;
         } else {
            startTargetMine(var0, List.of(var27.method_10062()), "блок сверху", var2, var6);
            return true;
         }
      } else if (!var3.contains("под собой") && !var3.contains("снизу") && !var3.contains("копай вниз")) {
         String var26 = null;
         Predicate var9 = null;
         boolean var10 = false;
         if (containsStem(var4, "угля", "углём", "углем", "угол")) {
            var26 = "уголь";
            var9 = var0x -> var0x.method_26164(class_3481.field_29193);
         } else if (containsStem(var4, "желез")) {
            var26 = "железо";
            var9 = var0x -> var0x.method_26164(class_3481.field_28988);
         } else if (containsStem(var4, "медь", "меди", "медью", "медн")) {
            var26 = "медь";
            var9 = var0x -> var0x.method_26164(class_3481.field_29195);
         } else if (containsStem(var4, "золот")) {
            var26 = "золото";
            var9 = var0x -> var0x.method_26164(class_3481.field_23062);
         } else if (containsStem(var4, "алмаз")) {
            var26 = "алмазы";
            var9 = var0x -> var0x.method_26164(class_3481.field_28989);
         } else if (containsStem(var4, "изумруд")) {
            var26 = "изумруды";
            var9 = var0x -> var0x.method_26164(class_3481.field_29194);
         } else if (!containsStem(var4, "редстоун") && !var3.contains("красную руду") && !var3.contains("красной руды") && !var3.contains("красная руда")) {
            if (containsStem(var4, "лазурит")) {
               var26 = "лазурит";
               var9 = var0x -> var0x.method_26164(class_3481.field_28991);
            } else if (containsStem(var4, "кварц")) {
               var26 = "кварц";
               var9 = var0x -> var0x.method_27852(class_2246.field_10213);
            } else if (containsStem(var4, "обломк", "незерит")) {
               var26 = "древние обломки";
               var9 = var0x -> var0x.method_27852(class_2246.field_22109);
            } else if (containsStem(var4, "обсидиан")) {
               var26 = "обсидиан";
               var9 = var0x -> var0x.method_27852(class_2246.field_10540);
            } else if (containsStem(var4, "дерев", "брев", "дров", "дуб", "берез", "елк", "елов", "сосн", "акац", "вишн", "ствол", "леса", "лесу")) {
               var26 = "дерево";
               var9 = var0x -> var0x.method_26164(class_3481.field_15475);
               var10 = true;
            } else if (containsStem(var4, "камен", "камн", "булыж", "сланец")) {
               var26 = "камень";
               var9 = var0x -> var0x.method_27852(class_2246.field_10340)
                  || var0x.method_27852(class_2246.field_10445)
                  || var0x.method_27852(class_2246.field_28888)
                  || var0x.method_27852(class_2246.field_29031);
            } else if (containsStem(var4, "песк", "песок", "песоч", "sand")) {
               var26 = "песок";
               var9 = var0x -> var0x.method_27852(class_2246.field_10102) || var0x.method_27852(class_2246.field_10534);
            } else if (containsStem(var4, "грави", "gravel")) {
               var26 = "гравий";
               var9 = var0x -> var0x.method_27852(class_2246.field_10255);
            } else if (containsStem(var4, "глин", "clay")) {
               var26 = "глину";
               var9 = var0x -> var0x.method_27852(class_2246.field_10460);
            } else if (containsStem(var4, "снег", "снеж", "snow")) {
               var26 = "снег";
               var9 = var0x -> var0x.method_27852(class_2246.field_10491) || var0x.method_27852(class_2246.field_10477);
            } else if (containsStem(var4, "земл", "дерн", "dirt")) {
               var26 = "землю";
               var9 = var0x -> var0x.method_27852(class_2246.field_10566)
                  || var0x.method_27852(class_2246.field_10219)
                  || var0x.method_27852(class_2246.field_10253);
            } else if (containsStem(var4, "руда", "руду", "руды", "рудой", "руде")) {
               var26 = "руду";
               var9 = TargetedMineLogic::isAnyOre;
            }
         } else {
            var26 = "редстоун";
            var9 = var0x -> var0x.method_26164(class_3481.field_28990);
         }

         boolean var11 = var3.contains("это")
            || var3.contains("этот")
            || var3.contains("эту")
            || var3.contains("вот")
            || var3.contains("блок")
            || var3.contains("тут")
            || var3.contains("сюда");
         class_2338 var12 = null;
         class_239 var13 = var2.method_5745(16.0, 0.0F, false);
         if (var13 instanceof class_3965 var14 && var13.method_17783() == class_240.field_1332) {
            class_2338 var15 = var14.method_17777();
            class_2680 var16 = var1.method_8320(var15);
            if (!var16.method_26215() && var16.method_26214(var1, var15) >= 0.0F) {
               var12 = var15.method_10062();
            }
         }

         boolean var28 = var3.contains("шахт") || var3.contains("пещер");
         if (var9 != null || var11) {
            new ArrayList();
            List var29;
            if (var9 == null) {
               if (var12 == null) {
                  AddonSpeech.speakExact(var0, "наведи прицел на блок, который нужно сломать!", "вопрос", 8, (String)null, var2.method_33571());
                  return true;
               }

               if (TargetedMineLogic.isProtectedHouseBlock(var1, var0, var12, true)) {
                  AddonSpeech.speakExact(var0, "не буду ломать наш дом, печки или сундуки! это же наши вещи!", "ворчит", 13, "SHOCK_BACK", var2.method_33571());
                  return true;
               }

               class_2680 var30 = var1.method_8320(var12);
               if (TargetedMineLogic.isAnyOre(var30)) {
                  if (!CoreBugFixHooks.canBoryaMineOre()) {
                     String var33 = !OpenSkills.шахта()
                        ? "я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                        : "я ещё не научился работать киркой — сходим вместе в шахту!";
                     AddonSpeech.speakExact(var0, var33, "вопрос", 8, (String)null, var2.method_33571());
                     return true;
                  }

                  int var17 = var7 > 0 ? var7 : 14;
                  var29 = TargetedMineLogic.expandSafeVein(
                     var1,
                     var12,
                     var3x -> var1.method_8320(var3x).method_27852(var30.method_26204()) && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var3x, false),
                     var17
                  );
                  var26 = "указанную руду";
               } else if (TargetedMineLogic.isNaturalTreeLog(var1, var0, var12)) {
                  int var34 = var7 > 0 ? var7 : 12;
                  var29 = TargetedMineLogic.expandSafeVein(var1, var12, var2x -> TargetedMineLogic.isNaturalTreeLog(var1, var0, var2x), var34);
                  var26 = "указанное дерево";
               } else {
                  var29 = List.of(var12);
                  var26 = "указанный блок";
               }
            } else {
               boolean var31 = "уголь".equals(var26)
                  || "железо".equals(var26)
                  || "медь".equals(var26)
                  || "золото".equals(var26)
                  || "алмазы".equals(var26)
                  || "изумруды".equals(var26)
                  || "редстоун".equals(var26)
                  || "лазурит".equals(var26)
                  || "кварц".equals(var26)
                  || "древние обломки".equals(var26)
                  || "руду".equals(var26);
               if (var31 && !CoreBugFixHooks.canBoryaMineOre()) {
                  String var37 = !OpenSkills.шахта()
                     ? "я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                     : "я ещё не научился работать киркой — сходим вместе в шахту!";
                  AddonSpeech.speakExact(var0, var37, "вопрос", 8, (String)null, var2.method_33571());
                  return true;
               }

               boolean var19 = "камень".equals(var26)
                  || "песок".equals(var26)
                  || "гравий".equals(var26)
                  || "глину".equals(var26)
                  || "снег".equals(var26)
                  || "землю".equals(var26);
               int var35 = var7 > 0 ? var7 : (var10 ? 12 : (var19 ? 12 : 14));
               boolean var18;
               if (var12 != null
                  && var9.test(var1.method_8320(var12))
                  && (var10 ? TargetedMineLogic.isNaturalTreeLog(var1, var0, var12) : !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var12, false))) {
                  var18 = true;
               } else {
                  var18 = false;
               }

               var19 = var18;
               Predicate var20 = var9;
               if (var19) {
                  Predicate var21 = var10
                     ? var2x -> TargetedMineLogic.isNaturalTreeLog(var1, var0, var2x)
                     : var3x -> var20.test(var1.method_8320(var3x)) && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var3x, false);
                  var29 = TargetedMineLogic.expandSafeVein(var1, var12, var21, var35);
                  if (var29.size() < var35) {
                     List var22 = TargetedMineLogic.findSafeResourceBlocks(var1, var0, var12, var10 ? 32 : 20, var9, var35, var10);
                     LinkedHashSet var23 = new LinkedHashSet(var29);

                     for (class_2338 var25 : var22) {
                        if (var23.size() >= var35) {
                           break;
                        }

                        var23.add(var25);
                     }

                     var29 = new ArrayList(var23);
                  }
               } else {
                  int var39 = !var10
                        && !"песок".equals(var26)
                        && !"гравий".equals(var26)
                        && !"глину".equals(var26)
                        && !"снег".equals(var26)
                        && !"землю".equals(var26)
                     ? 28
                     : 36;
                  var29 = TargetedMineLogic.findSafeResourceBlocks(var1, var0, var2.method_24515(), var39, var9, var35, var10);
                  if (var29.isEmpty()) {
                     var29 = TargetedMineLogic.findSafeResourceBlocks(var1, var0, var0.method_24515(), var39, var9, var35, var10);
                  }
               }
            }

            if (!var29.isEmpty()) {
               startTargetMine(var0, var29, var26, var2, var6);
               return true;
            } else {
               boolean var32 = !var10
                  && (
                     var28
                        || "уголь".equals(var26)
                        || "железо".equals(var26)
                        || "медь".equals(var26)
                        || "золото".equals(var26)
                        || "алмазы".equals(var26)
                        || "изумруды".equals(var26)
                        || "редстоун".equals(var26)
                        || "лазурит".equals(var26)
                        || "руду".equals(var26)
                        || "камень".equals(var26)
                  );
               if (!var32 || !var28 && !OpenSkills.шахта()) {
                  String var36 = var10
                     ? "не вижу рядом живых деревьев поблизости, дом ломать не стану! выйдем на улицу или покажи дерево"
                     : "не вижу рядом " + (var26 != null ? var26 : "этот блок") + "! покажи поближе";
                  AddonSpeech.speakExact(var0, var36, "вопрос", 8, (String)null, var2.method_33571());
                  return true;
               } else {
                  return startSoloMineTrip(var0, var1, var2, var26);
               }
            }
         } else {
            if (var28) {
               return startSoloMineTrip(var0, var1, var2, null);
            }

            AddonSpeech.speakExact(
               var0,
               "не понял что именно добыть! скажи например: дерево, брёвна, уголь, железо, камень, или наведи прицел и скажи «сломай этот блок»!",
               "вопрос",
               8,
               (String)null,
               var2.method_33571()
            );
            return true;
         }
      } else {
         class_2338 var8 = var0.method_24515().method_10074();
         if (var1.method_8320(var8).method_26215() || !(var1.method_8320(var8).method_26214(var1, var8) >= 0.0F)) {
            AddonSpeech.speakExact(var0, "под ногами и так ничего ломать нельзя!", "вопрос", 8, (String)null, var2.method_33571());
            return true;
         } else if (TargetedMineLogic.isProtectedHouseBlock(var1, var0, var8, true)) {
            AddonSpeech.speakExact(var0, "не буду ломать пол в нашем доме!", "ворчит", 13, (String)null, var2.method_33571());
            return true;
         } else {
            startTargetMine(var0, List.of(var8.method_10062()), "блок под собой", var2, var6);
            return true;
         }
      }
   }

   private static int parseRequestedCount(String[] var0) {
      for (String var4 : var0) {
         if (!var4.isEmpty() && var4.length() <= 3) {
            boolean var5 = true;

            for (int var6 = 0; var6 < var4.length(); var6++) {
               if (!Character.isDigit(var4.charAt(var6))) {
                  var5 = false;
                  break;
               }
            }

            if (var5) {
               try {
                  int var8 = Integer.parseInt(var4);
                  if (var8 >= 1) {
                     return Math.min(var8, 32);
                  }
               } catch (NumberFormatException var7) {
               }
            }
         }
      }

      return -1;
   }

   private static String pick(String... var0) {
      return var0[CMD_RNG.nextInt(var0.length)];
   }

   private static void speakCommandReply(BoryaEntity var0, class_3218 var1, String var2, String var3, String var4, int var5, class_243 var6) {
      if (var0 != null && var2 != null) {
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, var5 > 0 ? var5 : 9, 2.5F);
         AddonSpeech.speakExact(var0, var2, var4, var5, (String)null, var6);

         try {
            AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
            if (var7 != null) {
               var7.pendingReactType = null;
               var7.pendingReactTarget = null;
            }
         } catch (Throwable var9) {
         }

         try {
            if (var0.bubble() != null && !var0.bubble().говорит()) {
               String var10 = var3 != null ? var3 : "Хмф, ладно! " + var2;
               var0.bubble().сказать(var10, "ворчит");
               BoryaReactionAnimHelper.playEyeTrickSilent(var0, 14, 2.8F);
            }
         } catch (Throwable var8) {
         }
      }
   }

   private static void startTargetMine(BoryaEntity var0, List<class_2338> var1, String var2, class_3222 var3, boolean var4) {
      boolean var5 = BoryaFollowHelper.isFollowingPlayer(var0);

      try {
         if (var0.дрова() != null) {
            var0.дрова(null);
         }

         if (var0.найдиЕды() != null) {
            var0.найдиЕды(null, 0L, false);
         }
      } catch (Throwable var13) {
      }

      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
      CoreBugFixHooks.stopActiveTasksSafely(var0);
      var0.flip("ходить за мной", false);
      BoryaFollowHelper.onSentHome(var0);
      BoryaFollowHelper.onClearedStayMode(var0);
      TargetedMineLogic.rememberFollowBeforeMine(var0, var5);
      AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
      if (!var6.targetedMineCollected.isEmpty()) {
         for (class_1799 var8 : var6.targetedMineCollected) {
            if (var8 != null && !var8.method_7960()) {
               AddonBoryaState.stowOrDrop(var0, var8.method_7972());
            }
         }

         var6.targetedMineCollected.clear();
      }

      var6.targetedMineQueue.clear();
      var6.targetedMineQueue.addAll(var1);
      var6.targetedMineLabel = var2;
      var6.targetedMineDeliverTo = var4 ? var3.method_5667() : null;
      AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, Math.max(3200L, var1.size() * 220L));
      String var14 = var4 ? " и сразу принесу тебе!" : "!";
      String var9;
      String var15;
      if ("дерево".equals(var2) || "указанное дерево".equals(var2)) {
         var15 = pick(
            "Понял, бегу рубить дерево" + var14,
            "Уже иду за дровами! Сейчас нарублю свежих бревен" + var14,
            "Окей, топор наготове, пошел добывать дерево" + var14,
            "Хорошо! Сейчас быстренько напилю дерева" + var14,
            "Принято! Деревья рядом, уже бегу рубить" + var14,
            "Без проблем, сейчас добуду нам хорошей древесины" + var14
         );
         var9 = pick(
            "Хмф, ладно, нарублю тебе дерева, но я еще немного дуюсь!",
            "Иду-иду за деревом! Только больше не обижай меня!",
            "Ладно, схожу за дровами, но потом с тебя рыбка!"
         );
      } else if ("камень".equals(var2)) {
         var15 = pick(
            "Понял, пошел добывать камень" + var14,
            "Кирка при мне, сейчас накопаю камня" + var14,
            "Уже бегу! Надобуду нам булыжника" + var14,
            "Принято! Сейчас настучу камня" + var14
         );
         var9 = "Хмф, ладно, накопаю тебе камня, хоть я и ворчу!";
      } else if (!"алмазы".equals(var2)
         && !"изумруды".equals(var2)
         && !"золото".equals(var2)
         && !"железо".equals(var2)
         && !"уголь".equals(var2)
         && !"руду".equals(var2)
         && !"указанную руду".equals(var2)) {
         var15 = pick(
            "Понял, иду добывать " + var2 + var14,
            "Хорошо, уже бегу копать " + var2 + var14,
            "Принято! Сейчас разберусь с " + var2 + var14,
            "Сделаю! Уже бегу за " + var2 + var14
         );
         var9 = "Ладно, схожу за " + var2 + ", только не зли кота больше!";
      } else {
         var15 = pick(
            "Ооо, иду добывать " + var2 + var14,
            "Уже бегу за добычей! Сейчас выкопаю " + var2 + var14,
            "Кирку в лапы и вперед за " + var2 + var14,
            "Принято! Мигом добуду " + var2 + var14
         );
         var9 = "Ладно, выкопаю " + var2 + ", я ж все равно твой друг!";
      }

      class_3218 var10 = var0.method_37908() instanceof class_3218 var11 ? var11 : null;
      speakCommandReply(var0, var10, var15, var9, "радость", 9, class_243.method_24953((class_2382)var1.get(0)));
   }

   private static BoryaChatCommands.ItemFilter detectItemFilter(String[] var0) {
      if (BoryaTaczCompatHelper.isTaczLoaded()
         && containsStem(var0, "пушк", "автомат", "пистолет", "винтовк", "дробовик", "снайперк", "ствол", "ружь", "калаш", "глок", "tacz")) {
         return new BoryaChatCommands.ItemFilter("gun", "пушку", "пушки", BoryaTaczCompatHelper::isGun);
      } else if (BoryaTaczCompatHelper.isTaczLoaded() && containsStem(var0, "патрон", "боеприп")) {
         return new BoryaChatCommands.ItemFilter("ammo", "патроны", "патронов", BoryaTaczCompatHelper::isAmmoItem);
      } else if (containsStem(var0, "удочк")) {
         return new BoryaChatCommands.ItemFilter("rod", "удочку", "удочки", var0x -> var0x.method_7909() instanceof class_1787);
      } else if (containsStem(var0, "кирк")) {
         return new BoryaChatCommands.ItemFilter("pick", "кирку", "кирки", var0x -> var0x.method_7909() instanceof class_1810);
      } else if (containsStem(var0, "меч")) {
         return new BoryaChatCommands.ItemFilter("sword", "меч", "меча", var0x -> var0x.method_7909() instanceof class_1829);
      } else if (containsStem(var0, "топор")) {
         return new BoryaChatCommands.ItemFilter("axe", "топор", "топора", var0x -> var0x.method_7909() instanceof class_1743);
      } else if (containsStem(var0, "лопат")) {
         return new BoryaChatCommands.ItemFilter("shovel", "лопату", "лопаты", var0x -> var0x.method_7909() instanceof class_1821);
      } else if (containsStem(var0, "мотыг")) {
         return new BoryaChatCommands.ItemFilter("hoe", "мотыгу", "мотыги", var0x -> var0x.method_7909() instanceof class_1794);
      } else if (containsStem(var0, "ножниц")) {
         return new BoryaChatCommands.ItemFilter("shears", "ножницы", "ножниц", var0x -> var0x.method_7909() instanceof class_1820);
      } else if (containsStem(var0, "лук")) {
         return new BoryaChatCommands.ItemFilter("bow", "лук", "лука", var0x -> var0x.method_7909() instanceof class_1753);
      } else if (containsStem(var0, "щит")) {
         return new BoryaChatCommands.ItemFilter("shield", "щит", "щита", var0x -> var0x.method_7909() instanceof class_1819);
      } else if (containsStem(var0, "факел")) {
         return new BoryaChatCommands.ItemFilter("torch", "факелы", "факелов", var0x -> var0x.method_31574(class_1802.field_8810));
      } else if (containsStem(var0, "стрел")) {
         return new BoryaChatCommands.ItemFilter("arrow", "стрелы", "стрел", var0x -> var0x.method_31573(class_3489.field_18317));
      } else if (containsStem(var0, "рыба", "рыбу", "рыбы", "рыбк", "улов", "лосос", "треск")) {
         return new BoryaChatCommands.ItemFilter(
            "fish",
            "рыбу",
            "рыбы",
            var0x -> var0x.method_31574(class_1802.field_8429)
               || var0x.method_31574(class_1802.field_8373)
               || var0x.method_31574(class_1802.field_8209)
               || var0x.method_31574(class_1802.field_8509)
               || var0x.method_31574(class_1802.field_8846)
               || var0x.method_31574(class_1802.field_8323)
         );
      } else if (containsStem(var0, "угля", "углём", "углем", "угол")) {
         return new BoryaChatCommands.ItemFilter(
            "coal", "уголь", "угля", var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665)
         );
      } else if (containsStem(var0, "желез")) {
         return new BoryaChatCommands.ItemFilter(
            "iron", "железо", "железа", var0x -> var0x.method_31574(class_1802.field_33400) || var0x.method_31574(class_1802.field_8620)
         );
      } else if (containsStem(var0, "золот")) {
         return new BoryaChatCommands.ItemFilter(
            "gold", "золото", "золота", var0x -> var0x.method_31574(class_1802.field_33402) || var0x.method_31574(class_1802.field_8695)
         );
      } else if (containsStem(var0, "медь", "меди", "медью", "медн")) {
         return new BoryaChatCommands.ItemFilter(
            "copper", "медь", "меди", var0x -> var0x.method_31574(class_1802.field_33401) || var0x.method_31574(class_1802.field_27022)
         );
      } else if (containsStem(var0, "алмаз")) {
         return new BoryaChatCommands.ItemFilter("diamond", "алмазы", "алмазов", var0x -> var0x.method_31574(class_1802.field_8477));
      } else if (containsStem(var0, "изумруд")) {
         return new BoryaChatCommands.ItemFilter("emerald", "изумруды", "изумрудов", var0x -> var0x.method_31574(class_1802.field_8687));
      } else if (containsStem(var0, "редстоун")) {
         return new BoryaChatCommands.ItemFilter("redstone", "редстоун", "редстоуна", var0x -> var0x.method_31574(class_1802.field_8725));
      } else if (containsStem(var0, "лазурит")) {
         return new BoryaChatCommands.ItemFilter("lapis", "лазурит", "лазурита", var0x -> var0x.method_31574(class_1802.field_8759));
      } else if (containsStem(var0, "руда", "руду", "руды", "рудой", "руде")) {
         return new BoryaChatCommands.ItemFilter(
            "ore",
            "руду",
            "руды",
            var0x -> var0x.method_31574(class_1802.field_8713)
               || var0x.method_31574(class_1802.field_33400)
               || var0x.method_31574(class_1802.field_8620)
               || var0x.method_31574(class_1802.field_33402)
               || var0x.method_31574(class_1802.field_8695)
               || var0x.method_31574(class_1802.field_33401)
               || var0x.method_31574(class_1802.field_8477)
               || var0x.method_31574(class_1802.field_8687)
               || var0x.method_31574(class_1802.field_8725)
               || var0x.method_31574(class_1802.field_8759)
               || var0x.method_31574(class_1802.field_8155)
               || var0x.method_31574(class_1802.field_22019)
         );
      } else if (containsStem(var0, "дерев", "доск", "брев", "палк", "дров")) {
         return new BoryaChatCommands.ItemFilter(
            "wood",
            "дерево",
            "дерева",
            var0x -> var0x.method_31573(class_3489.field_15539) || var0x.method_31573(class_3489.field_15537) || var0x.method_31574(class_1802.field_8600)
         );
      } else if (containsStem(var0, "камн", "камен", "булыж", "блок")) {
         return new BoryaChatCommands.ItemFilter(
            "stone",
            "камень и блоки",
            "камня",
            var0x -> var0x.method_31574(class_1802.field_20412)
               || var0x.method_31574(class_1802.field_29025)
               || var0x.method_31574(class_1802.field_20391)
               || var0x.method_31574(class_1802.field_8831)
               || var0x.method_31574(class_1802.field_8110)
         );
      } else if (containsStem(var0, "хлам", "мусор")) {
         return new BoryaChatCommands.ItemFilter(
            "junk",
            "хлам",
            "хлама",
            var0x -> var0x.method_31574(class_1802.field_20412)
               || var0x.method_31574(class_1802.field_29025)
               || var0x.method_31574(class_1802.field_8831)
               || var0x.method_31574(class_1802.field_8110)
               || var0x.method_31574(class_1802.field_8511)
               || var0x.method_31574(class_1802.field_20407)
               || var0x.method_31574(class_1802.field_20401)
               || var0x.method_31574(class_1802.field_20394)
         );
      } else {
         return containsStem(var0, "еда", "еду", "еды", "едой", "поест", "перекус", "хлеб", "мясо", "мяса", "мясом", "яблок", "морков", "картош")
            ? new BoryaChatCommands.ItemFilter(
               "food",
               "еду",
               "еды",
               var0x -> var0x.method_57826(class_9334.field_50075) && !var0x.method_31574(class_1802.field_8511) && !var0x.method_31574(class_1802.field_8680)
            )
            : null;
      }
   }

   private static class_1799 takeFromBag(class_1263 var0, Predicate<class_1799> var1, int var2) {
      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var1.test(var4)) {
            class_1799 var5 = var4.method_7971(Math.min(var2, var4.method_7947()));
            if (var4.method_7960()) {
               var0.method_5447(var3, class_1799.field_8037);
            }

            var0.method_5431();
            return var5;
         }
      }

      return class_1799.field_8037;
   }

   private static int tossAllMatching(class_3218 var0, BoryaEntity var1, class_3222 var2, Predicate<class_1799> var3) {
      return tossAllMatching(var0, var1, var2, var3, false);
   }

   private static int tossAllMatching(class_3218 var0, BoryaEntity var1, class_3222 var2, Predicate<class_1799> var3, boolean var4) {
      int var5 = 0;
      class_1263 var6 = var1.bag();
      int var7 = var4 ? AddonBoryaState.mainBagLimit(var6) : var6.method_5439();

      for (int var8 = 0; var8 < var7; var8++) {
         class_1799 var9 = var6.method_5438(var8);
         if (!var9.method_7960() && var3.test(var9)) {
            var5 += var9.method_7947();
            tossToPlayer(var0, var1, var2, var9.method_7972());
            var6.method_5447(var8, class_1799.field_8037);
            var6.method_5431();
         }
      }

      return var5;
   }

   public static void tossToPlayer(class_3218 var0, BoryaEntity var1, class_3222 var2, class_1799 var3) {
      var1.method_6104(class_1268.field_5808);
      class_1542 var4 = new class_1542(var0, var1.method_23317(), var1.method_23320() - 0.15, var1.method_23321(), var3);
      class_243 var5 = var2.method_19538().method_1031(0.0, 0.7, 0.0).method_1020(var1.method_33571());
      class_243 var6 = var5.method_1027() > 1.0E-4 ? var5.method_1029() : new class_243(0.0, 0.2, 0.0);
      var4.method_18800(var6.field_1352 * 0.34, Math.max(0.16, var6.field_1351 * 0.34), var6.field_1350 * 0.34);
      var4.method_6982(8);
      var0.method_8649(var4);
      var0.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.55F, 1.1F);
   }

   private static boolean hasNegationWord(String var0, String[] var1) {
      if (!var0.contains("не надо") && !var0.contains("не нужно") && !var0.contains("не смей") && !var0.contains("нельзя")) {
         for (int var2 = 0; var2 < var1.length; var2++) {
            if (var1[var2].equals("не") && var2 + 1 < var1.length) {
               String var3 = var1[var2 + 1];
               if (!var3.startsWith("отстав") && !var3.startsWith("теря") && !var3.startsWith("бойс") && !var3.startsWith("груст")) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean startsWithGiveVerb(String[] var0) {
      for (String var4 : var0) {
         if (var4.equals("дай") || var4.equals("кинь") || var4.equals("брось") || var4.equals("подай")) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasAny(String var0, String[] var1, String[] var2, String[] var3) {
      if (var2 != null) {
         for (String var7 : var2) {
            if (var0.contains(var7)) {
               return true;
            }
         }
      }

      if (var3 != null) {
         for (String var15 : var1) {
            if (!var15.isEmpty()) {
               for (String var11 : var3) {
                  if (var11.length() <= 3) {
                     if (var15.equals(var11)) {
                        return true;
                     }
                  } else if (var15.startsWith(var11)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean containsStem(String[] var0, String... var1) {
      for (String var5 : var0) {
         for (String var9 : var1) {
            if (var9.length() <= 3) {
               if (var5.equals(var9)) {
                  return true;
               }
            } else if (var5.startsWith(var9)) {
               return true;
            }
         }
      }

      return false;
   }

   private record ItemFilter(String id, String ruAcc, String ruGen, Predicate<class_1799> pred) {
   }
}
