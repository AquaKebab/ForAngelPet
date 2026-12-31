package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1545;
import net.minecraft.class_1548;
import net.minecraft.class_1551;
import net.minecraft.class_1560;
import net.minecraft.class_1569;
import net.minecraft.class_1593;
import net.minecraft.class_1604;
import net.minecraft.class_1613;
import net.minecraft.class_1621;
import net.minecraft.class_1628;
import net.minecraft.class_1640;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;

public final class BoryaChatTriggers {
   private static final Map<UUID, Map<String, List<Integer>>> BAGS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> RPS_ACTIVE_UNTIL = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final BoryaChatTriggers.Reply[] DIRECT_NAME_REPLIES = new BoryaChatTriggers.Reply[]{
      new BoryaChatTriggers.Reply("че? тут я", "вопрос", 3, (String)null),
      new BoryaChatTriggers.Reply("а? звал?", "вопрос", 9, (String)null),
      new BoryaChatTriggers.Reply("ну? говори уже", "спокойно", 4, (String)null),
      new BoryaChatTriggers.Reply("да тут я, не теряй. чего хотел?", "спокойно", 9, (String)null),
      new BoryaChatTriggers.Reply("слушаю. только если ты что-то задумал, смотря сколько дашь рыбы", "радость", 4, (String)null),
      new BoryaChatTriggers.Reply("мяу? я прямо здесь", "радость", 4, (String)null),
      new BoryaChatTriggers.Reply("чего такое? только чур без купания в воде", "спокойно", 3, (String)null),
      new BoryaChatTriggers.Reply("да-да, я Боря. говори, я на связи", "спокойно", 9, (String)null)
   };
   private static final BoryaChatTriggers.Topic[] TOPICS = new BoryaChatTriggers.Topic[]{
      new BoryaChatTriggers.Topic(
         "greet_morning",
         new String[]{"доброе утро", "с добрым утром", "доброго утра", "доброе утречко"},
         new String[]{"утречк"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("доброе утро! выспался отлично, погнали!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("доброе утречко! надеюсь сегодня будет много приключений", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("привет! утро реально доброе, солнце светит!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("с добрым утром, друг! чем займёмся сегодня?", "вопрос", 9, (String)null),
            new BoryaChatTriggers.Reply("доброе! я уже потянулся и готов бежать!", "радость", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "greet_hi",
         new String[]{"добрый день", "добрый вечер", "привет боря", "боря привет", "здорово бро", "привет друг", "рад тебя видеть", "всем привет"},
         new String[]{"привет", "приветик", "здаров", "здравств", "даров", "салют", "хай", "хелло", "хелоу", "ку", "йо", "хаюшк", "трям"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("привет! рад тебя видеть, друг!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("привееет! куда сегодня пойдём?", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("здарова! я уже заждался, погнали!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("мяу, привет! отличное настроение сегодня!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("салют, напарник! готов к любым делам!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("привет привет! что на повестке дня?", "вопрос", 9, (String)null),
            new BoryaChatTriggers.Reply("хай! ты вовремя, мне одному скучно было", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("даров! лапу жму, пошли гулять!", "радость", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "farewell",
         new String[]{"спокойной ночи", "сладких снов", "до завтра", "до встречи", "я спать", "пока боря", "боря пока", "я пошел", "я пошла", "увидимся позже"},
         new String[]{"пока", "покед", "бай", "бб", "прощай", "спок"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("пока! не пропадай надолго, я буду ждать!", "спокойно", 12, (String)null),
            new BoryaChatTriggers.Reply("до встречи, друг! я тут присмотрю за домом", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("спокойной ночи! пусть тебе приснится гора алмазов!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("бывай! возвращайся скорее, одному скучно", "спокойно", 12, (String)null),
            new BoryaChatTriggers.Reply("пока пока! я пока вздремну на коврике", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("увидимся! я никуда не ухожу, буду тут ждать", "спокойно", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "praise_thanks",
         new String[]{
            "хороший кот",
            "хороший мальчик",
            "лучший друг",
            "ты лучший",
            "ты крутой",
            "ты молодец",
            "ты супер",
            "ты гений",
            "большое спасибо",
            "огромное спасибо",
            "так держать",
            "красава боря",
            "умница боря",
            "спасибо что ты есть"
         },
         new String[]{
            "спасиб",
            "спс",
            "благодар",
            "молодец",
            "молодц",
            "умниц",
            "красавч",
            "красав",
            "крутой",
            "имба",
            "гений",
            "легенд",
            "браво",
            "супер",
            "отличн",
            "шикарн",
            "классн",
            "топов"
         },
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("да не за что. рыбой потом отдашь", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("ну да, я молодец, знаю", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("ладно, признаю, приятно", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("(мурчит) я не мурчал! и пожалуйста", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("пустяки, для своего не жалко", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("хе-хе, обращайся. я всегда рядом", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "love_friend",
         new String[]{
            "люблю тебя",
            "я тебя люблю",
            "ты мой друг",
            "лучший напарник",
            "иди обниму",
            "дай обниму",
            "хочу погладить",
            "ты милый",
            "какой милый",
            "мы команда"
         },
         new String[]{"любл", "обожа", "обним", "поглад", "глаж", "дружищ", "братан", "бро", "напарн", "няш", "лапочк", "солныш", "кисун", "котей"},
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("мррр! ты мой самый лучший друг на всём сервере!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("ой как тепло на душе стало! и я тебя очень ценю!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("мурр, можешь погладить меня за ушком, я не против!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("мы с тобой не разлей вода! ну, без воды желательно", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("обнимашки! только осторожно, не помни мне усы!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("спасибо что ты рядом, с тобой этот мир в сто раз круче!", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "insult_tease",
         new String[]{"плохой кот", "тупой кот", "глупый кот", "ты дурак", "ты лох", "ты нуб", "иди отсюда", "не мешай", "закрой рот"},
         new String[]{
            "дурак",
            "дурач",
            "тупой",
            "тупиц",
            "глуп",
            "бесиш",
            "лох",
            "нуб",
            "балбес",
            "лентя",
            "блохаст",
            "жирн",
            "идиот",
            "криворук",
            "отстан",
            "заткн",
            "урод",
            "слабак",
            "трус"
         },
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("эй, обидно вообще то! я между прочим стараюсь!", "ворчит", 13, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("сам такой! вот обижусь и не поделюсь рыбой!", "ворчит", 13, (String)null),
            new BoryaChatTriggers.Reply("ну зачем так грубо? у котов тоже чувства есть!", "ворчит", 12, (String)null),
            new BoryaChatTriggers.Reply("хмф! запомню это! ну, минуты на три, потом прощу", "ворчит", 14, (String)null),
            new BoryaChatTriggers.Reply("эй! я не лентяй, я просто экономлю кошачью энергию!", "ворчит", 3, (String)null),
            new BoryaChatTriggers.Reply("ладно ладно, ворчи сколько хочешь, всё равно мы друзья", "спокойно", 13, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "apology",
         new String[]{"не обижайся", "прости меня", "извини меня", "я случайно", "я не хотел", "я не хотела", "давай мириться", "мир дружба"},
         new String[]{"прости", "извин", "сорри", "сори", "виноват", "случайн", "мири", "прощен"},
         true,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ладно, прощаю! на друзей долго злиться не умею", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("да всё нормально, бывает! забудь!", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("мир! но за моральный ущерб рыбка не помешает, шучу!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("не переживай, я уже и забыл про это!", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("хорошо, мир! только будь поаккуратнее, ладно?", "спокойно", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "cat_meow",
         new String[]{"кто ты", "ты кто", "как тебя зовут", "ты котик", "ты кот", "скажи мяу", "помурчи", "кис кис", "кс кс"},
         new String[]{"мяу", "мяв", "мур", "кис", "киса", "кошк", "кошач", "хвост", "усы", "лапк", "шерст"},
         false,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("мяу! я Боря, твой верный кот-напарник!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("муррр! слышишь как моторчик работает?", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("мяу-мяу! кто звал самого ловкого кота в округе?", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("кис-кис работает только если в руках рыбка! шучу, я и так пришёл", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("я не просто кот, я Боря! умею и в бой, и в шахту, и на рыбалку, и сундуки сортировать!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("усы, лапы и хвост вот мои документы!", "радость", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "food_fish",
         new String[]{"будешь рыбу", "держи рыбу", "вкусная еда", "пора есть", "хочу кушать", "приятного аппетита"},
         new String[]{
            "лосос",
            "треск",
            "карась",
            "селед",
            "вкусн",
            "стейк",
            "хлеб",
            "торт",
            "яблок",
            "молок",
            "сыр",
            "пирог",
            "арбуз",
            "ягод",
            "шашлык",
            "завтрак",
            "обед",
            "ужин",
            "перекус",
            "печень",
            "морков",
            "картош",
            "шоколад",
            "пицц",
            "пельмен",
            "блинчик"
         },
         false,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("рыбка?! где?! у меня аж уши зашевелились!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("ммм, вкуснотища! аж живот заурчал!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("от вкусного ужина я никогда не откажусь!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("поджаренный лосось на костре это лучшее что придумали в мире!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("приятного аппетита! если останется кусочек, я тут рядышком", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("молочка бы тёплого и свежей рыбки, ммм, мечта!", "радость", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "creeper_talk",
         new String[]{"крипер рядом", "осторожно крипер", "боюсь криперов", "не дай взорваться"},
         new String[]{"крипер", "взрыв", "взорв", "шипит", "шипен", "бабах", "порох", "динамит", "тнт", "tnt"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ГДЕ КРИПЕР?! не дам ему рвануть, мне штраф не нужен!", "злой", 11, (String)null),
            new BoryaChatTriggers.Reply("ненавижу криперов! шипят под ухом и всё взрывают!", "злой", 14, (String)null),
            new BoryaChatTriggers.Reply("увижу крипера сразу в космос его отправлю! обещаю!", "злой", 11, (String)null),
            new BoryaChatTriggers.Reply("только не взрыв! я начеку, ушки навострил!", "испуг", 15, (String)null),
            new BoryaChatTriggers.Reply("спокойно, если эта зелёная бочка подойдёт, я её откину!", "спокойно", 10, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "mobs_combat",
         new String[]{"много монстров", "мне страшно", "спаси меня", "идем в бой"},
         new String[]{
            "зомб", "скелет", "паук", "эндерм", "ведьм", "монстр", "разбойн", "рейд", "утопл", "фантом", "слиз", "страж", "драк", "страшн", "опасн", "босс"
         },
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("я наготове! пусть только сунутся, покажем им!", "злой", 11, (String)null),
            new BoryaChatTriggers.Reply("не бойся, я прикрою спину! вдвоём кого угодно одолеем!", "радость", 10, (String)null),
            new BoryaChatTriggers.Reply("когти наточил, меч при мне! погнали в бой!", "злой", 11, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("терпеть не могу скелетов с их луками, вечно издалека пуляют!", "ворчит", 14, (String)null),
            new BoryaChatTriggers.Reply("эндерменам в глаза лучше не смотреть, я уже один раз проверил!", "испуг", 15, (String)null),
            new BoryaChatTriggers.Reply("если что кричи «атакуй» или «фас», я сразу влетаю!", "радость", 11, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "mining_ores",
         new String[]{"хочу алмазы", "нашел алмазы", "копаем руду", "нашел золото", "нашел железо"},
         new String[]{"шахт", "пещер", "алмаз", "изумруд", "редстоун", "лазурит", "обсидиан", "подзем"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("алмазы?! ооо, я обожаю блестяшки! скажи «добудь алмазы» и я мигом!", "радость", 6, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("в шахту я за! главное факелы взять и в лаву не плюхнуться", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("кирка готова, усы чуют руду! если что скажи «поищи руду»!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("ой, только не копай прямо под собой, я знаю чем это кончается!", "испуг", 15, (String)null),
            new BoryaChatTriggers.Reply("если найдём алмазную жилу, я станцую от радости!", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "fishing_water",
         new String[]{"люблю рыбалку", "клюет рыба", "хороший улов", "прыгай в воду", "иди купаться", "поплавок клюет"},
         new String[]{"рыбалк", "клюет", "поплав", "купа", "плава", "мокр", "луж", "причал", "лодк", "океан", "море", "речк", "озер", "пруд"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("на рыбалку я всегда за! только с сухого берега, в воду ни лапой!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("обожаю рыбачить! сидишь на причале, смотришь на поплавок и ждёшь улов", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("купаться?! ни за что! я кот, у меня от воды вся шерсть дыбом!", "испуг", 13, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("в лодке ещё ладно, а вот в саму воду я добровольно не полезу!", "ворчит", 3, (String)null),
            new BoryaChatTriggers.Reply("интересно, сегодня поймаем лосося или затонувшее сокровище?", "вопрос", 6, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "farm_animals",
         new String[]{"наша ферма", "классный огород", "милые овечки", "милые коровки"},
         new String[]{"огород", "грядк", "пшениц", "свекл", "тыкв", "семен", "урожа", "ферм", "коров", "овеч", "свин", "куроч", "пчел", "пастух"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("на ферме всегда весело! зверушки смешные, особенно малыши", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("огород дело хорошее! если надо, просто скажи «займись огородом»!", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("овечки такие мягкие, я бы прямо на них спал!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("цыплята такие крошечные, бегают пищат, милота!", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "weather_mild",
         new String[]{"сильный ветер", "жарко сегодня", "прохладно тут"},
         new String[]{"ветер", "туч", "жарк", "жара", "сыро", "прохлад"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("главное чтобы не полило сверху, остальное переживём", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("ветер в усы дует, зато свежо", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("уютнее всего всё равно дома у печки", "спокойно", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "sleep_bed",
         new String[]{"хочу спать", "выспался", "пора спать", "подушка мягкая"},
         new String[]{"кроват", "подушк", "одеял", "зева", "дрем", "будильн", "бессонниц"},
         false,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("поспать это святое. коты вообще по 16 часов спать должны", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("кровать лучшее изобретение. особенно когда на улице ночь", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("если устал, давай реально передохнём до утра", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("ещё бы пять минуточек поваляться", "спокойно", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "home_craft",
         new String[]{"мой дом", "наш дом", "строим дом", "открой инвентарь", "красивый дом"},
         new String[]{"домик", "крыш", "сундук", "бочк", "верстак", "печк", "плав", "крафт", "инвентар"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("уютный домик это супер! если в сундуках бардак, просто скажи «рассортируй сундуки»!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("если хочешь глянуть что у меня в мешке, жми Shift и ПКМ по мне!", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("я теперь сам слежу за бронёй и инструментами, если что спрошу у тебя!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("главное чтобы в доме была кровать, печка, верстак и сундук с рыбкой!", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "laugh_joke",
         new String[]{"расскажи шутку", "расскажи анекдот", "очень смешно", "я ржу", "ахаха", "хахаха", "пошути"},
         new String[]{"хах", "ахах", "хех", "хихи", "лол", "кек", "ржу", "смеш", "шутк", "шути", "анекдот", "прикол", "весел", "угар", "хаха", "рофл"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ахаха, весело с тобой!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("знаешь почему криперы не играют в прятки? потому что они всё время шипят!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("шутка про кота: почему я боюсь воды? потому что я и так слишком горяч!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("приходит зомби в бар, а бармен ему: «мозгов сегодня нет!» ахаха!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("знаешь почему скелет не пошёл на вечеринку? у него не было тела! хе-хе!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("хаха! у тебя отличное чувство юмора, друг!", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "plans_adventure",
         new String[]{"что делать", "чем займемся", "куда пойдем", "куда идем", "мне скучно", "какие планы", "чем заняться"},
         new String[]{"скучн", "скукот", "приключен", "путешеств", "поход", "исслед", "план", "идея"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("давай рванём в пещеру за алмазами, на рыбалку к речке или наведём порядок в сундуках!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("куда угодно, я за тобой! с тобой скучно не бывает!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply(
               "можно сходить в шахту, порыбачить, сыграть в «камень ножницы бумага» или поотгадывать загадки!", "вопрос", 9, (String)null
            ),
            new BoryaChatTriggers.Reply("не скучай! давай найдём деревню или данж какой нибудь!", "радость", 6, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "magic_skills",
         new String[]{"новый уровень", "открыл навык", "включи музыку", "давай зачаруем"},
         new String[]{"маги", "зель", "чары", "зачар", "уровн", "скилл", "навык", "музык", "пластинк", "песн", "тотем"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("чары это круто! особенно когда инструмент светится фиолетовым!", "радость", 6, (String)null),
            new BoryaChatTriggers.Reply("я каждый день учусь чему то новому рядом с тобой! нажми K, посмотри мой прогресс!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("обожаю музыку! включи пластинку и я буду пританцовывать!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("тотем это вообще имба! но с «Девятью жизнями» я и сам живучий кот!", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "sad_support",
         new String[]{"мне грустно", "я умер", "я проиграл", "все потерял", "не везет", "плохой день"},
         new String[]{"груст", "печал", "плохо", "умер", "погиб", "сдох", "проигр", "невез", "обидн", "жалко", "жаль", "плач", "слез", "тяжел"},
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("эй, не кисни. я рядом, всё вернём и отыграемся", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("бывает. не вешай нос, прорвёмся", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("ну ничего, переживём. хочешь, просто посижу рядом?", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("да ладно, завтра повезёт больше. мы ж команда", "радость", 9, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "wow_victory",
         new String[]{"мы победили", "получилось", "ничего себе", "вот это да", "я смог", "мы смогли", "дай пять"},
         new String[]{"ура", "побед", "вау", "ого", "офиг", "обалд", "нифиг", "крутяк", "бомб", "кайф", "зашибис", "выигр", "мощн"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("УРААА!! мы это сделали! дай пять лапой!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("ВОТ ЭТО ДА! я в тебе ни секунды не сомневался!", "радость", 6, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("огонь!! лучшая команда в Майнкрафте!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("вау! аж шерсть от восторга дыбом встала!", "радость", 6, (String)null),
            new BoryaChatTriggers.Reply("кайф! надо отпраздновать это дело вкусной рыбкой!", "радость", 4, (String)null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "meta_casual",
         new String[]{"ты умный", "ты живой", "ты настоящий", "ты бот", "ты ии", "что нового", "как игра", "ты меня понимаешь"},
         new String[]{"майнкрафт", "майн", "сервер", "лаг", "баг", "админ", "робот", "понима"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("конечно слышу и понимаю! у меня же кошачий слух!", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("какой я бот? я живой, тёплый, пушистый Боря!", "ворчит", 13, (String)null),
            new BoryaChatTriggers.Reply("майнкрафт огромный, нам тут ещё сто лет всё исследовать!", "радость", 6, (String)null),
            new BoryaChatTriggers.Reply("новое? я теперь ещё и сундуки сортировать умею и руду тебе прямо в руки носить!", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "school_study",
         new String[]{"я в школе", "иду в школу", "делаю уроки", "много домашки", "задали домашку", "завтра контрольная", "сдал экзамен", "не хочу в школу"},
         new String[]{"школ", "урок", "домашк", "учеб", "экзамен", "контрольн", "учител", "двойк", "пятерк", "универ", "колледж", "зачет", "сесси"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ох, учёба дело серьёзное! хорошо что котам домашку не задают, мур!", "радость", 4, null),
            new BoryaChatTriggers.Reply("ты точно справишься! я в тебя верю и держу за тебя лапки!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("сделай уроки, а потом сразу ко мне, пойдём алмазы копать!", "радость", 9, null),
            new BoryaChatTriggers.Reply("если что, скажи учителю что кот съел тетрадку! шучу, не надо!", "радость", 4, null),
            new BoryaChatTriggers.Reply("желаю одни пятёрки! за хорошую оценку с тебя вкусная рыбка!", "радость", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "work_tired",
         new String[]{"я устал", "я устала", "тяжелый день", "хочу отдохнуть", "скоро каникулы", "наконец выходные"},
         new String[]{"работ", "устал", "выходн", "каникул", "отпуск", "лень", "вымотал", "замучил"},
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("тогда давай просто почилим! сядем у печки и никуда не побежим", "спокойно", 4, null),
            new BoryaChatTriggers.Reply("отдыхать тоже важно! я вон вообще эксперт по ничегонеделанию!", "радость", 4, null),
            new BoryaChatTriggers.Reply("отлично, выходные! Погнали играть!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("посиди немного, переведи дух, а я тут присмотрю за округой!", "спокойно", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "youtube_tiktok_stream",
         new String[]{"снимаю видео", "снимаю ролик", "передай привет", "привет ютуб", "привет тикток", "мы на стриме", "поставь лайк", "подпишитесь"},
         new String[]{"ютуб", "тикток", "стрим", "видео", "подпис", "лайк", "контент", "ролик", "канал", "монтаж", "рекоменд", "камер", "зрител"},
         true,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("О! нас снимают?! передаю всем привет и машу лапкой! ставьте лайк!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("подожди, я поправлю усы чтобы в кадре выглядеть на все сто!", "радость", 4, null),
            new BoryaChatTriggers.Reply("привет всем зрителям и подписчикам! Боря на связи, подписывайтесь!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("ух ты, я теперь звезда интернета! только не выкладывай как я в воду упал!", "радость", 6, null),
            new BoryaChatTriggers.Reply("всем привет в чат! скажите хозяину чтобы покормил Борю рыбкой!", "радость", 4, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "dogs_and_animals",
         new String[]{"люблю собак", "заведем собаку", "смотри лиса", "смотри волк", "смотри панда"},
         new String[]{
            "собак", "волк", "щенок", "мышь", "мышк", "крыс", "попуга", "лисич", "аксолот", "черепах", "дельфин", "панд", "оцелот", "котенок", "котята"
         },
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("собака?! эй, я надеюсь ты меня на пса не променяешь!", "ворчит", 13, null),
            new BoryaChatTriggers.Reply("мышка?! где мышка?! мои охотничьи инстинкты уже проснулись!", "радость", 17, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("аксолотли и панды милые, признаю! но коты всё равно номер один!", "радость", 4, null),
            new BoryaChatTriggers.Reply("попугай классный, танцует смешно! главное чтобы меня не передразнивал!", "радость", 9, null),
            new BoryaChatTriggers.Reply("лисички хитрые, вечно ягоды таскают! но я хитрее!", "радость", 4, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "tasty_drinks_snacks",
         new String[]{"хочу шаурму", "хочу пиццу", "пью чай", "пью кофе", "хочу сладкого", "иду кушать"},
         new String[]{
            "шаурм",
            "шаверм",
            "бургер",
            "суши",
            "ролл",
            "дошик",
            "лапш",
            "кофе",
            "какао",
            "морожен",
            "конфет",
            "чипс",
            "сухарик",
            "борщ",
            "котлет",
            "пельмен",
            "блин",
            "чай"
         },
         false,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("шаурма или пицца?! звучит божественно! мне бы хоть кусочек с рыбкой!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("тёплый чай и пледик это идеальный уют! только мне лучше молочка!", "радость", 4, null),
            new BoryaChatTriggers.Reply("ролы с лососем?! вот это я понимаю высокая кухня для котов!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("ммм, не дразни меня вкусняшками, я сейчас слюной всю броню закапаю!", "радость", 4, null),
            new BoryaChatTriggers.Reply("приятного аппетита! прихвати и для меня что-нибудь вкусненькое!", "радость", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "spooky_herobrine",
         new String[]{"это херобрин", "я видел херобрина", "мне жутко", "странный звук", "звук в пещере", "кто там ходит"},
         new String[]{"херобрин", "herobrine", "мистик", "призрак", "привиден", "скример", "страшилк", "жутко", "крипов", "проклят", "призрач"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ХЕРОБРИН?! ой мамочки, у меня шерсть дыбом! держись поближе ко мне!", "испуг", 16, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("тссс! я тоже что-то слышал! надеюсь это просто ветер в пещере!", "испуг", 15, null),
            new BoryaChatTriggers.Reply("не пугай меня так! в темноте и так каждый факел как глаза мерещится!", "испуг", 16, null),
            new BoryaChatTriggers.Reply("да ладно, мистика это байки! хотя на всякий случай держу меч наготове!", "спокойно", 10, null),
            new BoryaChatTriggers.Reply("если вылезет призрак, я сначала шикну на него, а потом мы оба побежим!", "радость", 6, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "bosses_dimensions",
         new String[]{"убьем дракона", "убьем визера", "идем на дракона", "нашел древний город", "нашел крепость", "нашел бастион", "хочу незерит"},
         new String[]{
            "варден",
            "хранител",
            "визер",
            "иссушител",
            "дракон",
            "незерит",
            "обломк",
            "бастион",
            "крепост",
            "пиглин",
            "гаст",
            "ифрит",
            "шалкер",
            "элитр",
            "эндерняк"
         },
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("варден?! туда лучше на цыпочках и в полной тишине, он слышит каждый шаг!", "испуг", 15, null),
            new BoryaChatTriggers.Reply("на дракона или визера я с тобой! только захвати зелья и золотые яблоки!", "злой", 10, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("незерит штука крепкая! в нём я вообще как неуязвимый боевой кот!", "радость", 9, null),
            new BoryaChatTriggers.Reply("пиглины смешные, кидаешь им золото и они сразу добрые! почти как я с рыбой!", "радость", 4, null),
            new BoryaChatTriggers.Reply("элитры это мечта! летать по небу с фейерверками лучшее чувство на свете!", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "villagers_trade",
         new String[]{"нашел деревню", "пошли к жителям", "нужна починка", "хороший торг"},
         new String[]{"жител", "деревн", "торг", "голем", "починк", "библиотекар", "аванпост", "набег", "изумруд"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("жители вечно мычат «хммм» и просят тридцать изумрудов за три пшеницы!", "радость", 4, null),
            new BoryaChatTriggers.Reply("осторожнее с железным големом, он добрый пока его случайно не заденешь!", "испуг", 15, null),
            new BoryaChatTriggers.Reply("починка это святое! с ней броня и кирка вообще вечные!", "радость", 9, null),
            new BoryaChatTriggers.Reply("в деревнях всегда норм! и кровати есть, и огороды, и коты бегают!", "радость", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "style_fur_skin",
         new String[]{"красивый скин", "крутой скин", "круто выглядишь", "классный окрас", "какой ты красивый", "ты красивый"},
         new String[]{"скин", "стильн", "модн", "окрас", "шубк", "красив", "симпатич", "прическ", "красавец"},
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("мурр, спасибо! я каждый день вылизываю шубку чтобы блестела!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("у тебя тоже супер стильный скин! мы вообще самая красивая пара в мире!", "радость", 9, null),
            new BoryaChatTriggers.Reply("хе-хе, комплименты я обожаю! можешь говорить их хоть весь день!", "радость", 4, null),
            new BoryaChatTriggers.Reply("а в хорошей броне я вообще как боевой кот!", "радость", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "music_party",
         new String[]{"давай потанцуем", "устроим вечеринку", "спой песню", "врубай музон"},
         new String[]{"танц", "потанц", "спой", "фонк", "гитар", "дискотек", "вечеринк", "туса", "музон", "ритм"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("мяу-мяу-мяу! вот тебе мой фирменный кошачий хит! ставь проигрыватель!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("туса?! я готов! только без криперов на танцполе, а то будет слишком взрывно!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("обожаю качать головой под пластинки! особенно под весёлый ритм!", "радость", 9, null),
            new BoryaChatTriggers.Reply("лапы сами в пляс идут! давай устроим мини-дискотеку прямо дома!", "радость", 4, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "riches_loot",
         new String[]{"мы богатые", "я богатый", "нашел клад", "нашел сокровище", "много лута", "нет денег"},
         new String[]{"деньг", "богат", "бедн", "бомж", "миллион", "сокровищ", "клад", "лут", "добыч", "богач"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ооо, сокровища! блестяшки я чую за километр!", "радость", 6, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("богатые это хорошо! значит на целую гору лосося точно хватит!", "радость", 4, null),
            new BoryaChatTriggers.Reply("не переживай, сейчас сходим в шахту и вернёмся миллионерами!", "радость", 9, null),
            new BoryaChatTriggers.Reply("главное богатство это полный сундук алмазов и верный кот рядом!", "радость", 4, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "cheats_mods_fps",
         new String[]{"включи креатив", "мало фпс", "лагает игра", "крутой мод", "крутые шейдеры"},
         new String[]{"чит", "креатив", "гейммод", "опка", "моды", "сборк", "шейдер", "текстур", "фпс", "fps", "пинг"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("никаких читов! мы же честные выживальщики, так в сто раз интереснее!", "радость", 10, null),
            new BoryaChatTriggers.Reply("с шейдерами закаты просто космос! лишь бы компьютер не закипел!", "радость", 6, null),
            new BoryaChatTriggers.Reply("если фпс просел, проверь не развели ли мы там сто коров на ферме!", "радость", 4, null),
            new BoryaChatTriggers.Reply("главное что этот мод со мной установлен, остальное мелочи!", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "pvp_hardcore_pro",
         new String[]{"я про", "изи катка", "вот это клатч", "играем хардкор", "я тащу"},
         new String[]{"пвп", "pvp", "дуэл", "клатч", "спидран", "хардкор", "киберспорт", "скиллов", "тащ", "изи", "gg", "гг"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("гг вп! вот это мастерство, я аж аплодирую лапами!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("на хардкоре я буду беречь тебя в два раза сильнее, обещаю!", "злой", 10, null),
            new BoryaChatTriggers.Reply("изи! с таким напарником любая битва как прогулка!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("клатч века! я сам чуть с лап не упал от восторга!", "радость", 6, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "holiday_bday",
         new String[]{"у меня день рождения", "сегодня день рождения", "с новым годом", "с праздником", "держи подарок"},
         new String[]{"праздник", "подарок", "подарк", "сюрприз", "именин", "поздрав", "новогод", "елка"},
         true,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("УРААА! С праздником тебя! Желаю море алмазов, ноль криперов и кучу счастья!", "радость", 9, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("сюрпризы и подарки я обожаю! мурр, ты лучший!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("поздравляю от всего пушистого сердца! надо срочно испечь тортик!", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      new BoryaChatTriggers.Topic(
         "philosophy_space",
         new String[]{"в чем смысл жизни", "смотри на звезды", "интересно что там", "о чем мечтаешь"},
         new String[]{"смысл", "космос", "вселенн", "планет", "галактик", "будущ", "прошл", "мечт", "философ", "звезд", "луна"},
         false,
         true,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("смысл жизни? вкусно поесть, сладко поспать и пройти весь мир с лучшим другом!", "спокойно", 4, null),
            new BoryaChatTriggers.Reply("интересно, а на квадратной луне живут квадратные лунные коты?", "вопрос", 6, null),
            new BoryaChatTriggers.Reply("я мечтаю построить самый уютный домик на свете, чтобы нам всегда было тепло!", "радость", 4, null),
            new BoryaChatTriggers.Reply("звёзды так красиво светят ночью! люблю просто смотреть на небо рядом с тобой", "спокойно", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "build_praise",
         new String[]{"зацени постройку", "как тебе дом", "как тебе база", "посмотри что построил", "красиво получилось"},
         new String[]{"зацен", "замок", "база", "бункер", "мост", "башн", "стату", "постро", "архитект", "ремонт", "дизайн"},
         true,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ВАУ! вот это архитектура! десять из десяти, ещё бы лежанку для кота сюда!", "радость", 6, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("очень круто вышло! ты настоящий мастер строительства!", "радость", 9, null),
            new BoryaChatTriggers.Reply("выглядит надёжно и уютно! криперов сюда и на пушечный выстрел не подпущу!", "радость", 10, null),
            new BoryaChatTriggers.Reply("шикарная база! я уже присмотрел себе самый тёплый уголок!", "радость", 4, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "fail_cringe_lava",
         new String[]{"я сгорел", "упал в лаву", "все сгорело", "вот это фейл", "какой капец"},
         new String[]{"сгорел", "фейл", "кринж", "капец", "жесть", "катастроф", "неудач", "фиаско", "пипец", "треш", "кошмар"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ой-ой, жестко вышло! ничего, сейчас всё заново добудем, не переживай!", "грусть", 12, null),
            new BoryaChatTriggers.Reply("ох, аж уши прижал от сочувствия! зато будет что вспомнить потом!", "грусть", 12, null),
            new BoryaChatTriggers.Reply("бывает у каждого! я вон тоже однажды чуть в лаву не плюхнулся!", "спокойно", 4, null),
            new BoryaChatTriggers.Reply("держись, напарник! после чёрной полосы всегда идёт алмазная!", "радость", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "riddle_fact_story",
         new String[]{"расскажи факт", "интересный факт", "загадай загадку", "расскажи историю", "расскажи сказку", "сколько будет дважды два"},
         new String[]{"загадк", "факт", "истори", "сказк", "байк", "посчита", "математик"},
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("факт от Бори: криперы боятся котов! так что рядом со мной ты под защитой!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("загадка: зелёный, шипит, портит дома и взрывается от стыда. кто это? конечно крипер!", "радость", 6, null),
            new BoryaChatTriggers.Reply("дважды два будет четыре! а четыре рыбки это уже хороший обед для Бори!", "радость", 4, null),
            new BoryaChatTriggers.Reply("жили-были игрок и кот Боря, и нашли они столько алмазов, что сундуки треснули! хорошая сказка?", "радость", 9, null),
            new BoryaChatTriggers.Reply("факт: если повесить на сундук табличку «приват», я ни за что в него не залезу!", "спокойно", 9, null)
         }
      ),
      new BoryaChatTriggers.Topic(
         "slang_vibe_chill",
         new String[]{"чистая правда", "полная жиза", "хороший вайб", "давай чилить", "спорим я круче"},
         new String[]{
            "жиза",
            "реально",
            "серьезн",
            "правда",
            "честно",
            "клянус",
            "пруф",
            "вайб",
            "чилл",
            "чилим",
            "флекс",
            "сигма",
            "лютый",
            "годнот",
            "топчик",
            "спорим"
         },
         false,
         false,
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("жиза сто процентов! я прямо киваю ушами в знак согласия!", "радость", 4, null),
            new BoryaChatTriggers.Reply("вайб сегодня вообще максимальный! обожаю такие спокойные моменты!", "радость", 9, null),
            new BoryaChatTriggers.Reply("топчик! и флексим дальше по миру, навстречу приключениям!", "радость", 4, "CELEBRATE_HOP"),
            new BoryaChatTriggers.Reply("честное кошачье слово! усы даю на отсечение!", "радость", 9, null),
            new BoryaChatTriggers.Reply("реально годнота! с тобой всегда на одной волне!", "радость", 4, null)
         }
      )
   };

   private BoryaChatTriggers() {
   }

   public static void clearAll() {
      BAGS.clear();
      RPS_ACTIVE_UNTIL.clear();
   }

   public static void onPlayerChat(class_3222 var0, String var1) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         class_3218 var2 = var0.method_51469();
         String var3 = normalize(var1);
         if (!var3.isEmpty()) {
            String[] var4 = var3.split(" ");
            String var5 = canonicalizeColloquial(var4);
            String[] var6 = var5.split(" ");
            boolean var7 = var1.contains("?");
            BoryaEntity var8 = findNearestAwakeBorya(var2, var0, 56.0);
            if (var8 != null) {
               AddonBoryaState.Data var9 = AddonBoryaState.of(var8);
               if (var9 != null && var9.nextChatTriggerTick > var2.method_8510() + 40L) {
                  return;
               }
            }

            if (!var5.contains("где ты был")
               && matchesAny(
                  var5,
                  var6,
                  new String[]{
                     "где ты",
                     "ты где",
                     "где боря",
                     "боря где",
                     "боря ау",
                     "где ты там",
                     "куда пропал",
                     "куда делся",
                     "подсвети себя",
                     "покажись",
                     "боря найдись"
                  },
                  new String[]{"подсвет", "ауу"}
               )) {
               FriendshipPerks.pingAndHighlightBorya(var0, 100.0);
            } else {
               BoryaEntity var23 = var8;
               if (var23 == null) {
                  GhastAndCommandFixes.tryCrossDimensionComeHere(var2, var0, var3);
                  return;
               }

               CoreBugFixHooks.markPlayerChatInteraction(var23);
               if (matchesAny(
                  var5,
                  var6,
                  new String[]{
                     "иди сюда",
                     "беги сюда",
                     "подойди сюда",
                     "боря сюда",
                     "сюда боря",
                     "лезь сюда",
                     "залезь сюда",
                     "заберись сюда",
                     "поднимись сюда",
                     "лезь наверх",
                     "залезь наверх",
                     "поднимись наверх",
                     "лезь на лиан",
                     "залезь на лиан",
                     "лезь по лиан",
                     "залезь по лиан",
                     "поднимись по лиан",
                     "лезь на лестниц",
                     "залезь на лестниц",
                     "лезь на леса",
                     "залезь на леса",
                     "поднимись по лесам",
                     "залезь по лесам"
                  },
                  (String[])null
               )) {
                  class_239 var10 = var0.method_5745(16.0, 0.0F, false);
                  if (var10 instanceof class_3965 var11 && var10.method_17783() == class_240.field_1332) {
                     class_2338 var12 = var11.method_17777();
                     if (var12 != null
                        && var2.method_8477(var12)
                        && BoryaCaveEscapeHelper.isAnyClimbable(var2.method_8320(var12))
                        && var12.method_10262(var0.method_24515()) > 2.25) {
                        CoreBugFixHooks.handleComeHerePingDispatch(var23, var2, var0, 0, var12.method_10062());
                        return;
                     }
                  }
               }

               if (GhastAndCommandFixes.tryHandlePriorityChatCommand(var23, var2, var0, var3, var4)) {
                  return;
               }

               if (var23 != null) {
                  long var24 = var2.method_8510();
                  AddonBoryaState.Data var25 = AddonBoryaState.of(var23);
                  if (BoryaChatCommands.tryExecute(var23, var2, var0, var3, var4)) {
                     var25.nextChatTriggerTick = var24 + 8L;
                     return;
                  }

                  if (var24 >= var25.nextChatTriggerTick) {
                     if (matchesAny(
                        var5,
                        var6,
                        new String[]{
                           "за спиной",
                           "посмотри назад",
                           "глянь назад",
                           "сзади тебя",
                           "взади тебя",
                           "осторожно сзади",
                           "осторожно взади",
                           "берегись сзади",
                           "кто сзади",
                           "там сзади",
                           "там взади",
                           "сзади моб",
                           "сзади зомби",
                           "сзади крипер"
                        },
                        new String[]{"сзади", "взади", "позади", "оберн", "оглян"}
                     )) {
                        var25.nextChatTriggerTick = var24 + 20L;
                        handleLookBehindPrankOrSave(var23, var2, var0);
                     } else if (matchesAny(
                        var5,
                        var6,
                        new String[]{"орел или решка", "подбрось монетку", "кинь монетку", "брось монетку", "подбрось монету", "кинь монету"},
                        new String[]{"решк"}
                     )) {
                        var25.nextChatTriggerTick = var24 + 15L;
                        boolean var13 = RNG.nextBoolean();
                        var2.method_8396((class_1657)null, var23.method_24515(), class_3417.field_14627, class_3419.field_15254, 0.7F, var13 ? 1.4F : 1.0F);
                        AddonSpeech.speakExact(
                           var23,
                           var13 ? "подбросил монетку лапкой, выпал ОРЁЛ!" : "подбросил монетку лапкой, выпала РЕШКА!",
                           "радость",
                           6,
                           "CELEBRATE_HOP",
                           var0.method_33571()
                        );
                     } else if (matchesAny(
                        var5,
                        var6,
                        new String[]{
                           "случайное число", "выбери число", "назови число", "загадай число", "рандомное число", "число от 1 до 10", "число от 1 до 100"
                        },
                        (String[])null
                     )) {
                        var25.nextChatTriggerTick = var24 + 15L;
                        int var26 = var5.contains("до 10") && !var5.contains("до 100") ? 10 : 100;
                        int var14 = 1 + RNG.nextInt(var26);
                        AddonSpeech.speakExact(var23, "хммм, пусть будет число " + var14 + "! хорошее число!", "радость", 4, (String)null, var0.method_33571());
                     } else {
                        long var27 = RPS_ACTIVE_UNTIL.getOrDefault(var0.method_5667(), 0L);
                        if (matchesAny(
                           var5, var6, new String[]{"камень ножницы бумага", "сыграем в кнб", "давай в кнб", "играем в камень ножницы"}, (String[])null
                        )) {
                           var25.nextChatTriggerTick = var24 + 15L;
                           RPS_ACTIVE_UNTIL.put(var0.method_5667(), var24 + 400L);
                           AddonSpeech.speakExact(
                              var23, "о, обожаю! пиши в чат: камень, ножницы или бумага, погнали!", "радость", 9, "CELEBRATE_HOP", var0.method_33571()
                           );
                        } else if (var24 > var27 || !var5.equals("камень") && !var5.equals("ножницы") && !var5.equals("бумага")) {
                           if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "сколько времени",
                                 "который час",
                                 "какое время",
                                 "скоро ночь",
                                 "скоро темно",
                                 "скоро утро",
                                 "скоро рассвет",
                                 "какой день",
                                 "сколько до ночи",
                                 "сколько до утра"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleTimeQuestion(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "какая высота", "на какой высоте", "наши координаты", "какие координаты", "где мы", "какой мир", "мы под землей", "мы глубоко"
                              },
                              new String[]{"координат"}
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleWhereAmIQuestion(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "что в мешке",
                                 "что у тебя в мешке",
                                 "что у тебя есть",
                                 "покажи мешок",
                                 "мешок полный",
                                 "есть место в мешке",
                                 "сколько у тебя",
                                 "есть ли у тебя",
                                 "у тебя есть факел",
                                 "у тебя есть еда",
                                 "у тебя есть рыба",
                                 "у тебя есть уголь",
                                 "у тебя есть железо",
                                 "у тебя есть алмаз",
                                 "у тебя есть удочка",
                                 "у тебя есть кирка"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleBagQuestion(var23, var0, var5, var6);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "какая у тебя броня", "какая броня", "что в руках", "что у тебя в руках", "что держишь", "какое оружие", "какая кирка"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleGearQuestion(var23, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "есть мобы",
                                 "есть враги",
                                 "рядом мобы",
                                 "рядом враги",
                                 "опасно тут",
                                 "тут опасно",
                                 "тут безопасно",
                                 "безопасно тут",
                                 "рядом крипер",
                                 "есть криперы",
                                 "кто рядом",
                                 "чисто тут"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleDangerScanQuestion(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "что делал сегодня",
                                 "что ты делал",
                                 "что делал",
                                 "чем занимался",
                                 "чем ты занимался",
                                 "как прошел день",
                                 "как день прошел",
                                 "как твой день",
                                 "как денек",
                                 "что успел",
                                 "что было сегодня",
                                 "где был",
                                 "где ты был",
                                 "где пропадал",
                                 "что видел",
                                 "что нового",
                                 "что интересного",
                                 "расскажи про день",
                                 "что творил"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleTodayStoryQuestion(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "что ты хочешь",
                                 "чего ты хочешь",
                                 "что хочешь",
                                 "чего хочешь",
                                 "чего бы ты хотел",
                                 "что бы ты хотел",
                                 "тебе чего",
                                 "чего тебе",
                                 "что тебе дать",
                                 "что тебе надо",
                                 "чего тебе надо"
                              },
                              (String[])null
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleWhatDoYouWantQuestion(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "что тебе снилось",
                                 "что снилось",
                                 "тебе снилось",
                                 "что снится",
                                 "что тебе снится",
                                 "какой сон",
                                 "хороший сон",
                                 "плохой сон",
                                 "страшный сон",
                                 "расскажи сон"
                              },
                              new String[]{"снил", "приснил", "кошмар"}
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleDreamsQuestion(var23, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{
                                 "красивое солнце",
                                 "солнце светит",
                                 "яркое солнце",
                                 "хорошее солнце",
                                 "какое солнце",
                                 "идет дождь",
                                 "пошел дождь",
                                 "опять дождь",
                                 "начался дождь",
                                 "сильный дождь",
                                 "достал дождь",
                                 "какая погода",
                                 "сильная гроза",
                                 "снег пошел",
                                 "идет снег",
                                 "красивая луна",
                                 "красивые звезды"
                              },
                              new String[]{"солнц", "солныш", "дожд", "ливн", "гроз", "гром", "молн", "снег", "снеж", "погод"}
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleLiveWeatherQuestion(var23, var2, var0, var5, var6);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{"будешь рыбу", "держи рыбу", "хочешь рыбу", "хочешь рыбку", "рыбку ты хочешь", "ну рыбу", "на рыбу", "вот рыбу"},
                              new String[]{"рыб", "лосос", "треск", "карас", "селед"}
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleFishTalk(var23, var2, var0);
                           } else if (matchesAny(
                              var5,
                              var6,
                              new String[]{"ну иди", "иди уже", "давай иди", "иди давай", "ну пошли", "пошли уже", "что стоишь", "ты идешь"},
                              new String[]{"шевел"}
                           )) {
                              var25.nextChatTriggerTick = var24 + 15L;
                              handleNudgeGo(var23, var0);
                           } else if (!var5.equals("ок")
                              && !var5.equals("окей")
                              && !var5.equals("ну ок")
                              && !var5.equals("ладно")
                              && !var5.equals("ну ладно")
                              && !var5.equals("понятно")
                              && !var5.equals("ясно")
                              && !var5.equals("пон")) {
                              if (matchesAny(
                                 var5,
                                 var6,
                                 new String[]{
                                    "что ты делаешь", "что делаешь", "чем занят", "чем ты занят", "куда идешь", "куда пошел", "куда бежишь", "почему стоишь"
                                 },
                                 (String[])null
                              )) {
                                 var25.nextChatTriggerTick = var24 + 15L;
                                 handleWhatDoingQuestion(var23, var2, var0);
                              } else if (matchesAny(
                                 var5,
                                 var6,
                                 new String[]{
                                    "прекрасный вид",
                                    "красивый вид",
                                    "какой вид",
                                    "шикарный вид",
                                    "классный вид",
                                    "обалденный вид",
                                    "хороший вид",
                                    "какая красота",
                                    "как красиво",
                                    "очень красиво",
                                    "красивое место"
                                 },
                                 new String[]{"пейзаж", "закат", "рассвет", "красот"}
                              )) {
                                 var25.nextChatTriggerTick = var24 + 20L;
                                 handleScenicView(var23, var2, var0);
                              } else if (matchesAny(
                                 var5,
                                 var6,
                                 new String[]{
                                    "что как",
                                    "как дела",
                                    "как ты",
                                    "ты как",
                                    "как жизнь",
                                    "как сам",
                                    "как оно",
                                    "как поживаешь",
                                    "как ты там",
                                    "что по делам",
                                    "как настроение",
                                    "как себя чувствуешь",
                                    "ты в порядке",
                                    "ты цел",
                                    "ты живой",
                                    "жив здоров",
                                    "сколько хп",
                                    "что по хп",
                                    "ты голодный",
                                    "хочешь есть",
                                    "ты устал",
                                    "хочешь спать",
                                    "ты злишься",
                                    "ты обиделся"
                                 },
                                 new String[]{"здоровь", "самочувств", "настроен"}
                              )) {
                                 var25.nextChatTriggerTick = var24 + 15L;
                                 handleStatusCheck(var23, var2, var0, var5);
                              } else if (matchesAny(
                                 var5, var6, new String[]{"сколько штрафов", "есть штрафы", "твои штрафы", "получил штраф"}, new String[]{"штраф", "оштраф"}
                              )) {
                                 var25.nextChatTriggerTick = var24 + 15L;
                                 handlePenaltyQuestion(var23, var2, var0);
                              } else if (matchesAny(
                                 var5,
                                 var6,
                                 new String[]{"давай прыгай", "сделай прыжок", "покажи танец", "кружись"},
                                 new String[]{"попрыг", "прыгн", "прыгай", "танц", "сальт", "покрут"}
                              )) {
                                 var25.nextChatTriggerTick = var24 + 18L;
                                 var23.method_18800(var23.method_18798().field_1352, 0.45, var23.method_18798().field_1350);
                                 var23.field_6037 = true;
                                 var2.method_14199(
                                    class_2398.field_11224, var23.method_23317(), var23.method_23318() + 1.6, var23.method_23321(), 5, 0.35, 0.25, 0.35, 0.05
                                 );
                                 var2.method_8396((class_1657)null, var23.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.7F, 1.35F);
                                 speakFrom(
                                    var23,
                                    "act_jump",
                                    new BoryaChatTriggers.Reply[]{
                                       new BoryaChatTriggers.Reply("оп! оп! смотри как высоко могу!", "радость", 9, "CELEBRATE_HOP"),
                                       new BoryaChatTriggers.Reply("прыг скок! кошачья грация, оцени!", "радость", 4, "CELEBRATE_HOP"),
                                       new BoryaChatTriggers.Reply("хоп! танцую как умею!", "радость", 9, "CELEBRATE_HOP"),
                                       new BoryaChatTriggers.Reply("уиии! смотри какой прыжок!", "радость", 9, "CELEBRATE_HOP"),
                                       new BoryaChatTriggers.Reply("раз, два, прыжок! а ты так сможешь?", "радость", 4, "CELEBRATE_HOP")
                                    },
                                    var0.method_33571()
                                 );
                              } else if (matchesAny(
                                 var5,
                                 var6,
                                 new String[]{"тихо сиди", "не шуми", "пригнись", "на корточки"},
                                 new String[]{"присяд", "сядь", "тихо", "шшш", "прячь", "крад"}
                              )) {
                                 var25.nextChatTriggerTick = var24 + 18L;
                                 var23.присесть(true);
                                 var25.crouchUntilTick = var24 + 100L;
                                 speakFrom(
                                    var23,
                                    "act_crouch",
                                    new BoryaChatTriggers.Reply[]{
                                       new BoryaChatTriggers.Reply("тсс, присел! я ниндзя, меня не видно!", "спокойно", 3, (String)null),
                                       new BoryaChatTriggers.Reply("сижу тихо как мышка! ну, почти как мышка", "спокойно", 4, (String)null),
                                       new BoryaChatTriggers.Reply("понял, пригибаюсь! режим скрытности включён", "спокойно", 3, (String)null),
                                       new BoryaChatTriggers.Reply("шшш, я в засаде! никто не заметит", "спокойно", 4, (String)null)
                                    },
                                    var0.method_33571()
                                 );
                              } else {
                                 int var15 = 0;
                                 BoryaChatTriggers.Topic var16 = null;
                                 BoryaChatBank.Entry var17 = null;

                                 for (BoryaChatTriggers.Topic var21 : TOPICS) {
                                    int var22 = Math.max(scoreMatch(var3, var4, var21.phrases, var21.stems), scoreMatch(var5, var6, var21.phrases, var21.stems));
                                    if (var22 > var15) {
                                       var15 = var22;
                                       var16 = var21;
                                       var17 = null;
                                    }
                                 }

                                 for (BoryaChatBank.Entry var37 : BoryaChatBank.EXTRA_TOPICS) {
                                    int var39 = Math.max(
                                       scoreMatch(var3, var4, var37.phrases(), var37.stems()), scoreMatch(var5, var6, var37.phrases(), var37.stems())
                                    );
                                    if (var39 > var15) {
                                       var15 = var39;
                                       var16 = null;
                                       var17 = var37;
                                    }
                                 }

                                 if (var16 != null) {
                                    var25.nextChatTriggerTick = var24 + 12L;
                                    if (var16.heartFx) {
                                       var2.method_14199(
                                          class_2398.field_11201,
                                          var23.method_23317(),
                                          var23.method_23318() + 1.4,
                                          var23.method_23321(),
                                          5,
                                          0.35,
                                          0.3,
                                          0.35,
                                          0.04
                                       );
                                    }

                                    if (var16.purrFx) {
                                       var2.method_8396((class_1657)null, var23.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.85F, 1.05F);
                                    }

                                    speakFrom(var23, var16.id, var16.replies, var0.method_33571());
                                 } else if (var17 != null) {
                                    var25.nextChatTriggerTick = var24 + 12L;
                                    if (var17.heartFx()) {
                                       var2.method_14199(
                                          class_2398.field_11201,
                                          var23.method_23317(),
                                          var23.method_23318() + 1.4,
                                          var23.method_23321(),
                                          5,
                                          0.35,
                                          0.3,
                                          0.35,
                                          0.04
                                       );
                                    }

                                    if (var17.purrFx()) {
                                       var2.method_8396((class_1657)null, var23.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.85F, 1.05F);
                                    }

                                    BoryaChatTriggers.Reply[] var29 = new BoryaChatTriggers.Reply[var17.replies().length];

                                    for (int var32 = 0; var32 < var29.length; var32++) {
                                       int var35 = var32 < var17.tricks().length ? var17.tricks()[var32] : 9;
                                       var29[var32] = new BoryaChatTriggers.Reply(var17.replies()[var32][0], var17.replies()[var32][1], var35, (String)null);
                                    }

                                    speakFrom(var23, var17.id(), var29, var0.method_33571());
                                 } else {
                                    boolean var30 = matchesAny(
                                       var5,
                                       var6,
                                       new String[]{"эй боря", "слушай боря", "боря слушай", "боря ты", "боря а", "ты тут", "ты здесь", "слышишь меня"},
                                       new String[]{"боря", "борь", "борис", "барсик", "котяр", "котейк"}
                                    );
                                    boolean var33 = var23.method_5858(var0) <= 400.0;
                                    boolean var36 = var23.method_5858(var0) <= 100.0;
                                    boolean var38 = var2.method_18456().size() <= 1;
                                    boolean var40 = var7 || looksLikeQuestion(var6);
                                    if (var30 || var40 || var38 && var33 || var36) {
                                       var25.nextChatTriggerTick = var24 + 12L;
                                       handleSmartQuestionFallback(var23, var0, var5, var6, var40, var30);
                                    }
                                 }
                              }
                           } else {
                              var25.nextChatTriggerTick = var24 + 12L;
                              handleShortOkReply(var23, var0, var7);
                           }
                        } else {
                           var25.nextChatTriggerTick = var24 + 15L;
                           RPS_ACTIVE_UNTIL.put(var0.method_5667(), var24 + 400L);
                           handleRpsMove(var23, var0, var5);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void handleTimeQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var1.method_27983() == class_1937.field_25179 && !BoryaBugfixes281Helper.canSeeOutsideSky(var1, var0.method_24515())) {
         AddonSpeech.speakExact(
            var0, "отсюда неба вообще не видно, даже не скажу светло сейчас на улице или темно!", "вопрос", 8, (String)null, var2.method_33571()
         );
      } else {
         long var3 = var1.method_8532() % 24000L;
         long var5 = var1.method_8532() / 24000L + 1L;
         int var7 = (int)((var3 + 6000L) % 24000L * 1440L / 24000L);
         int var8 = var7 / 60 % 24;
         int var9 = var7 % 60;
         String var10 = String.format("%02d:%02d", var8, var9);
         String var11;
         if (var3 < 10500L) {
            int var12 = Math.max(1, (int)Math.round((12500L - var3) / 1200.0));
            var11 = "сейчас день (день " + var5 + ", около " + var10 + "), до заката примерно " + var12 + " мин!";
         } else if (var3 < 13000L) {
            var11 = "уже закат (" + var10 + ")! скоро стемнеет и вылезут мобы!";
         } else if (var3 < 22500L) {
            int var13 = Math.max(1, (int)Math.round((23000L - var3) / 1200.0));
            var11 = "на дворе ночь (" + var10 + "), до рассвета примерно " + var13 + " мин! держимся начеку!";
         } else {
            var11 = "уже светает (" + var10 + ")! скоро солнышко встанет!";
         }

         AddonSpeech.speakExact(var0, var11, "спокойно", 9, (String)null, var2.method_33571());
      }
   }

   private static void handleWhereAmIQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      int var3 = var0.method_24515().method_10263();
      int var4 = var0.method_24515().method_10264();
      int var5 = var0.method_24515().method_10260();
      String var6 = var1.method_27983() == class_1937.field_25180 ? "в Незере" : (var1.method_27983() == class_1937.field_25181 ? "в Энде" : "в обычном мире");
      String var7 = var1.method_27983() == class_1937.field_25179
         ? (
            var1.method_8311(var0.method_24515().method_10084())
               ? "под открытым небом"
               : (var4 < 0 ? "глубоко в пещерах (глубинный сланец)" : "под крышей или в пещере")
         )
         : "на опасной территории";
      AddonSpeech.speakExact(
         var0, "мы " + var6 + ", " + var7 + "! высота Y=" + var4 + " (X=" + var3 + ", Z=" + var5 + ")", "спокойно", 9, (String)null, var2.method_33571()
      );
   }

   private static void handleBagQuestion(BoryaEntity var0, class_3222 var1, String var2, String[] var3) {
      class_1263 var4 = var0.bag();
      if (hasWordStem(var3, "угля", "углём", "углем", "угол")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665)), "угля");
      } else if (hasWordStem(var3, "желез")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31574(class_1802.field_33400) || var0x.method_31574(class_1802.field_8620)), "железа");
      } else if (hasWordStem(var3, "алмаз")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31574(class_1802.field_8477)), "алмазов");
      } else if (hasWordStem(var3, "золот")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31574(class_1802.field_33402) || var0x.method_31574(class_1802.field_8695)), "золота");
      } else if (hasWordStem(var3, "рыба", "рыбу", "рыбы", "рыбк", "лосос", "треск")) {
         replyCount(
            var0,
            var1,
            countInBag(
               var4,
               var0x -> var0x.method_31574(class_1802.field_8429)
                  || var0x.method_31574(class_1802.field_8373)
                  || var0x.method_31574(class_1802.field_8209)
                  || var0x.method_31574(class_1802.field_8509)
                  || var0x.method_31574(class_1802.field_8846)
            ),
            "рыбы"
         );
      } else if (hasWordStem(var3, "факел")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31574(class_1802.field_8810)), "факелов");
      } else if (hasWordStem(var3, "стрел")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_31573(class_3489.field_18317)), "стрел");
      } else if (hasWordStem(var3, "еда", "еду", "еды", "едой", "поест")) {
         replyCount(var0, var1, countInBag(var4, var0x -> var0x.method_57826(class_9334.field_50075) && !var0x.method_31574(class_1802.field_8511)), "еды");
      } else if (hasWordStem(var3, "удочк")) {
         int var5 = countInBag(var4, var0x -> var0x.method_31574(class_1802.field_8378)) + (var0.method_6047().method_31574(class_1802.field_8378) ? 1 : 0);
         replyCount(var0, var1, var5, "удочек");
      } else if (hasWordStem(var3, "кирк")) {
         int var9 = countInBag(var4, var0x -> var0x.method_7909() instanceof class_1810) + (var0.method_6047().method_7909() instanceof class_1810 ? 1 : 0);
         replyCount(var0, var1, var9, "кирок");
      } else {
         int var10 = AddonBoryaState.countOccupiedSlots(var4);
         int var6 = AddonBoryaState.mainBagLimit(var4);
         int var7 = countInBag(var4, var0x -> var0x.method_57826(class_9334.field_50075) && !var0x.method_31574(class_1802.field_8511));
         int var8 = countInBag(var4, var0x -> var0x.method_31574(class_1802.field_8810));
         AddonSpeech.speakExact(
            var0,
            "в мешке занято " + var10 + " из " + var6 + " слотов (еды: " + var7 + ", факелов: " + var8 + "). нажми Shift+ПКМ чтобы глянуть!",
            "спокойно",
            9,
            (String)null,
            var1.method_33571()
         );
      }
   }

   private static void replyCount(BoryaEntity var0, class_3222 var1, int var2, String var3) {
      if (var2 > 0) {
         AddonSpeech.speakExact(
            var0, "у меня с собой " + var2 + " " + var3 + "! если надо, просто скажи «дай»!", "радость", 9, (String)null, var1.method_33571()
         );
      } else {
         AddonSpeech.speakExact(var0, "у меня сейчас вообще нет " + var3 + "!", "вопрос", 8, (String)null, var1.method_33571());
      }
   }

   private static void handleGearQuestion(BoryaEntity var0, class_3222 var1) {
      int var2 = 0;

      for (class_1304 var6 : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
         if (!var0.method_6118(var6).method_7960()) {
            var2++;
         }
      }

      class_1799 var7 = var0.method_6047();
      String var8 = var7.method_7960() ? "в лапах пусто" : "в лапах держу " + var7.method_7964().getString();
      String var9 = var2 == 4 ? "фулл-броня на мне" : (var2 == 0 ? "брони на мне нет" : "брони надето " + var2 + "/4");
      AddonSpeech.speakExact(var0, var9 + ", а " + var8 + "!", "спокойно", 9, (String)null, var1.method_33571());
   }

   private static void handleDangerScanQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      List var3 = var1.method_8390(
         class_1308.class, var0.method_5829().method_1009(22.0, 8.0, 22.0), var0x -> var0x.method_5805() && var0x instanceof class_1569
      );
      if (var3.isEmpty()) {
         AddonSpeech.speakExact(var0, "проверил округу: чисто! ни одного врага в радиусе 22 блоков!", "радость", 9, (String)null, var2.method_33571());
      } else {
         class_1308 var4 = (class_1308)var3.get(0);
         double var5 = var0.method_5858(var4);

         for (class_1308 var8 : var3) {
            double var9 = var0.method_5858(var8);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }

         int var11 = (int)Math.round(Math.sqrt(var5));
         String var12 = monsterRuName(var4);
         var0.eyes().смотреть(var4.method_33571(), false);
         AddonSpeech.speakExact(
            var0,
            "осторожно! рядом врагов: " + var3.size() + ", ближе всего " + var12 + " в " + var11 + " блоках!",
            "испуг",
            15,
            (String)null,
            var4.method_33571()
         );
      }
   }

   private static void handleTodayStoryQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      long var3 = var1.method_8532() / 24000L + 1L;
      int var5 = AddonBoryaState.countOccupiedSlots(var0.bag());
      boolean var6 = var0.дом().дом() != null && TargetedMineLogic.isNearHome(var0, var0.method_24515());
      String var7 = var6 ? "присматривал за домом и грелся у печки" : "бродил по округе и смотрел чтобы криперы не лезли";
      speakFrom(
         var0,
         "today_story",
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("да так, день " + var3 + " проходит спокойно. " + var7 + ", ждал тебя", "спокойно", 4, (String)null),
            new BoryaChatTriggers.Reply("да по мелочи: " + var7 + ", проверил мешок, там " + var5 + " слотов занято. а ты че делал?", "вопрос", 9, (String)null),
            new BoryaChatTriggers.Reply("важными кошачьими делами занимался! " + var7 + " и думал про рыбу", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("да ничего особенного. приглядывал за хозяйством, гонял скуку. куда пойдём?", "спокойно", 9, (String)null),
            new BoryaChatTriggers.Reply("выспался, размял лапы, " + var7 + ". в общем, жил лучшую кошачью жизнь", "радость", 4, (String)null)
         },
         var2.method_33571()
      );
   }

   private static void handleWhatDoYouWantQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      double var3 = var0.meters().value("сытость");
      double var5 = var0.meters().value("энергия");
      if (var3 < 5.5) {
         speakFrom(
            var0,
            "want_hungry",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("честно? рыбы бы. жареной, а лучше две. живот уже урчит", "вопрос", 4, (String)null),
               new BoryaChatTriggers.Reply("поесть бы чего нибудь вкусного. например карася или лосося", "вопрос", 4, (String)null),
               new BoryaChatTriggers.Reply("рыбки хочу. прямо сейчас. ну или хоть морковки", "ворчит", 3, (String)null)
            },
            var2.method_33571()
         );
      } else if (var5 < 4.5) {
         speakFrom(
            var0,
            "want_sleepy",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("поспать бы часиков двенадцать. лапы уже гудят", "спокойно", 3, (String)null),
               new BoryaChatTriggers.Reply("кровать хочу. и чтобы никто не будил до утра", "спокойно", 4, (String)null)
            },
            var2.method_33571()
         );
      } else if (var1.method_8419()) {
         speakFrom(
            var0,
            "want_dry",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("чтобы дождь кончился. и рыбки. желательно в сухом доме у печки", "ворчит", 14, (String)null),
               new BoryaChatTriggers.Reply("зонтик хочу. ну или просто сидеть под крышей пока эта вода не закончится", "ворчит", 3, (String)null)
            },
            var2.method_33571()
         );
      } else {
         speakFrom(
            var0,
            "want_general",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("рыбки бы. ну или поспать. лучше рыбки", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("честно? жареного лосося. и потом можно куда нибудь сходить", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("порыбачить бы у речки. или в шахту за блестяшками. но рыба на первом месте", "радость", 9, (String)null),
               new BoryaChatTriggers.Reply("хочу чтобы криперы пропали и кто нибудь угостил меня карасём", "спокойно", 4, (String)null),
               new BoryaChatTriggers.Reply("да просто побродить вдвоём. ну и если есть рыба, я не откажусь", "спокойно", 9, (String)null)
            },
            var2.method_33571()
         );
      }
   }

   private static void handleDreamsQuestion(BoryaEntity var0, class_3222 var1) {
      speakFrom(
         var0,
         "dreams_only",
         new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("снилось что на меня напал гигантский карась. я еле отбился", "испуг", 6, (String)null),
            new BoryaChatTriggers.Reply("снилась целая гора жареного лосося. проснулся, а её нет. обидно", "ворчит", 12, (String)null),
            new BoryaChatTriggers.Reply("снилось что я нашёл целый сундук алмазов, а крипер стоял рядом и молчал. странный сон", "спокойно", 3, (String)null),
            new BoryaChatTriggers.Reply("снилось что я летал, а потом плюхнулся в воду. кошмар, аж лапой дёрнул", "испуг", 16, (String)null),
            new BoryaChatTriggers.Reply("что-то про рыбу. мне вообще почти всегда рыба снится, если честно", "радость", 4, (String)null),
            new BoryaChatTriggers.Reply("не помню точно, но что-то тёплое и вкусное. вроде я спал прямо на печке", "спокойно", 4, (String)null)
         },
         var1.method_33571()
      );
   }

   private static void handleLiveWeatherQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      boolean var5 = hasWordStem(var4, "дожд", "ливн", "гроз", "гром", "молн");
      boolean var6 = hasWordStem(var4, "снег", "снеж", "мороз", "холод");
      boolean var7 = hasWordStem(var4, "солнц", "солныш");
      long var8 = var1.method_8532() % 24000L;
      boolean var10 = var8 >= 13000L && var8 < 23000L;
      if (var6) {
         speakFrom(
            var0,
            "weather_snow",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("в снегу лапы мёрзнут. зато снежки прикольные, если не в меня", "спокойно", 3, (String)null),
               new BoryaChatTriggers.Reply("холодрыга. хорошо хоть шубка пушистая, но у печки всё равно лучше", "ворчит", 12, (String)null),
               new BoryaChatTriggers.Reply("снег красивый, пока не налипнет на хвост", "спокойно", 4, (String)null)
            },
            var2.method_33571()
         );
      } else if (!var5 && !var1.method_8419()) {
         if (var7) {
            if (var10) {
               speakFrom(
                  var0,
                  "weather_sun_night",
                  new BoryaChatTriggers.Reply[]{
                     new BoryaChatTriggers.Reply("какое солнце, ночь на дворе. там луна вообще-то", "вопрос", 3, (String)null),
                     new BoryaChatTriggers.Reply("солнце давно село. сейчас луна светит, да и мобы уже вылезли", "спокойно", 15, (String)null)
                  },
                  var2.method_33571()
               );
            } else {
               speakFrom(
                  var0,
                  "weather_sun_day",
                  new BoryaChatTriggers.Reply[]{
                     new BoryaChatTriggers.Reply("ага, греет классно. прямо на траве развалиться хочется", "радость", 4, (String)null),
                     new BoryaChatTriggers.Reply("да, яркое. аж щурюсь, зато шерсть сухая и тепло", "радость", 9, (String)null),
                     new BoryaChatTriggers.Reply("солнышко кайф. вот бы всегда так, без этого дождя", "радость", 4, (String)null),
                     new BoryaChatTriggers.Reply("красивое, да. самое то побродить куда нибудь", "радость", 9, (String)null)
                  },
                  var2.method_33571()
               );
            }
         } else if (var10) {
            AddonSpeech.speakExact(var0, "на улице ночь, звёзды и тихо. ну, пока крипер не зашипит", "спокойно", 4, (String)null, var2.method_33571());
         } else {
            AddonSpeech.speakExact(var0, "погода норм, сухо и солнышко. мне подходит", "радость", 9, (String)null, var2.method_33571());
         }
      } else if (var1.method_8419()) {
         if (var7) {
            speakFrom(
               var0,
               "weather_sun_in_rain",
               new BoryaChatTriggers.Reply[]{
                  new BoryaChatTriggers.Reply("какое солнце, там дождь льёт. ты издеваешься?", "ворчит", 3, (String)null),
                  new BoryaChatTriggers.Reply("да какое солнце, одни тучи и вода сверху. не смешно", "ворчит", 14, (String)null)
               },
               var2.method_33571()
            );
            return;
         }

         speakFrom(
            var0,
            "weather_rain_now",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("дождь! обожаю мля. был сухой кот, будет мокрый кот", "ворчит", 14, (String)null),
               new BoryaChatTriggers.Reply("опять кто-то наверху воду разлил и не извинился. я под крышу", "ворчит", 3, (String)null),
               new BoryaChatTriggers.Reply("капец, ну почему опять дождь. а зонтик мне никто не купил", "ворчит", 13, (String)null),
               new BoryaChatTriggers.Reply("мокрое безобразие. сижу тут и на улицу ни лапой", "злой", 14, (String)null),
               new BoryaChatTriggers.Reply("да блин, только шерсть высохла. ненавижу дождь", "ворчит", 12, (String)null)
            },
            var2.method_33571()
         );
      } else {
         speakFrom(
            var0,
            "weather_rain_dry",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("тьфу-тьфу, пока сухо вроде. не накаркай!", "испуг", 15, (String)null),
               new BoryaChatTriggers.Reply("где дождь? не пугай меня так, я только высох", "вопрос", 3, (String)null)
            },
            var2.method_33571()
         );
      }
   }

   private static void handleFishTalk(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      class_1799 var3 = var2.method_6047();
      boolean var4 = var3.method_31574(class_1802.field_8429)
         || var3.method_31574(class_1802.field_8373)
         || var3.method_31574(class_1802.field_8209)
         || var3.method_31574(class_1802.field_8509)
         || var3.method_31574(class_1802.field_8846);
      var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.7F, 1.15F);
      if (var4) {
         speakFrom(
            var0,
            "fish_seen",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("О! у тебя реально рыба в руках! давай сюда скорее!", "радость", 6, "CELEBRATE_HOP"),
               new BoryaChatTriggers.Reply("я вижу рыбу! ну дай, не дразни кота!", "радость", 4, "CELEBRATE_HOP"),
               new BoryaChatTriggers.Reply("рыбка!! всё, я официально самый послушный кот на свете, давай!", "радость", 9, "CELEBRATE_HOP")
            },
            var2.method_33571()
         );
      } else {
         speakFrom(
            var0,
            "fish_crave",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("ДА! рыбу! где она, показывай", "радость", 6, "CELEBRATE_HOP"),
               new BoryaChatTriggers.Reply("рыбку всегда хочу. это вообще не обсуждается", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("ну да, рыбу. дашь или просто дразнишь кота?", "вопрос", 3, (String)null),
               new BoryaChatTriggers.Reply("ты специально про рыбу говоришь чтобы я слюни пустил?", "ворчит", 3, (String)null),
               new BoryaChatTriggers.Reply("карася бы сейчас жареного, эх, мечты", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("рыба это святое. если есть лишняя, я тут прямо перед тобой", "радость", 4, (String)null)
            },
            var2.method_33571()
         );
      }
   }

   private static void handleNudgeGo(BoryaEntity var0, class_3222 var1) {
      if (!AddonBoryaState.hasAnyOrder(var0) && !var0.switched("ходить за мной")) {
         speakFrom(
            var0,
            "nudge_idle",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("куда идти то? скажи точно: за мной, домой, за деревом или в шахту", "вопрос", 8, (String)null),
               new BoryaChatTriggers.Reply("так скажи куда именно, я ж мысли не читаю", "вопрос", 3, (String)null),
               new BoryaChatTriggers.Reply("а куда? если за тобой, просто скажи «пошли за мной»", "вопрос", 4, (String)null)
            },
            var1.method_33571()
         );
      } else {
         speakFrom(
            var0,
            "nudge_busy",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("да иду я, иду! не торопи кота", "ворчит", 3, (String)null),
               new BoryaChatTriggers.Reply("уже двигаюсь, чего подгоняешь", "спокойно", 4, (String)null)
            },
            var1.method_33571()
         );
      }
   }

   private static void handleShortOkReply(BoryaEntity var0, class_3222 var1, boolean var2) {
      if (var2) {
         speakFrom(
            var0,
            "short_ok_q",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("че «ок» то? я ж по делу говорю", "вопрос", 3, (String)null),
               new BoryaChatTriggers.Reply("ну а чё ты так на меня смотришь? нормально же сказал", "спокойно", 4, (String)null),
               new BoryaChatTriggers.Reply("да ладно тебе, всё норм. о чём дальше?", "спокойно", 9, (String)null),
               new BoryaChatTriggers.Reply("ну да, как-то так. не спорь с котом", "радость", 4, (String)null)
            },
            var1.method_33571()
         );
      } else {
         speakFrom(
            var0,
            "short_ok",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("угу, замётано", "спокойно", 9, (String)null),
               new BoryaChatTriggers.Reply("ну и ладненько", "спокойно", 4, (String)null),
               new BoryaChatTriggers.Reply("добро. если чё надо, зови", "спокойно", 9, (String)null),
               new BoryaChatTriggers.Reply("пойдёт", "спокойно", 4, (String)null)
            },
            var1.method_33571()
         );
      }
   }

   private static void handleWhatDoingQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
      String var4;
      if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.SORT_CHESTS)) {
         var4 = "навожу идеальный порядок в сундуках!";
      } else if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)) {
         var4 = "добываю то, что ты попросил (" + (var3.targetedMineLabel != null ? var3.targetedMineLabel : "блоки") + ")!";
      } else if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.FISH)) {
         var4 = "рыбачу у бережка, жду клёв!";
      } else if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.GARDEN)) {
         var4 = "работаю на огороде!";
      } else if (AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.HERD)) {
         var4 = "ухаживаю за животными!";
      } else if (var0.method_5968() != null) {
         class_1308 var6;
         if (var0.method_5968() instanceof class_1308 var7) {
            var6 = var7;
         } else {
            var6 = null;
         }

         var4 = "дерусь с " + monsterRuName(var6) + "!";
      } else if (var0.switched("ходить за мной")) {
         var4 = "бегу за тобой и прикрываю спину!";
      } else {
         var4 = "просто отдыхаю и осматриваюсь! если есть дело, скажи!";
      }

      AddonSpeech.speakExact(var0, "сейчас " + var4, "спокойно", 9, (String)null, var2.method_33571());
   }

   private static void handleRpsMove(BoryaEntity var0, class_3222 var1, String var2) {
      String[] var3 = new String[]{"камень", "ножницы", "бумага"};
      String var4 = var3[RNG.nextInt(3)];
      String var5;
      byte var6;
      if (var2.equals(var4)) {
         var5 = "ничья! давай ещё разок!";
         var6 = 6;
      } else if (var2.equals("камень") && var4.equals("ножницы")
         || var2.equals("ножницы") && var4.equals("бумага")
         || var2.equals("бумага") && var4.equals("камень")) {
         var5 = "эх, ты выиграл! поздравляю, друг!";
         var6 = 9;
      } else {
         var5 = "ХА! я победил! кошачья реакция решает!";
         var6 = 4;
      }

      AddonSpeech.speakExact(var0, "у меня " + var4.toUpperCase(Locale.ROOT) + "! " + var5, "радость", var6, "CELEBRATE_HOP", var1.method_33571());
   }

   private static void handleSmartQuestionFallback(BoryaEntity var0, class_3222 var1, String var2, String[] var3, boolean var4, boolean var5) {
      ChatLogicHelper.handleFallback(var0, var1, var2, var3, var4, var5);
   }

   private static void handleLookBehindPrankOrSave(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      float var3 = var0.method_5791();
      float var4 = class_3532.method_15393(var3 + 180.0F);
      double var5 = Math.toRadians(var4);
      class_243 var7 = new class_243(-Math.sin(var5), 0.0, Math.cos(var5));
      class_243 var8 = var0.method_33571().method_1019(var7.method_1021(5.5));
      var0.method_36456(var4);
      var0.method_5636(var4);
      var0.method_5847(var4);
      var0.method_5988().method_6230(var8.field_1352, var8.field_1351, var8.field_1350, 180.0F, 40.0F);
      var0.eyes().вздрогнуть(var8, 45);
      List var9 = var1.method_8390(
         class_1308.class,
         var0.method_5829().method_1009(14.0, 5.0, 14.0),
         var1x -> var1x.method_5805() && var1x instanceof class_1569 && var0.method_6057(var1x)
      );
      class_1308 var10 = null;
      double var11 = Double.MAX_VALUE;

      for (class_1308 var14 : var9) {
         double var15 = var14.method_5858(var0);
         if (var15 < var11) {
            var11 = var15;
            var10 = var14;
         }
      }

      if (var10 != null) {
         String var17 = monsterRuName(var10);
         if (CoreBugFixHooks.canBoryaFight()) {
            var0.method_5980(var10);
         }

         var0.eyes().вздрогнуть(var10.method_33571(), 55);
         var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.85F, 1.1F);
         BoryaChatTriggers.Reply[] var19 = new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("ОЙ!! реально " + var17 + " прямо сзади! спасибо что предупредил, друг!", "испуг", 6, (String)null),
            new BoryaChatTriggers.Reply("ВОТ ЭТО ДА, там правда " + var17 + "! спасибо огромное, спас мне хвост!", "радость", 6, (String)null),
            new BoryaChatTriggers.Reply("УХ ТЫ! " + var17 + " подкрался! спасибо, щас я с ним разберусь!", "злой", 11, (String)null),
            new BoryaChatTriggers.Reply("ААА, " + var17 + "! спасибо что крикнул, я бы не заметил!", "испуг", 16, (String)null),
            new BoryaChatTriggers.Reply("ТОЧНО, " + var17 + "! ну ты глазастый, спасибо тебе!", "радость", 9, (String)null),
            new BoryaChatTriggers.Reply("офигеть, прямо за спиной " + var17 + "! спасибо напарник!", "радость", 6, (String)null)
         };
         speakFrom(var0, "behind_real", var19, var10.method_33571());
      } else {
         var1.method_14199(class_2398.field_11231, var0.method_23317(), var0.method_23318() + 1.5, var0.method_23321(), 4, 0.3, 0.25, 0.3, 0.02);
         var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.8F, 0.72F);
         BoryaChatTriggers.Reply[] var18 = new BoryaChatTriggers.Reply[]{
            new BoryaChatTriggers.Reply("эй, там же никого нет! почему ты меня обманываешь?!", "ворчит", 13, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("я аж подпрыгнул! зачем ты меня пугаешь, там пусто!", "злой", 14, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("очень смешно! я чуть инфаркт не схватил, зачем обманываешь кота?!", "ворчит", 13, (String)null),
            new BoryaChatTriggers.Reply("никого там нет! ты специально меня разыгрываешь, да?", "ворчит", 7, (String)null),
            new BoryaChatTriggers.Reply("фу так шутить! у меня аж шерсть дыбом встала, а там воздух!", "злой", 13, "SHOCK_BACK"),
            new BoryaChatTriggers.Reply("там пусто! почему ты меня обманываешь?! у кота сердце не железное!", "ворчит", 13, (String)null),
            new BoryaChatTriggers.Reply("эй! я обернулся, а там ни души! не смей больше так пугать!", "злой", 14, (String)null),
            new BoryaChatTriggers.Reply("ну вот, опять повёлся! зачем ты меня обманываешь, хитрюга?!", "ворчит", 13, (String)null)
         };
         speakFrom(var0, "behind_prank", var18, var2.method_33571());
      }
   }

   private static void handleScenicView(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      class_243 var3 = var2.method_33571().method_1019(var2.method_5720().method_1021(16.0));
      var0.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 35.0F, 35.0F);
      var0.eyes().разглядывать(var3, 75);
      long var4 = var1.method_8532() % 24000L;
      if (var1.method_8419()) {
         speakFrom(
            var0,
            "view_rain",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("красиво конечно, только мокро! лучше любоваться под крышей", "спокойно", 4, (String)null),
               new BoryaChatTriggers.Reply("атмосферно как! жаль только дождик на нос капает", "спокойно", 3, (String)null),
               new BoryaChatTriggers.Reply("да, вид шикарный, даже дождь его не портит", "радость", 9, (String)null)
            },
            var3
         );
      } else if (var4 >= 11500L && var4 <= 13800L) {
         speakFrom(
            var0,
            "view_sunset",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("вау, какой закат! небо прямо золотое!", "радость", 9, (String)null),
               new BoryaChatTriggers.Reply("и правда прекрасный вид! обожаю смотреть на закат вдвоём", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("красотища какая! жалко только скоро ночь и мобы полезут", "спокойно", 9, (String)null)
            },
            var3
         );
      } else if (var4 > 13800L && var4 < 22500L) {
         speakFrom(
            var0,
            "view_night",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("звёздное небо просто космос! но на всякий случай смотрю по сторонам", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("луна так красиво светит! прямо романтика", "радость", 9, (String)null),
               new BoryaChatTriggers.Reply("ночной вид шикарный! хорошо что мы вместе", "спокойно", 9, (String)null)
            },
            var3
         );
      } else {
         speakFrom(
            var0,
            "view_day",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("ух ты, реально прекрасный вид! тут бы домик построить!", "радость", 9, "CELEBRATE_HOP"),
               new BoryaChatTriggers.Reply("красота какая! можно я тут посижу и просто посмотрю?", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("да, пейзаж просто обалденный! глаз не оторвать", "радость", 9, (String)null),
               new BoryaChatTriggers.Reply("обожаю такие места! свежий воздух и простор!", "радость", 9, (String)null),
               new BoryaChatTriggers.Reply("вау! реально как на картинке! классное место мы нашли", "радость", 6, (String)null),
               new BoryaChatTriggers.Reply("мрр, прямо душа радуется на такое смотреть!", "радость", 4, (String)null)
            },
            var3
         );
      }
   }

   private static void handleStatusCheck(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      int var4 = Math.round(var0.method_6032());
      int var5 = Math.round(var0.method_6063());
      double var6 = var0.meters().value("сытость");
      double var8 = var0.meters().value("энергия");
      AddonSkillsData var10 = AddonSkillsData.get(var1.method_8503());
      int var11 = var10 != null ? var10.creeperPenalties : 0;
      if (var3.contains("голод") || var3.contains("есть")) {
         long var16 = Math.round(Math.max(0.0, Math.min(10.0, var6)) * 10.0);
         String var17 = var6 < 4.5
            ? "честно, живот уже урчит (сытость " + var16 + "%)! от рыбки не откажусь!"
            : "я сыт и доволен (сытость " + var16 + "%)! спасибо что спросил!";
         AddonSpeech.speakExact(var0, var17, "радость", 4, (String)null, var2.method_33571());
      } else if (var3.contains("устал") || var3.contains("спат")) {
         long var15 = Math.round(Math.max(0.0, Math.min(10.0, var8)) * 10.0);
         String var14 = var8 < 4.5
            ? "немного выдохся (энергия " + var15 + "%), скоро бы вздремнуть!"
            : "неа, бодрячком (энергия " + var15 + "%)! готов бежать дальше!";
         AddonSpeech.speakExact(var0, var14, "спокойно", 9, (String)null, var2.method_33571());
      } else if (!var3.contains("злиш") && !var3.contains("обидел")) {
         if (var4 < var5 * 0.55F) {
            AddonSpeech.speakExact(
               var0, "честно? немного потрёпан (" + var4 + "/" + var5 + " хп), но держусь бодрячком!", "ворчит", 12, (String)null, var2.method_33571()
            );
         } else if (var6 < 3.8) {
            AddonSpeech.speakExact(var0, "всё супер, только живот урчит! не откажусь от рыбки или вкусняшки", "вопрос", 4, (String)null, var2.method_33571());
         } else if (var8 < 3.5) {
            AddonSpeech.speakExact(var0, "дела нормально, но глаза уже слипаются, скоро бы поспать", "спокойно", 3, (String)null, var2.method_33571());
         } else if (var11 > 0 && RNG.nextFloat() < 0.3F) {
            AddonSpeech.speakExact(
               var0,
               "у меня всё отлично (" + var4 + "/" + var5 + " хп), только штрафов за криперов: " + var11 + "!",
               "спокойно",
               3,
               (String)null,
               var2.method_33571()
            );
         } else {
            speakFrom(
               var0,
               "status_good",
               new BoryaChatTriggers.Reply[]{
                  new BoryaChatTriggers.Reply(
                     "отлично (" + var4 + "/" + var5 + " хп)! полон сил, хвост трубой, готов к приключениям!", "радость", 9, "CELEBRATE_HOP"
                  ),
                  new BoryaChatTriggers.Reply("у меня всё супер! рядом с тобой всегда классное настроение", "радость", 4, (String)null),
                  new BoryaChatTriggers.Reply("бодрячком! хп полное, лапы размяты, куда рванём?", "радость", 9, (String)null),
                  new BoryaChatTriggers.Reply("лучше всех! приключения и отличный друг рядом", "радость", 9, (String)null),
                  new BoryaChatTriggers.Reply("всё шикарно! а у тебя самого как дела?", "вопрос", 9, (String)null)
               },
               var2.method_33571()
            );
         }
      } else {
         String var12 = var0.злится() ? "немного ворчу, но на тебя долго злиться не могу!" : "неа, у меня отличное настроение! я вообще не в обиде!";
         AddonSpeech.speakExact(var0, var12, "спокойно", 4, (String)null, var2.method_33571());
      }
   }

   private static void handlePenaltyQuestion(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      AddonSkillsData var3 = AddonSkillsData.get(var1.method_8503());
      int var4 = var3 != null ? var3.creeperPenalties : 0;
      if (var4 == 0) {
         speakFrom(
            var0,
            "fines_zero",
            new BoryaChatTriggers.Reply[]{
               new BoryaChatTriggers.Reply("у меня ноль штрафов! ни один крипер не прошёл, горжусь собой!", "радость", 9, "CELEBRATE_HOP"),
               new BoryaChatTriggers.Reply("чистая репутация, ноль штрафов! криперы меня за километр обходят!", "радость", 4, (String)null),
               new BoryaChatTriggers.Reply("пока ни одного штрафа! надеюсь так и останется", "спокойно", 9, (String)null)
            },
            var2.method_33571()
         );
      } else {
         AddonSpeech.speakExact(
            var0,
            "ой не напоминай! у меня уже штрафов: " + var4 + "! но клянусь, больше ни одного крипера не пропущу!",
            "ворчит",
            13,
            (String)null,
            var2.method_33571()
         );
      }
   }

   private static int countInBag(class_1263 var0, Predicate<class_1799> var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var1.test(var4)) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static String monsterRuName(class_1308 var0) {
      if (var0 == null) {
         return "монстром";
      } else if (var0 instanceof class_1548) {
         return "крипер";
      } else if (var0 instanceof class_1551) {
         return "утопленник";
      } else if (var0 instanceof class_1642) {
         return "зомби";
      } else if (var0 instanceof class_1613) {
         return "скелет";
      } else if (var0 instanceof class_1628) {
         return "паук";
      } else if (var0 instanceof class_1560) {
         return "эндермен";
      } else if (var0 instanceof class_1640) {
         return "ведьма";
      } else if (var0 instanceof class_1593) {
         return "фантом";
      } else if (var0 instanceof class_1604) {
         return "разбойник";
      } else if (var0 instanceof class_1545) {
         return "ифрит";
      } else {
         return var0 instanceof class_1621 ? "слизень" : "монстр";
      }
   }

   private static void speakFrom(BoryaEntity var0, String var1, BoryaChatTriggers.Reply[] var2, class_243 var3) {
      if (var2 != null && var2.length != 0) {
         Map var4 = BAGS.computeIfAbsent(var0.method_5667(), var0x -> new HashMap<>());
         List var5 = var4.computeIfAbsent(var1, var0x -> new ArrayList());
         if (var5.isEmpty()) {
            for (int var6 = 0; var6 < var2.length; var6++) {
               var5.add(var6);
            }

            Collections.shuffle(var5, RNG);
         }

         BoryaChatTriggers.Reply var7 = var2[var5.remove(var5.size() - 1)];
         AddonSpeech.speakExact(var0, var7.text, var7.mood, var7.trick, var7.move, var3);
      }
   }

   private static BoryaEntity findNearestAwakeBorya(class_3218 var0, class_3222 var1, double var2) {
      BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
      return var4 != null && var4.method_5805() && !var4.вОбмороке() && !var4.method_6113() ? var4 : null;
   }

   private static String normalize(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е');
      StringBuilder var2 = new StringBuilder(var1.length());
      boolean var3 = true;
      int var4 = 0;

      while (var4 < var1.length()) {
         char var5 = var1.charAt(var4);
         if (Character.isLetterOrDigit(var5)) {
            int var6 = var4 + 1;

            while (var6 < var1.length() && var1.charAt(var6) == var5) {
               var6++;
            }

            int var7 = var6 - var4;
            if (var7 >= 3 && Character.isLetter(var5)) {
               var2.append(var5);
            } else {
               for (int var8 = 0; var8 < var7; var8++) {
                  var2.append(var5);
               }
            }

            var3 = false;
            var4 = var6;
         } else {
            if (!var3) {
               var2.append(' ');
               var3 = true;
            }

            var4++;
         }
      }

      return var2.toString().trim();
   }

   private static String canonicalizeColloquial(String[] var0) {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var2 > 0) {
            var1.append(' ');
         }

         switch (var0[var2]) {
            case "че":
            case "чо":
            case "шо":
               var1.append("что");
               break;
            case "ща":
            case "щас":
               var1.append("сейчас");
               break;
            case "спс":
            case "пасиб":
            case "пасибки":
            case "спасиба":
               var1.append("спасибо");
               break;
            case "прив":
            case "прв":
            case "приветик":
               var1.append("привет");
               break;
            case "норм":
            case "нормас":
            case "нормуль":
               var1.append("нормально");
               break;
            case "седня":
            case "севодня":
               var1.append("сегодня");
               break;
            case "быру":
            case "ырбу":
               var1.append("рыбу");
               break;
            default:
               var1.append(var0[var2]);
         }
      }

      return var1.toString();
   }

   private static boolean matchesAny(String var0, String[] var1, String[] var2, String[] var3) {
      return scoreMatch(var0, var1, var2, var3) > 0;
   }

   private static int scoreMatch(String var0, String[] var1, String[] var2, String[] var3) {
      return ChatLogicHelper.scoreMatch(var0, var1, var2, var3);
   }

   private static boolean hasWordStem(String[] var0, String... var1) {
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

   private static boolean looksLikeQuestion(String[] var0) {
      if (var0.length == 0) {
         return false;
      }

      for (int var1 = 0; var1 < Math.min(2, var0.length); var1++) {
         String var2 = var0[var1];
         if (var2.startsWith("почем")
            || var2.startsWith("зачем")
            || var2.equals("где")
            || var2.equals("куда")
            || var2.equals("когда")
            || var2.equals("кто")
            || var2.equals("что")
            || var2.equals("че")
            || var2.equals("чо")
            || var2.equals("шо")
            || var2.equals("чего")
            || var2.equals("чем")
            || var2.equals("как")
            || var2.equals("можно")
            || var2.startsWith("умееш")
            || var2.startsWith("будеш")
            || var2.startsWith("знаеш")
            || var2.startsWith("можеш")
            || var2.startsWith("хочеш")
            || var2.startsWith("любиш")
            || var2.startsWith("видиш")
            || var2.startsWith("слышиш")
            || var2.startsWith("помниш")
            || var2.startsWith("думаеш")
            || var2.equals("какой")
            || var2.equals("какая")
            || var2.equals("какие")
            || var2.equals("сколько")
            || var2.equals("правда")
            || var2.equals("реально")) {
            return true;
         }
      }

      return false;
   }

   private record Reply(String text, String mood, int trick, String move) {
   }

   private record Topic(String id, String[] phrases, String[] stems, boolean heartFx, boolean purrFx, BoryaChatTriggers.Reply[] replies) {
   }
}
