package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.class_243;

public final class AddonSpeech {
   private static final Map<UUID, Map<AddonSpeech.Group, List<Integer>>> SHUFFLE_BAGS = new ConcurrentHashMap<>();
   private static final Map<UUID, Map<AddonSpeech.Group, Integer>> LAST_INDEX = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();

   private AddonSpeech() {
   }

   public static void clearAll() {
      SHUFFLE_BAGS.clear();
      LAST_INDEX.clear();
   }

   public static AddonSpeech.Line next(BoryaEntity var0, AddonSpeech.Group var1) {
      Map var2 = SHUFFLE_BAGS.computeIfAbsent(var0.method_5667(), var0x -> new HashMap<>());
      Map var3 = LAST_INDEX.computeIfAbsent(var0.method_5667(), var0x -> new HashMap<>());
      List var4 = var2.computeIfAbsent(var1, var0x -> new ArrayList());
      if (var4.isEmpty()) {
         for (int var5 = 0; var5 < var1.lines.length; var5++) {
            var4.add(var5);
         }

         Collections.shuffle(var4, RNG);
         Integer var6 = (Integer)var3.get(var1);
         if (var6 != null && var4.size() > 1 && ((Integer)var4.get(var4.size() - 1)).equals(var6)) {
            Collections.swap(var4, 0, var4.size() - 1);
         }
      }

      int var7 = (Integer)var4.remove(var4.size() - 1);
      var3.put(var1, var7);
      return var1.lines[var7];
   }

   public static void speak(BoryaEntity var0, AddonSpeech.Group var1, class_243 var2, boolean var3, long var4) {
      if (var0 != null && var0.method_5805() && !var0.method_6113() && !var0.вОбмороке()) {
         if (!CoreBugFixHooks.shouldMuteScriptedSpeech()) {
            long var6 = var0.method_37908().method_8510();
            AddonBoryaState.Data var8 = AddonBoryaState.of(var0);
            if (var3 || var6 >= var8.nextBubbleTick && !var0.bubble().говорит()) {
               var8.nextBubbleTick = var6 + var4;
               AddonSpeech.Line var9 = next(var0, var1);
               if (var3 && var0.bubble().говорит() && !CoreBugFixHooks.wouldBlockScriptedSpeech(var0, var9.text)) {
                  var0.bubble().замолчать();
               }

               var0.bubble().сказать(var9.text, var9.voiceMood);
               if (var9.eyeTrick > 0) {
                  float var10 = Math.max(2.6F, Bubble.секунд(var9.text) + 0.9F);
                  var0.eyes().лицоРеплики(var9.eyeTrick, var10);
               }

               if (var9.move != null && var2 != null && !ElytraFlightHelper.isFlying(var0)) {
                  AddonReactTask.queue(var0, var9.move, var2, var9.eyeTrick);
               } else if (var2 != null && !ElytraFlightHelper.isFlying(var0)) {
                  var0.eyes().разглядывать(var2, 55);
               }
            }
         }
      }
   }

   public static void speakExact(BoryaEntity var0, String var1, String var2, int var3, String var4, class_243 var5) {
      if (var0 != null && var1 != null && !var1.isBlank() && var0.method_5805() && !var0.method_6113() && !var0.вОбмороке()) {
         if (!CoreBugFixHooks.shouldMuteScriptedSpeech()) {
            if (var0.bubble().говорит() && !CoreBugFixHooks.wouldBlockScriptedSpeech(var0, var1)) {
               var0.bubble().замолчать();
            }

            var0.bubble().сказать(var1, var2);
            if (var3 > 0) {
               float var6 = Math.max(2.8F, Bubble.секунд(var1) + 0.9F);
               var0.eyes().лицоРеплики(var3, var6);
            }

            if (var4 != null && var5 != null && !ElytraFlightHelper.isFlying(var0)) {
               AddonReactTask.queue(var0, var4, var5, var3);
            } else if (var5 != null && !ElytraFlightHelper.isFlying(var0)) {
               var0.eyes().разглядывать(var5, 60);
            }
         }
      }
   }

   public enum Group {
      HERD_SCARED(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эй, она прямо на меня пялится. не пойду туда", "испуг", 16, "SHOCK_BACK"),
            new AddonSpeech.Line("стой, она сейчас боднёт! я лучше тут постою, понаблюдаю", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("ты ей прямо с рук еду даёшь? смелый. я пас", "вопрос", 15, "ORBIT_WATCH"),
            new AddonSpeech.Line("у неё глаза в разные стороны смотрят. жуткая штука", "испуг", 15, "SHOCK_BACK"),
            new AddonSpeech.Line("не, я не боюсь. просто дистанция нужна. метра три желательно", "спокойно", 10, "ORBIT_WATCH"),
            new AddonSpeech.Line("здоровая какая. копытом даст и я до спавна улечу", "испуг", 16, "SHOCK_BACK"),
            new AddonSpeech.Line("а она не кусается? ладно, я всё равно сбоку постою", "вопрос", 3, "ORBIT_WATCH")
         }
      ),
      HERD_IN_LOVE(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ой, смотри, сердечки полетели! миленько как", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("носиками трутся, лапочки какие", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ух ты, они подружились! щас малыш появится?", "вопрос", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("дал вкусняшку и сразу любовь. милота", "спокойно", 9, "ORBIT_WATCH"),
            new AddonSpeech.Line("ой как мило, аж самому помурчать захотелось", "радость", 4, "INSPECT_CROUCH"),
            new AddonSpeech.Line("смотрите не спугните их, у них тут сердечки", "спокойно", 3, "ORBIT_WATCH")
         }
      ),
      HERD_BABY_BORN(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ой какой миленький! смотри какой крошечный!", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ух ты, малыш! еле на ножках стоит, лапочка какая", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("какой хорошенький! можно я его тихонько поглажу?", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("глянь какой пушистый комочек! такой смешной", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("ой, кроха какая! смотри как за мамой семенит", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("вау, какой милый! давай его себе оставим, ладно?", "радость", 6, "CELEBRATE_HOP"),
            new AddonSpeech.Line("какой маленький! не подходи резко, а то испугается", "спокойно", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ой не могу, какие у него глазки! самый милый тут", "радость", 9, "INSPECT_CROUCH")
         }
      ),
      HERD_BABY_GREW_UP(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ого, он уже вырос! секунду назад крохой бегал!", "радость", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("ничего себе он вымахал! так быстро время летит", "испуг", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("эх, таким милым малышом был, а теперь уже важный взрослый", "спокойно", 12, "INSPECT_CROUCH"),
            new AddonSpeech.Line("чего он за секунду вырос а я всё такой же? нечестно", "ворчит", 13, "ORBIT_WATCH"),
            new AddonSpeech.Line("о, большой стал! но всё равно хороший", "радость", 9, "INSPECT_CROUCH")
         }
      ),
      HERD_EGG_LAID(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("погоди, курица просто оставила яйцо и пошла дальше?!", "вопрос", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ой, яичко! глянь какое аккуратное", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("эй, ты там кое что забыла! а, так и надо? смешные", "вопрос", 8, "INSPECT_CROUCH"),
            new AddonSpeech.Line("шлёп и готово. удобно она устроилась", "спокойно", 3, "ORBIT_WATCH")
         }
      ),
      HERD_SHEAR(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ты с неё всю шубу снял а ей вообще пофиг?!", "испуг", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("была пушистая, стала как сосиска лысая. бедняга", "ворчит", 7, "ORBIT_WATCH"),
            new AddonSpeech.Line("меня бы так постригли, я бы царапался. а эта молчит", "ворчит", 14, "ORBIT_WATCH"),
            new AddonSpeech.Line("о, мягкая какая. я бы на такой поспал", "радость", 9, "INSPECT_CROUCH")
         }
      ),
      HERD_MILK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("прямо в ведро?! я думал молоко просто в сундуках растёт", "испуг", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("тёплое прямо из коровы. фу. хотя молоко я люблю. сложный выбор", "ворчит", 3, "ORBIT_WATCH"),
            new AddonSpeech.Line("ооо молоко! оставь мне глоточек", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("и она тебя даже не пнула? везёт же", "вопрос", 8, "ORBIT_WATCH")
         }
      ),
      HERD_CURIOUS(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ага, коровам пшеницу, курам зёрна. вроде дошло", "спокойно", 3, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ладно, мелкие совсем не страшные. даже забавные", "радость", 9, "INSPECT_CROUCH"),
            new AddonSpeech.Line("хм, они реально бегут за тобой как хвосты", "вопрос", 6, "ORBIT_WATCH"),
            new AddonSpeech.Line("ну вроде не кусаются. ещё чуть чуть посмотрю и привыкну", "спокойно", 3, "ORBIT_WATCH"),
            new AddonSpeech.Line("овцы вообще безобидные. просто облака на ножках", "спокойно", 9, "INSPECT_CROUCH")
         }
      ),
      HERD_WORK_CHATTER(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("на, жуй, только палец не откуси", "спокойно", 9, (String)null),
            new AddonSpeech.Line("тихо тихо, я покормить пришёл, не бодайся", "спокойно", 3, (String)null),
            new AddonSpeech.Line("готово, ходи теперь лысая", "радость", 9, (String)null),
            new AddonSpeech.Line("всех проверил, в загоне порядок", "спокойно", 3, (String)null),
            new AddonSpeech.Line("подобрал всё что валялось", "спокойно", 9, (String)null),
            new AddonSpeech.Line("эй, куда разбрелись? обратно давайте", "ворчит", 15, (String)null)
         }
      ),
      GARDEN_CONFUSED(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ты закопал крошку в грязь и ждёшь еду? серьёзно?", "вопрос", 8, "INSPECT_CROUCH"),
            new AddonSpeech.Line("зачем ты ковыряешь траву кривой палкой?", "вопрос", 6, "ORBIT_WATCH"),
            new AddonSpeech.Line("и оно правда вылезет обратно? сказки какие то", "ворчит", 3, "INSPECT_CROUCH"),
            new AddonSpeech.Line("все лапы потом в земле будут. фу", "ворчит", 14, "ORBIT_WATCH"),
            new AddonSpeech.Line("ну ладно, посмотрю что из этого выйдет. если вообще выйдет", "спокойно", 8, "ORBIT_WATCH")
         }
      ),
      GARDEN_BONEMEAL_SHOCK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ААА ОНО ВЫРОСЛО ЗА СЕКУНДУ! что это за волшебный порошок?!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("нифига себе, прямо на глазах выпрыгнуло! вот это магия", "испуг", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("посыпал белым и сразу колос! крутая штука, дай ещё посмотреть", "радость", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("я не испугался. просто трава не должна так резко расти", "спокойно", 10, "ORBIT_WATCH")
         }
      ),
      GARDEN_GROW_SHOCK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ого. оно реально выросло! не соврал", "радость", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("сунул одно зерно, а вылез целый пучок. хитро", "радость", 6, "ORBIT_WATCH"),
            new AddonSpeech.Line("оно шевельнулось?! а, просто созрело. чуть сердце не встало", "испуг", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("вытащил морковку из грязи и будешь её есть? ну ок", "ворчит", 14, "ORBIT_WATCH"),
            new AddonSpeech.Line("прикольно. жёлтенькая уже, можно дёргать", "спокойно", 9, "INSPECT_CROUCH")
         }
      ),
      GARDEN_TREE_SHOCK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ААА ИЗ ПАЛКИ ВЫРОСЛО ДЕРЕВО! чуть не раздавило!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("саженец только что бахнул в огромный дуб! ты видел?!", "испуг", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("хорошо что я на нём не сидел. жуть какая", "испуг", 16, "SHOCK_BACK")
         }
      ),
      GARDEN_TRAMPLE(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эй! кто прыгал по грядкам? заново теперь копать", "ворчит", 14, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ну вот, раздавили. под ноги смотреть надо", "ворчит", 13, "INSPECT_CROUCH"),
            new AddonSpeech.Line("минус грядка. ну молодец, класс", "злой", 11, (String)null)
         }
      ),
      GARDEN_CURIOUS(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ааа, вода рядом нужна чтоб земля потемнела. понял", "радость", 3, "INSPECT_CROUCH"),
            new AddonSpeech.Line("по грядкам не скакать. ладно, постараюсь", "спокойно", 3, "ORBIT_WATCH"),
            new AddonSpeech.Line("сорвал и сразу новое зёрнышко туда. логично", "спокойно", 3, "INSPECT_CROUCH"),
            new AddonSpeech.Line("тут на грядках тихо, никто не взрывается. мне нравится", "спокойно", 9, "ORBIT_WATCH")
         }
      ),
      GARDEN_WORK_CHATTER(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("вот сюда. вроде ровно", "спокойно", 3, (String)null),
            new AddonSpeech.Line("спелая! забираю", "радость", 9, (String)null),
            new AddonSpeech.Line("ай, ягоды колючие! но вкусные зараза", "ворчит", 14, (String)null),
            new AddonSpeech.Line("скинул лишнее в сундук, а то мешок лопнет", "спокойно", 9, (String)null),
            new AddonSpeech.Line("ещё парочка и можно валяться", "спокойно", 3, (String)null)
         }
      ),
      GARDEN_EXP_THINK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("хм, а вот эту штуку можно посадить? щас проверю", "вопрос", 8, (String)null),
            new AddonSpeech.Line("интересно, если это закопать, вырастет чё нибудь?", "вопрос", 8, (String)null),
            new AddonSpeech.Line("а вдруг из этого дерево вылезет? дай попробую", "вопрос", 6, (String)null),
            new AddonSpeech.Line("раз картошка растёт, может и это приживётся", "вопрос", 3, (String)null)
         }
      ),
      GARDEN_EXP_FAIL_SAD(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эх блин. не сажается. жалко", "спокойно", 12, (String)null),
            new AddonSpeech.Line("не лезет в землю. ладно, запомню", "ворчит", 12, (String)null),
            new AddonSpeech.Line("просто лежит и всё. обидно, а я так надеялся", "спокойно", 13, (String)null),
            new AddonSpeech.Line("не вышло. зря только лапы измазал", "ворчит", 12, (String)null),
            new AddonSpeech.Line("не растёт. эх, а идея была гениальная", "спокойно", 12, (String)null)
         }
      ),
      GARDEN_FIRST_SEED_SUCCESS(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ОГО ПОЛУЧИЛОСЬ! реально посадилось!", "радость", 9, (String)null),
            new AddonSpeech.Line("есть! вот это точно растёт, запомнил", "радость", 9, (String)null),
            new AddonSpeech.Line("вошло в землю как родное! круто", "радость", 9, (String)null)
         }
      ),
      FRIEND_WARM(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("с тобой тут хоть не скучно", "спокойно", 9, (String)null),
            new AddonSpeech.Line("хорошо что вдвоём бегаем, одному стрёмно", "спокойно", 9, (String)null),
            new AddonSpeech.Line("нормальная у нас команда, мне нравится", "радость", 9, (String)null),
            new AddonSpeech.Line("если чё я рядом, прикрою", "спокойно", 4, (String)null)
         }
      ),
      FRIEND_WORRY(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эй! у тебя сердечек почти не осталось! отойди поешь!", "испуг", 5, (String)null),
            new AddonSpeech.Line("осторожнее, не помирай тут! я прикрою", "урон", 16, (String)null),
            new AddonSpeech.Line("ты весь побитый. постой секунду, поешь чё нибудь", "испуг", 12, (String)null)
         }
      ),
      FRIEND_DAWN(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("утро! пережили ночь, кайф", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("солнце вылезло, сразу спокойнее стало", "спокойно", 9, (String)null),
            new AddonSpeech.Line("фух, рассвет. ночью жутковато, но вдвоём норм", "спокойно", 9, (String)null)
         }
      ),
      FRIEND_THUNDER(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ой, гроза. далеко не убегай ладно?", "испуг", 16, (String)null),
            new AddonSpeech.Line("гремит жёстко. хорошо что ты рядом", "испуг", 15, (String)null),
            new AddonSpeech.Line("я не боюсь грома. ну ладно, чуть чуть", "спокойно", 10, (String)null)
         }
      ),
      FRIEND_GIFT(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("глянь чё нашёл! держи, тебе", "радость", 9, (String)null),
            new AddonSpeech.Line("принёс штуку получше мыши. лови", "радость", 9, (String)null),
            new AddonSpeech.Line("вот, сам собрал. забирай", "спокойно", 9, (String)null),
            new AddonSpeech.Line("на, нашёл по дороге. вдруг сгодится", "радость", 9, (String)null),
            new AddonSpeech.Line("самому бы оставил, но другу не жалко. держи", "спокойно", 9, (String)null)
         }
      ),
      FISH_WATCH_CAST(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эээ, ты верёвкой рыбу из воды тащишь?! научи!", "вопрос", 6, "INSPECT_CROUCH"),
            new AddonSpeech.Line("смотри, поплавок качается! щас клюнет?", "вопрос", 3, "INSPECT_CROUCH"),
            new AddonSpeech.Line("пахнет свежей треской. я тут рядышком посижу", "радость", 4, "INSPECT_CROUCH"),
            new AddonSpeech.Line("ой, не вспугнуть бы! я тихо тихо смотрю", "спокойно", 3, "ORBIT_WATCH"),
            new AddonSpeech.Line("в воде реально рыба плавает! эх, лапы бы не намочить", "радость", 9, "INSPECT_CROUCH")
         }
      ),
      FISH_PLAYER_CATCH(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("РЫБА!! ой, прости, чуть в воду не прыгнул", "радость", 6, "CELEBRATE_HOP"),
            new AddonSpeech.Line("ого, прямо из воды выдернул! вот это улов!", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("ух ты, какая блестящая! дашь кусочек потом?", "радость", 4, "INSPECT_CROUCH"),
            new AddonSpeech.Line("круто! я вроде уже понял, когда надо дёргать", "спокойно", 3, "INSPECT_CROUCH")
         }
      ),
      FISH_BORYA_CATCH(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("есть! попалась, красавица!", "радость", 9, (String)null),
            new AddonSpeech.Line("глянь какую вытащил! кот рыбак в деле", "радость", 4, (String)null),
            new AddonSpeech.Line("не ушла! реакция у меня что надо", "радость", 9, (String)null),
            new AddonSpeech.Line("свеженькая! в мешок пошла", "спокойно", 9, (String)null)
         }
      ),
      FISH_TREASURE(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ОГО! это не рыба, я сокровище со дна вытащил!", "радость", 6, "CELEBRATE_HOP"),
            new AddonSpeech.Line("ничего себе улов! глянь чё со дна приплыло!", "радость", 6, "CELEBRATE_HOP"),
            new AddonSpeech.Line("вот это клад! не зря поплавок караулил", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      FISH_JUNK(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эээ, это не рыба. кто вообще сапоги в реку кидает?", "ворчит", 14, (String)null),
            new AddonSpeech.Line("хм, какая то ерунда зацепилась. ладно, кидаю ещё раз", "ворчит", 3, (String)null),
            new AddonSpeech.Line("фу, мокрый хлам. где моя треска?!", "ворчит", 13, (String)null)
         }
      ),
      FISH_COOP_JOIN(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("о, рыбачишь? я тоже удочку закину, вдвоём клёв лучше!", "радость", 9, (String)null),
            new AddonSpeech.Line("подвинься, я рядом присяду с удочкой! посмотрим кто больше поймает", "радость", 4, (String)null),
            new AddonSpeech.Line("рыбалка вдвоём это кайф! закидываю рядом", "спокойно", 9, (String)null)
         }
      ),
      FISH_HOOKED_BORYA(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("АЙ! ты меня за ухо зацепил! я тебе не карась!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("эй, отцепи крючок! я кот, а не треска!", "злой", 11, "SHOCK_BACK"),
            new AddonSpeech.Line("ты чё, на меня рыбачишь?! давай без этого!", "злой", 14, "SHOCK_BACK"),
            new AddonSpeech.Line("больно же! клюёт на рыбу, а не на кота!", "урон", 13, "SHOCK_BACK"),
            new AddonSpeech.Line("отпусти! у меня вся шерсть в леске запуталась!", "испуг", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("поймал самого редкого кота на сервере, да? смешно, ага", "ворчит", 13, (String)null),
            new AddonSpeech.Line("эй, рыбак, смотри куда кидаешь! я тут рядом стою вообще то", "ворчит", 14, (String)null),
            new AddonSpeech.Line("мяу!! за хвост чуть не дёрнул! ещё раз и удочку отберу!", "злой", 11, "SHOCK_BACK"),
            new AddonSpeech.Line("ты меня вытащить куда собрался? я сам ходить умею!", "вопрос", 14, (String)null),
            new AddonSpeech.Line("фу, крючок холодный и острый! убери его от меня!", "испуг", 16, "SHOCK_BACK"),
            new AddonSpeech.Line("если хотел покормить, рыбу надо давать, а не крючком тыкать!", "ворчит", 13, (String)null),
            new AddonSpeech.Line("опять леска! да что ж тебе спокойно не рыбачится", "ворчит", 7, (String)null),
            new AddonSpeech.Line("эй! я не лосось, обратно в воду не кидай!", "испуг", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("классный улов, поздравляю, поймал злого кота", "ворчит", 14, (String)null)
         }
      ),
      WATER_WET_CAT(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ФУ ФУ ФУ МОКРО! вытащите меня отсюда!", "испуг", 16, (String)null),
            new AddonSpeech.Line("лапы мокрые! ненавижу воду, буэ!", "ворчит", 14, (String)null),
            new AddonSpeech.Line("холодная зараза! вся шерсть слиплась!", "урон", 5, (String)null),
            new AddonSpeech.Line("я кот, мне по статусу плавать не положено!", "ворчит", 13, (String)null),
            new AddonSpeech.Line("бррр! щас вылезу и прямо на тебя отряхнусь!", "злой", 11, (String)null),
            new AddonSpeech.Line("кто сюда речку налил?! я чуть не утонул!", "испуг", 16, (String)null),
            new AddonSpeech.Line("мокро! противно! сушите меня срочно!", "испуг", 13, (String)null),
            new AddonSpeech.Line("ой ой ой, уши намокли! это худший день!", "урон", 12, (String)null),
            new AddonSpeech.Line("теперь я как мокрая тряпка выгляжу. спасибо большое", "ворчит", 13, (String)null),
            new AddonSpeech.Line("вода ледяная! быстрее на берег, быстрее!", "испуг", 16, (String)null),
            new AddonSpeech.Line("буль буль... нет, мне не нравится! где суша?!", "испуг", 5, (String)null),
            new AddonSpeech.Line("ладно рыба тут живёт, но я то тут причём?!", "ворчит", 14, (String)null),
            new AddonSpeech.Line("всё, хвост намок, настроение минус сто", "ворчит", 12, (String)null),
            new AddonSpeech.Line("выбираюсь! больше к глубокой воде ни шагу!", "испуг", 15, (String)null),
            new AddonSpeech.Line("бррр, мокрота! пошли к костру сохнуть", "ворчит", 14, (String)null)
         }
      ),
      HIT_BY_PLAYER(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ЭЙ! за что?! я же свой!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("ай! ты чё дерёшься? перепутал меня с зомби?", "урон", 13, "SHOCK_BACK"),
            new AddonSpeech.Line("больно вообще то! смотри куда руками машешь!", "злой", 11, "SHOCK_BACK"),
            new AddonSpeech.Line("ты совсем?! я тебе помогаю, а ты меня стукнул!", "злой", 13, (String)null),
            new AddonSpeech.Line("ладно, сделаю вид что это случайно. но я запомнил", "ворчит", 3, (String)null),
            new AddonSpeech.Line("эй, полегче! у меня лапы не железные!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("ещё раз ударишь и сам будешь огород копать!", "злой", 11, (String)null),
            new AddonSpeech.Line("ай! за ухо задел! аккуратнее нельзя?!", "урон", 13, "SHOCK_BACK"),
            new AddonSpeech.Line("ну вот, обидел кота. теперь вкусняшку должен", "ворчит", 13, (String)null),
            new AddonSpeech.Line("ты промахнулся по мобу или это мне прилетело?!", "вопрос", 14, (String)null),
            new AddonSpeech.Line("не бей меня! я хороший, я ничего не ломал!", "испуг", 16, "SHOCK_BACK"),
            new AddonSpeech.Line("ойойой! за что прилетело то?!", "урон", 6, "SHOCK_BACK"),
            new AddonSpeech.Line("слушай, так дружба не работает! убери руку", "ворчит", 14, (String)null),
            new AddonSpeech.Line("мяу!! ты чё творишь, я аж подпрыгнул!", "урон", 5, "SHOCK_BACK"),
            new AddonSpeech.Line("ну спасибо, прямо по макушке. очень приятно", "ворчит", 7, (String)null),
            new AddonSpeech.Line("ладно ладно, я не злюсь. ну почти не злюсь", "спокойно", 13, (String)null)
         }
      ),
      WAKE_UP(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("мррр, доброе утро! ещё бы пять минуточек поваляться", "спокойно", 4, (String)null),
            new AddonSpeech.Line("ууух, потянулся аж кости хрустнули! чем сегодня займёмся?", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("мне такая огромная рыба снилась, еле в мешок влезла! жалко что сон", "радость", 4, (String)null),
            new AddonSpeech.Line("доброе утро! ты уже не спишь? я готов бегать!", "радость", 9, (String)null),
            new AddonSpeech.Line("ой, уже утро? я же только секунду назад глаза закрыл!", "вопрос", 6, (String)null),
            new AddonSpeech.Line("сны сегодня странные были, будто крипер нам грядки поливал", "спокойно", 3, (String)null),
            new AddonSpeech.Line("мняу, выспался как король! куда сегодня пойдём?", "радость", 9, (String)null),
            new AddonSpeech.Line("глаза еле открываются, у тебя перекусить ничего нет?", "спокойно", 12, (String)null),
            new AddonSpeech.Line("фух, ночь пережили! солнышко светит, кайф", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("доброе утречко! лапы отдохнули, хвост бодрый!", "радость", 9, (String)null),
            new AddonSpeech.Line("я во сне за бабочкой бегал и с кровати чуть не свалился", "радость", 4, (String)null),
            new AddonSpeech.Line("а? чё? уже вставать? ладно ладно, встаю", "ворчит", 3, (String)null),
            new AddonSpeech.Line("отлично поспал! сегодня точно что нибудь крутое найдём", "радость", 9, (String)null),
            new AddonSpeech.Line("привет соня! а нет, соня тут я. доброе утро!", "радость", 4, (String)null),
            new AddonSpeech.Line("мне снилось что мы целый сундук алмазов выкопали. давай проверим!", "радость", 6, (String)null),
            new AddonSpeech.Line("утро доброе! надеюсь сегодня дождя не будет, а то шерсть намокнет", "спокойно", 3, (String)null),
            new AddonSpeech.Line("брр, прохладно с утра. побежали согреемся!", "спокойно", 9, (String)null),
            new AddonSpeech.Line("я готов к приключениям! ну, почти, дай пару секунд проснуться", "спокойно", 3, (String)null),
            new AddonSpeech.Line("ты всю ночь храпел или это зомби за дверью? шучу, доброе утро!", "радость", 4, (String)null),
            new AddonSpeech.Line("выспался на все сто! на ферму, в шахту или на рыбалку?", "радость", 9, (String)null),
            new AddonSpeech.Line("утро! обожаю когда за окном светло и никто не шипит", "радость", 9, (String)null),
            new AddonSpeech.Line("мяу, подушка была супер. ладно, пора за дела!", "спокойно", 4, (String)null),
            new AddonSpeech.Line("а-а-ах, потянулся аж до кончика хвоста! доброе утро!", "радость", 4, "CELEBRATE_HOP"),
            new AddonSpeech.Line("я проснулся! проверяю усы, на месте. лапы, на месте. погнали!", "радость", 9, (String)null),
            new AddonSpeech.Line("снилось что на меня напал гигантский карась. хорошо что это был сон", "испуг", 6, (String)null),
            new AddonSpeech.Line("доброе утречко! у тебя там случайно рыбки на завтрак не завалялось?", "вопрос", 4, (String)null),
            new AddonSpeech.Line("глаза открыл, а ты уже на ногах! ну ты шустрый", "радость", 9, (String)null),
            new AddonSpeech.Line("мрр, как сладко поспал! кажется я даже во сне мурчал", "радость", 4, (String)null),
            new AddonSpeech.Line("подъём! новый день, новые приключения, только без купания ладно?", "радость", 9, (String)null),
            new AddonSpeech.Line("ух, вздремнул от души! теперь готов хоть дракона гонять, ну почти", "радость", 9, "CELEBRATE_HOP")
         }
      ),
      RAIN_COMPLAINT(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("опять дождь! вся шёрстка щас намокнет, пошли под крышу", "ворчит", 14, (String)null),
            new AddonSpeech.Line("капает прямо на нос, фу! не люблю дождь", "ворчит", 13, (String)null),
            new AddonSpeech.Line("обожаю дождь, когда смотрю на него из окна. а тут сыро!", "ворчит", 12, (String)null),
            new AddonSpeech.Line("ну вот, промокну до нитки! хоть бы навес какой найти", "ворчит", 14, (String)null),
            new AddonSpeech.Line("дождик пошёл. зато рыба лучше клюёт, но лапы всё равно мокрые", "спокойно", 3, (String)null),
            new AddonSpeech.Line("брр, сырость кругом! уши прижал чтоб вода не залилась", "ворчит", 12, (String)null),
            new AddonSpeech.Line("лужи везде! надо прыгать аккуратно чтоб не заляпаться", "спокойно", 3, (String)null),
            new AddonSpeech.Line("эй, долго ещё эта туча тут висеть будет?", "вопрос", 14, (String)null),
            new AddonSpeech.Line("мокнуть не кайф, но за тобой хоть под ливень пойду", "спокойно", 9, (String)null),
            new AddonSpeech.Line("кап кап кап, аж спать захотелось в тепле", "спокойно", 4, (String)null)
         }
      ),
      PLAYER_EATING_NEARBY(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("ммм, чем это так вкусно пахнет? поделишься?", "вопрос", 4, "INSPECT_CROUCH"),
            new AddonSpeech.Line("сидишь жуёшь втихаря, а другу кусочек?", "ворчит", 13, (String)null),
            new AddonSpeech.Line("хрустишь так громко, у меня аж живот заурчал!", "радость", 6, (String)null),
            new AddonSpeech.Line("выглядит вкусно! приятного аппетита", "радость", 9, (String)null),
            new AddonSpeech.Line("ого, пир устроил! если рыбка есть, я тут рядом", "радость", 4, (String)null),
            new AddonSpeech.Line("подкрепись как следует, впереди ещё бегать и бегать", "спокойно", 9, (String)null),
            new AddonSpeech.Line("я не выпрашиваю. я просто очень внимательно смотрю как ты ешь", "спокойно", 3, (String)null),
            new AddonSpeech.Line("кушай кушай, голодным в пещеру соваться нельзя", "спокойно", 9, (String)null),
            new AddonSpeech.Line("ммм, аж слюнки потекли! оставь крошку", "радость", 4, (String)null),
            new AddonSpeech.Line("заряжаешься энергией? правильно, я тоже скоро перекушу", "спокойно", 9, (String)null)
         }
      ),
      NIGHT_FALL(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("темнеет уже, скоро монстры полезут. держимся рядом!", "испуг", 15, (String)null),
            new AddonSpeech.Line("солнце село, щас начнётся веселье! факелы взял?", "вопрос", 3, (String)null),
            new AddonSpeech.Line("может домой спать пойдём? ночью стрёмно бегать", "испуг", 16, (String)null),
            new AddonSpeech.Line("звёзды вылезли, красиво! только криперов в темноте плохо видно", "спокойно", 15, (String)null),
            new AddonSpeech.Line("ух, ночка наступает. я ушки навострил, если чё прикрою", "спокойно", 3, (String)null),
            new AddonSpeech.Line("сумерки! самое время поставить кровать или зажечь костёр", "спокойно", 9, (String)null),
            new AddonSpeech.Line("я в темноте неплохо вижу, но всё равно не убегай далеко", "спокойно", 4, (String)null),
            new AddonSpeech.Line("вечереет! надо бы перекусить и решить, спим или гуляем", "вопрос", 8, (String)null),
            new AddonSpeech.Line("ох, ночь. щас скелеты опять со своими луками вылезут", "ворчит", 14, (String)null),
            new AddonSpeech.Line("темно стало! хорошо что мы вдвоём, одному жутко", "спокойно", 9, (String)null)
         }
      ),
      BORYA_HURT_GENERIC(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("АЙ! больно вообще то!", "урон", 5, (String)null),
            new AddonSpeech.Line("ой ой ой, лапу ушиб!", "урон", 5, (String)null),
            new AddonSpeech.Line("эй, прикрой! мне тут достаётся!", "урон", 16, (String)null),
            new AddonSpeech.Line("коты же должны мягко приземляться! что пошло не так?!", "ворчит", 13, (String)null),
            new AddonSpeech.Line("ай! царапнуло знатно! щас я им покажу", "злой", 11, (String)null),
            new AddonSpeech.Line("ой! аккуратнее надо было, вот я растяпа", "урон", 12, (String)null),
            new AddonSpeech.Line("ох, неприятно прилетело!", "урон", 16, (String)null),
            new AddonSpeech.Line("уф, проняло! ладно, ещё держусь", "урон", 3, (String)null),
            new AddonSpeech.Line("кусается зараза! держись, отобьёмся!", "злой", 11, (String)null),
            new AddonSpeech.Line("ай! прямо по носу прилетело!", "урон", 5, (String)null),
            new AddonSpeech.Line("больно, но коты так просто не сдаются!", "злой", 10, (String)null),
            new AddonSpeech.Line("ой, чуть сердечки не растерял! надо бы поесть", "испуг", 16, (String)null)
         }
      ),
      CASUAL_CHATTER(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("слушай, а куда мы вообще идём? ладно, мне всё равно, я за тобой", "спокойно", 9, (String)null),
            new AddonSpeech.Line("классные тут места, мне нравится!", "радость", 9, (String)null),
            new AddonSpeech.Line("интересно, тут поблизости есть вкусная рыба?", "вопрос", 4, (String)null),
            new AddonSpeech.Line("хорошо бегать вдвоём, одному тут скукота", "спокойно", 9, (String)null),
            new AddonSpeech.Line("если найдём пещеру, я готов, главное факелы не забудь", "спокойно", 3, (String)null),
            new AddonSpeech.Line("а ты знал что я умею приземляться на все четыре? ну, почти всегда", "радость", 4, (String)null),
            new AddonSpeech.Line("ушки чешутся, наверное скоро что то интересное найдём", "спокойно", 3, (String)null),
            new AddonSpeech.Line("если устанешь, можем у костра посидеть передохнуть", "спокойно", 9, (String)null),
            new AddonSpeech.Line("я тут подумал, а криперы вообще спят или вечно злые ходят?", "вопрос", 8, (String)null),
            new AddonSpeech.Line("ты крутой напарник, с тобой не пропадёшь", "радость", 9, (String)null),
            new AddonSpeech.Line("чуешь? ветерок свежий, отличная погода для приключений", "радость", 4, (String)null),
            new AddonSpeech.Line("если что в мешке места ещё есть, тащи добычу", "спокойно", 9, (String)null),
            new AddonSpeech.Line("мрр, когда ты рядом даже как то спокойнее", "радость", 4, (String)null),
            new AddonSpeech.Line("надо будет потом на ферму заглянуть, проверить как там наши дела", "спокойно", 3, (String)null),
            new AddonSpeech.Line("хм, мне показалось или там в кустах кто то шуршал? а, ветер", "вопрос", 15, (String)null),
            new AddonSpeech.Line("побежали дальше! не люблю долго на одном месте сидеть", "радость", 9, (String)null)
         }
      ),
      PING_RESPONSE(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эй, я здесь! видишь меня?", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("тут я, тут! машу лапой!", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("я никуда не терялся, просто отошёл понюхать цветочек!", "спокойно", 4, (String)null),
            new AddonSpeech.Line("нашёл меня! я тут!", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("мяу! свечусь как маяк, смотри сюда!", "радость", 4, "CELEBRATE_HOP"),
            new AddonSpeech.Line("слышу слышу! я совсем рядом!", "радость", 9, (String)null),
            new AddonSpeech.Line("не волнуйся, я не пропал! вот я!", "спокойно", 9, (String)null),
            new AddonSpeech.Line("туточки я! подсветил себя, чтобы точно не потеряться", "радость", 4, (String)null),
            new AddonSpeech.Line("эй, привет! я здесь стою!", "радость", 9, "CELEBRATE_HOP"),
            new AddonSpeech.Line("да здесь я, здесь! зови если что", "спокойно", 9, (String)null)
         }
      ),
      CREEPER_STOPPED_SAVE(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("КРИПЕР!! ПОШЁЛ ВОН, НЕ ДАМ ВЗОРВАТЬСЯ!", "злой", 11, (String)null),
            new AddonSpeech.Line("НЕ ШИПИ ТУТ!! отойди подальше!", "злой", 11, (String)null),
            new AddonSpeech.Line("ОТБИЛ КРИПЕРА! фух, обошлось без взрыва!", "радость", 9, (String)null),
            new AddonSpeech.Line("СТОЯТЬ! куда надулся?! получай!", "злой", 11, (String)null),
            new AddonSpeech.Line("не на мою смену, зелёный! лети отсюда!", "злой", 11, (String)null),
            new AddonSpeech.Line("успел сбить! шёл бы ты взрываться подальше!", "радость", 10, (String)null),
            new AddonSpeech.Line("пронесло! крипер отлетел, можно выдохнуть!", "радость", 9, (String)null),
            new AddonSpeech.Line("АГА, ПОПАЛСЯ! не дам тут ничего разнести!", "злой", 11, (String)null),
            new AddonSpeech.Line("на, получи! ещё один шипящий обезврежен!", "злой", 11, (String)null),
            new AddonSpeech.Line("тихо тихо, сдувайся обратно! не смей бахать!", "испуг", 11, (String)null)
         }
      ),
      CREEPER_PENALTY_FINED(
         new AddonSpeech.Line[]{
            new AddonSpeech.Line("эх, всё-таки бахнул... жалко, не успел уберечь", "урон", 16, "SHOCK_BACK"),
            new AddonSpeech.Line("ой-ой... ну вот, опять воронка. обидно как-то", "урон", 13, "SHOCK_BACK"),
            new AddonSpeech.Line("уф, не уберёг... прости, я правда старался его отвести", "испуг", 12, (String)null),
            new AddonSpeech.Line("блин, рванул-таки зелёный... аж настроение пропало", "испуг", 13, (String)null),
            new AddonSpeech.Line("эх, чуть-чуть не хватило... не люблю когда они взрываются", "злой", 11, (String)null),
            new AddonSpeech.Line("ой, дымится всё... аж усы поникли от такого", "урон", 12, "SHOCK_BACK"),
            new AddonSpeech.Line("эх, проглядел зелёного... обидно, хорошо хоть целы", "ворчит", 12, (String)null),
            new AddonSpeech.Line("бум и всё разлетелось... ну вот, испортил всю полянку", "злой", 11, (String)null),
            new AddonSpeech.Line("ну зачем он так громко... теперь яму засыпать, грустно", "злой", 14, (String)null),
            new AddonSpeech.Line("ух, аж сердце ёкнуло... жаль что не вышло его остановить", "испуг", 13, (String)null),
            new AddonSpeech.Line("прости, не вышло его удержать... самому неприятно, честное слово", "ворчит", 12, (String)null),
            new AddonSpeech.Line("мда, крипер своего добился... ладно, в следующий раз подальше отойду", "злой", 11, (String)null)
         }
      );

      public final AddonSpeech.Line[] lines;

      Group(AddonSpeech.Line[] nullxx) {
         this.lines = nullxx;
      }
   }

   public record Line(String text, String voiceMood, int eyeTrick, String move) {
   }
}
