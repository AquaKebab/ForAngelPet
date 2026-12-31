package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.component.DataComponents;

public final class BoryaInspectDialogueHelper {
   private static final Random RNG = new Random();
   private static final Map<String, Integer> LAST_LINE_BY_KEY = new ConcurrentHashMap<>();

   private BoryaInspectDialogueHelper() {
   }

   public static void clearAll() {
      LAST_LINE_BY_KEY.clear();
   }

   public static void handlePingInspect(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, int var3, Entity var4, BlockPos var5) {
      if (var0 != null && var1 != null && !var0.погиб() && !var0.вОбмороке()) {
         if (var3 == 1 && var4 != null) {
            inspectEntity(var0, var1, var2, var4);
         } else if (var5 != null) {
            inspectBlock(var0, var1, var5);
         } else {
            if (var2 != null && !var2.getMainHandItem().isEmpty()) {
               inspectItem(var0, var1, var2.getMainHandItem(), var2.getEyePosition());
            }
         }
      }
   }

   public static void inspectBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null && !var0.погиб() && !var0.вОбмороке() && var1.isLoaded(var2)) {
         BlockState var3 = var1.getBlockState(var2);
         Block var4 = var3.getBlock();
         Vec3 var5 = Vec3.atCenterOf(var2);
         Identifier var6 = BuiltInRegistries.BLOCK.getKey(var4);
         String var7 = var6 == null ? "" : var6.getPath().toLowerCase(Locale.ROOT);
         String var8 = safeBlockName(var4);
         Item var9 = var4.asItem();
         ItemStack var10 = var9 != null && var9 != Items.AIR ? new ItemStack(var9) : ItemStack.EMPTY;
         List var11 = collectBlockStateFlavor(var3, var8);
         BoryaInspectLoreDb.Entry var12 = BoryaInspectLoreDb.getItemOrBlock(var7);
         if (var12 == null) {
            BoryaInspectDialogueHelper.Reply var18 = buildComprehensiveItemOrBlockReply(var7, var8, var10, var3, var11);
            speakAndEmote(var0, var1, "blk:" + var7, var18.lines, var18.mood, var18.emoteId, var5);
         } else {
            ArrayList var13 = new ArrayList(var12.lines().length + var11.size());

            for (String var17 : var12.lines()) {
               var13.add(var17);
            }

            var13.addAll(var11);
            speakAndEmote(var0, var1, "blk:" + var7, var13, var12.mood(), var12.emoteId(), var5);
         }
      }
   }

   public static void inspectItem(BoryaEntity var0, ItemStack var1, Vec3 var2) {
      if (var0 != null && var1 != null && !var1.isEmpty() && !var0.погиб() && !var0.вОбмороке()) {
         ServerLevel var3 = var0.level() instanceof ServerLevel var4 ? var4 : null;
         inspectItem(var0, var3, var1, var2);
      }
   }

   public static void inspectItem(BoryaEntity var0, ServerLevel var1, ItemStack var2, Vec3 var3) {
      if (var0 != null && var2 != null && !var2.isEmpty() && !var0.погиб() && !var0.вОбмороке()) {
         Identifier var4 = BuiltInRegistries.ITEM.getKey(var2.getItem());
         String var5 = var4 == null ? "" : var4.getPath().toLowerCase(Locale.ROOT);
         String var6 = safeItemName(var2);
         List var7 = collectItemStackFlavor(var2, var6);
         BoryaInspectLoreDb.Entry var8 = BoryaInspectLoreDb.getItemOrBlock(var5);
         if (var8 == null) {
            BlockState var14 = null;
            if (var2.getItem() instanceof BlockItem var15) {
               var14 = var15.getBlock().defaultBlockState();
            }

            BoryaInspectDialogueHelper.Reply var16 = buildComprehensiveItemOrBlockReply(var5, var6, var2, var14, var7);
            speakAndEmote(var0, var1, "itm:" + var5, var16.lines, var16.mood, var16.emoteId, var3);
         } else {
            ArrayList var9 = new ArrayList(var8.lines().length + var7.size());

            for (String var13 : var8.lines()) {
               var9.add(var13);
            }

            var9.addAll(var7);
            speakAndEmote(var0, var1, "itm:" + var5, var9, var8.mood(), var8.emoteId(), var3);
         }
      }
   }

   private static void inspectEntity(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, Entity var3) {
      Vec3 var4 = var3.getEyePosition();
      if (var3 instanceof ItemEntity var5 && !var5.getItem().isEmpty()) {
         inspectItem(var0, var1, var5.getItem(), var3.position());
      } else if (var3 instanceof ItemFrame var17) {
         ItemStack var21 = var17.getItem();
         if (!var21.isEmpty()) {
            inspectItem(var0, var1, var21, var4);
         } else {
            speakAndEmote(
               var0,
               var1,
               "ent:empty_frame",
               List.of(
                  "Пустая рамка! Повесь сюда предмет, и если это на сундуке, я запомню что туда складывать!",
                  "Рамка ждет красивый трофей или значок для сортировки сундука!",
                  "Пока тут пусто! Можешь вставить сюда алмаз, меч или карту!"
               ),
               "вопрос",
               7,
               var4
            );
         }
      } else if (var3 instanceof ArmorStand var16) {
         ArrayList var20 = new ArrayList();

         for (EquipmentSlot var10 : new EquipmentSlot[]{
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
         }) {
            ItemStack var11 = var16.getItemBySlot(var10);
            if (!var11.isEmpty()) {
               var20.add(safeItemName(var11));
            }
         }

         if (!var20.isEmpty()) {
            String var25 = String.join(", ", var20);
            speakAndEmote(
               var0,
               var1,
               "ent:stand_full",
               List.of(
                  "Стойка для брони! На ней красуется: " + var25 + "! Стильно выглядит!",
                  "Манекен в полной экипировке: " + var25 + "! Отличное украшение для базы!",
                  "Ух ты, на этой стойке: " + var25 + "! Хоть сейчас в бой надевай!"
               ),
               "радость",
               15,
               var4
            );
         } else {
            speakAndEmote(
               var0,
               var1,
               "ent:stand_empty",
               List.of(
                  "Стойка для брони! Пока пустая, но можно выставить на ней наш лучший сет!",
                  "Деревянный манекен! Очень удобно хранить запасную броню на виду!",
                  "Стойка! Как-то раз в темноте я принял ее за скелета и чуть не подпрыгнул!"
               ),
               "спокойно",
               7,
               var4
            );
         }
      } else if (var3 instanceof Painting) {
         speakAndEmote(
            var0,
            var1,
            "ent:painting",
            List.of(
               "Картина! Сразу видно, у нас тут культурный и уютный домик!",
               "Настоящее искусство! А вдруг за ней спрятана секретная комната?!",
               "Красивая картина! Жаль, среди картин мало портретов котов!"
            ),
            "радость",
            7,
            var4
         );
      } else if (var3 instanceof Boat) {
         speakAndEmote(
            var0,
            var1,
            "ent:boat",
            List.of(
               "Лодка! Скажи мне сесть в лодку, и поплывем покорять океаны!",
               "Надежное судно! В лодке я сижу тихо и смотрю на рыбок в воде!",
               "Лодочка! На синем льду она вообще превращается в гоночный болид!"
            ),
            "радость",
            8,
            var4
         );
      } else if (var3 instanceof AbstractMinecart) {
         speakAndEmote(
            var0,
            var1,
            "ent:minecart",
            List.of(
               "Вагонетка! Скажи сесть в вагонетку, и покатимся с ветерком по рельсам!",
               "Колесная тележка для шахт и американских горок! Люблю кататься!",
               "Вагонетка! Поставь энергорельсы и будет наш личный экспресс!"
            ),
            "радость",
            4,
            var4
         );
      } else if (var3 == var0) {
         if (var2 != null && !var2.getMainHandItem().isEmpty()) {
            inspectItem(var0, var1, var2.getMainHandItem(), var2.getEyePosition());
         } else {
            String var15 = BoryaMultiplayerHelper.getDisplayNick(var0, var1 != null ? var1.getServer() : null);
            speakAndEmote(
               var0,
               var1,
               "ent:self_borya",
               List.of(
                  "Это же я, " + var15 + "! Твой лучший пушистый напарник во всем майнкрафте!",
                  "Хехе, ты на меня показываешь! Я " + var15 + ", кот-путешественник, повар и защитник!",
                  "Мяу! Это я собственной персоной! Можешь меня погладить, если хочешь!",
                  "Узнаешь? Это твой верный друг " + var15 + "! Кстати, если возьмешь предмет в руку и ткнешь в меня, я про него расскажу!"
               ),
               "радость",
               6,
               var2 != null ? var2.getEyePosition() : var4
            );
         }
      } else if (var3 instanceof BoryaEntity var12 && var12 != var0) {
         BoryaMultiplayerData.Profile var19 = BoryaMultiplayerHelper.getProfile(var12, var1 != null ? var1.getServer() : null);
         if (var19 != null) {
            String var23 = var19.displayNick();
            String var27 = var19.furColorName().toLowerCase(Locale.ROOT);
            speakAndEmote(
               var0,
               var1,
               "ent:other_borya",
               List.of(
                  "Это же "
                     + var23
                     + ", напарник игрока "
                     + var19.ownerName
                     + "! Классный "
                     + var27
                     + " кот, по характеру он "
                     + var19.personalityName()
                     + " и обожает "
                     + var19.foodDisplayNom()
                     + "!",
                  "Смотри, вон наш коллега " + var23 + " хозяина " + var19.ownerName + "! Он больше всего любит " + var19.hobbyName() + "!",
                  "О, это пушистый " + var27 + " напарник игрока " + var19.ownerName + " по имени " + var23 + "! Мы с ним отлично ладим!"
               ),
               "радость",
               6,
               var4
            );
         } else {
            speakAndEmote(
               var0,
               var1,
               "ent:other_borya",
               List.of("Ого, еще один Боря! Отличный пушистый напарник!", "Привет, коллега! Здорово когда в мире есть еще один такой же крутой кот!"),
               "радость",
               6,
               var4
            );
         }
      } else if (var3 instanceof Player var14) {
         String var18 = var14.getName().getString();
         if (BoryaMultiplayerHelper.isOwnedByOther(var0, var14)) {
            String var22 = BoryaMultiplayerHelper.getOwnerName(var0, var1 != null ? var1.getServer() : null);
            String var26 = var22 != null ? var22 : "моего хозяина";
            speakAndEmote(
               var0,
               var1,
               "ent:other_player",
               List.of(
                  "Это " + var18 + ", друг игрока " + var26 + "! Привет, рад компании!",
                  "Знакомое лицо! Это " + var18 + "! Вместе веселее исследовать мир!",
                  "Привет, " + var18 + "! Если у тебя есть вкусняшка, я не откажусь!"
               ),
               "радость",
               6,
               var4
            );
         } else {
            speakAndEmote(
               var0,
               var1,
               "ent:player",
               List.of(
                  "Это же " + var18 + "! Мой самый любимый хозяин и напарник!",
                  "Смотрю на " + var18 + " и сразу радуюсь! Вдвоем любые горы по плечу!",
                  "Привет, " + var18 + "! Отлично выглядишь сегодня!"
               ),
               "радость",
               6,
               var4
            );
         }
      } else {
         Identifier var13 = BuiltInRegistries.ENTITY_TYPE.getKey(var3.getType());
         String var6 = var13 == null ? "" : var13.getPath().toLowerCase(Locale.ROOT);
         BoryaInspectLoreDb.Entry var7 = BoryaInspectLoreDb.getEntity(var6);
         if (var7 != null) {
            speakAndEmote(var0, var1, "ent:" + var6, List.of(var7.lines()), var7.mood(), var7.emoteId(), var4);
         } else {
            String var8 = var3.getDisplayName().getString();
            if (var3 instanceof Monster) {
               speakAndEmote(
                  var0,
                  var1,
                  "ent:" + var6,
                  List.of(
                     "Это " + var8 + "! Выглядит враждебно, держим оружие наготове!",
                     "Осторожно, это " + var8 + "! Если подойдет ближе, я готов защищать тебя!",
                     "Вон там " + var8 + "! Не самый дружелюбный сосед, будь начеку!",
                     "Ого, " + var8 + "! Проверь броню и щит, прежде чем связываться с ним!"
                  ),
                  "испуг",
                  5,
                  var4
               );
            } else if (var3 instanceof Animal) {
               speakAndEmote(
                  var0,
                  var1,
                  "ent:" + var6,
                  List.of(
                     "Это " + var8 + "! Какое милое и мирное существо!",
                     "Смотри, " + var8 + "! Отлично подойдет для нашей уютной фермы!",
                     "Это " + var8 + "! Выглядит дружелюбно, я его точно не обижу!",
                     "Ой, " + var8 + "! Люблю наблюдать за зверушками в этом мире!"
                  ),
                  "радость",
                  6,
                  var4
               );
            } else if (var3 instanceof LivingEntity) {
               speakAndEmote(
                  var0,
                  var1,
                  "ent:" + var6,
                  List.of(
                     "Это " + var8 + "! Интересное создание, присмотримся к нему поближе!",
                     "Смотри, перед нами " + var8 + "! Не каждый день такого встретишь!",
                     "Это " + var8 + "! Держу ушки на макушке, посмотрим как себя поведет!"
                  ),
                  "вопрос",
                  7,
                  var4
               );
            } else {
               speakAndEmote(
                  var0,
                  var1,
                  "ent:" + var6,
                  List.of(
                     "Это " + var8 + "! Любопытная штука, правда?",
                     "Вижу " + var8 + "! В майнкрафте столько всего интересного!",
                     "Хм, " + var8 + "! Никогда не знаешь, где это пригодится!"
                  ),
                  "вопрос",
                  7,
                  var4
               );
            }
         }
      }
   }

   private static BoryaInspectDialogueHelper.Reply buildComprehensiveItemOrBlockReply(
      String var0, String var1, ItemStack var2, BlockState var3, List<String> var4
   ) {
      Item var5 = var2.isEmpty() ? null : var2.getItem();
      String var6 = extractColorRu(var0);
      String var7 = extractWoodRu(var0);
      String var8 = extractMaterialRu(var0);
      ArrayList var9 = new ArrayList();
      String var10 = "вопрос";
      byte var11 = 7;
      if (var0.endsWith("_leaves")) {
         var10 = "радость";
         var11 = 9;
         String var12 = var7 != null ? " от " + var7 : "";
         var9.add(var1 + "! Зеленая шелестящая крона" + var12 + ", из нее падают саженцы и палочки!");
         var9.add("Срезай " + var1 + " ножницами, если хочешь украсить дом живой изгородью!");
         var9.add("Люблю " + var1 + "! В тени под ними так приятно отдыхать в жаркий день!");
         var9.add(var1 + "! Если срубить ствол дерева, листва сама осыплется, а из дубовой еще и яблочки падают!");
         var9.add("Отличная штука для компостера! Из кучи листвы выходит много костной муки!");
         if (var0.contains("cherry")) {
            var9.add("Розовые лепестки так красиво кружатся с вишневой листвы, прямо сказка!");
         } else if (var0.contains("azalea")) {
            var9.add("Если видишь азалию наверху, значит прямо под землей прячется пышная пещера!");
         }
      } else if (var0.endsWith("_log") || var0.endsWith("_wood") || var0.endsWith("_stem") || var0.endsWith("_hyphae")) {
         var10 = "радость";
         var11 = 15;
         if (var0.startsWith("stripped_")) {
            var9.add(var1 + "! Аккуратно очищенное бревно, в декоре и балках дома смотрится просто шикарно!");
            var9.add("Гладкая древесина без коры! " + var1 + " идеально подходит для уютного интерьера!");
            var9.add(var1 + "! Кто-то уже прошелся тут топором, красиво получилось!");
         } else {
            var9.add(var1 + "! Основа основ! Из одного бревна выйдут четыре доски, верстак или древесный уголь!");
            var9.add("Отличная древесина! " + var1 + " пригодится и на постройку, и на инструменты!");
            var9.add(var1 + "! Когти об такое точить одно удовольствие, только не говори никому!");
            var9.add("Хорошее крепкое дерево! Запасай " + var1 + " побольше, на базе всегда улетает мигом!");
         }
      } else if (var0.endsWith("_sapling") || var0.contains("propagule") || var0.contains("azalea")) {
         var10 = "радость";
         var11 = 8;
         var9.add(var1 + "! Посади в землю и посыпь костной мукой, и мигом вырастет целое дерево!");
         var9.add("Маленький будущий великан! " + var1 + " поможет сделать свою лесопилку прямо у дома!");
         var9.add(var1 + "! Всегда сажай саженцы обратно после рубки леса, природа скажет спасибо!");
         var9.add("Забавный росточек! Можно даже поставить в цветочный горшок для уюта!");
      } else if (var0.endsWith("_planks")) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! Универсальный стройматериал: сундуки, палки, двери, крыши, все из них!");
         var9.add("Ровные и теплые доски! " + var1 + " отлично смотрятся в любом домике!");
         var9.add(var1 + "! Всегда держу пару стаков в голове, без досок как без лап!");
         var9.add("Хорошие доски! Только береги их от огня и молний, если это не дерево из Незера!");
      } else if (var0.endsWith("_ore")) {
         var10 = "радость";
         var11 = 4;
         var9.add("УРА! " + var1 + "! Бери кирку на Удачу, чтобы выбить еще больше добычи!");
         var9.add("Отличная находка! " + var1 + " в пещере всегда поднимает настроение!");
         var9.add(var1 + "! Проверь обязательно блоки вокруг, руда редко бывает по одной штучке!");
         var9.add("Блестит прямо в камне! " + var1 + " нам точно пригодится в хозяйстве!");
         if (var0.contains("diamond") || var0.contains("emerald")) {
            var9.add("ОГО! Драгоценная руда! Срочно добываем, пока никто не опередил!");
         } else if (var0.contains("redstone")) {
            var9.add("Смотри, как она светится искрами, если наступить! Из нее сыплется куча редстоуна!");
         }
      } else if (var0.startsWith("raw_")
         || var0.endsWith("_ingot")
         || var0.endsWith("_nugget")
         || var0.equals("iron_block")
         || var0.equals("gold_block")
         || var0.equals("emerald_block")
         || var0.equals("lapis_block")
         || var0.equals("redstone_block")
         || var0.equals("coal_block")
         || var0.equals("quartz_block")
         || var0.equals("netherite_block")) {
         var10 = "радость";
         var11 = 15;
         if (var0.startsWith("raw_")) {
            var9.add(var1 + "! Закидывай в плавильную печь, скоро превратится в чистые слитки!");
            var9.add("Сырой металл прямо из шахты! " + var1 + " можно еще в компактный блок сложить!");
            var9.add(var1 + "! Хороший улов из-под земли, пора к печке!");
         } else if (var0.endsWith("_nugget")) {
            var9.add(var1 + "! Девять таких кусочков соберутся в полноценный слиток!");
            var9.add("Маленький блестящий самородок! " + var1 + " годится для фонарей, золотой морковки и фейерверков!");
            var9.add(var1 + "! Зернышко к зернышку, и будет целое состояние!");
         } else {
            var9.add(var1 + "! Ценный ресурс, в сундуках такое долго не залеживается!");
            var9.add("Отличный металл! " + var1 + " пригодится для брони, инструментов и механизмов!");
            var9.add(var1 + "! С таким запасом мы сможем построить и скрафтить что угодно!");
            var9.add("Блестит и радует глаз! " + var1 + " надо хранить в самом аккуратном сундуке!");
         }
      } else if (var0.contains("copper")) {
         var10 = "радость";
         var11 = 7;
         String var18 = var0.contains("oxidized")
            ? "Уже полностью позеленела со временем, красивый бирюзовый оттенок!"
            : (
               var0.contains("weathered")
                  ? "Почти позеленела от времени, благородная старина!"
                  : (var0.contains("exposed") ? "Чуть-чуть потемнела, скоро начнет зеленеть!" : "Свежая блестящая рыжая медь!")
            );
         var9.add(var1 + "! " + var18);
         if (var0.startsWith("waxed_")) {
            var9.add("Эта медь навощена пчелиными сотами, так что свой цвет она уже не поменяет!");
         } else {
            var9.add("Если не хочешь, чтобы " + var1 + " меняла цвет, натри ее пчелиными сотами!");
         }

         if (var0.contains("bulb")) {
            var9.add("Медная лампа! Один импульс включает свет, следующий выключает, гениальный блок для редстоуна!");
         } else if (var0.contains("grate")) {
            var9.add("Медная решетка! Пропускает свет и воду, смотрится в постройках невероятно круто!");
         } else {
            var9.add(var1 + "! Медные постройки и крыши выглядят как настоящий стимпанк!");
         }
      } else if (var0.startsWith("music_disc_")) {
         var10 = "радость";
         var11 = 12;
         var9.add("Пластинка! " + var1 + "! Скорее неси в проигрыватель, я уже готов танцевать!");
         var9.add("Ооо, " + var1 + "! Коллекционная музыкальная пластинка, обожаю их собирать!");
         var9.add(var1 + "! Как только заиграет музыка, мои лапы сами пойдут в пляс!");
         var9.add("Крутая пластинка! Построй музыкальный уголок на базе для всех наших треков!");
      } else if (var0.endsWith("_smithing_template")) {
         var10 = "радость";
         var11 = 8;
         if (var0.contains("netherite_upgrade")) {
            var9.add(var1 + "! Главный шаблон из бастиона, без него алмазку в незерит не улучшить!");
            var9.add("Обязательно скопируй этот шаблон с семью алмазами и незераком, прежде чем тратить!");
            var9.add("Улучшение до незерита! Очень редкая и важная табличка!");
         } else {
            var9.add(var1 + "! На столе кузнеца можно украсить броню уникальным узором!");
            var9.add("Стильный кузнечный шаблон! Выбери любой рудный цвет и стань самым модным в мире!");
            var9.add(var1 + "! Можно скопировать на верстаке с алмазами, чтобы украсить весь сет!");
         }
      } else if (var0.endsWith("_pottery_sherd") || var0.equals("decorated_pot")) {
         var10 = "радость";
         var11 = 7;
         var9.add(var1 + "! Древняя археологическая находка! Из четырех черепков можно собрать узорную вазу!");
         var9.add("Ух ты, " + var1 + "! Настоящий экспонат для нашего домашнего музея!");
         var9.add(var1 + "! А в готовую узорную вазу можно даже спрятать стак предметов!");
      } else if (var5 instanceof SpawnEggItem || var0.endsWith("_spawn_egg")) {
         var10 = "удивление";
         var11 = 8;
         var9.add(var1 + "! Одно нажатие по земле, и прямо тут появится это существо!");
         var9.add("Волшебное яйцо призыва! " + var1 + ", только смотри не выпусти кого-нибудь опасного дома!");
         var9.add("Ого, " + var1 + "! В выживании такое не найти, магия творческого режима!");
      } else if (var5 instanceof EnchantedBookItem || var0.equals("enchanted_book")) {
         var10 = "радость";
         var11 = 8;
         var9.add("Зачарованная книга! Неси на наковальню, усилим броню или кирку.");
         var9.add("Светится чарами! Глянь на наковальне, что за чар выпал.");
         var9.add("Книжка с чарами! Пригодится в хозяйстве.");
      } else if (var5 instanceof PotionItem || var5 instanceof TippedArrowItem || var0.contains("potion")) {
         var10 = "удивление";
         var11 = 7;
         if (var0.contains("splash")) {
            var9.add(var1 + "! Взрывное зелье, кидаешь под ноги или во врага и срабатывает мгновенно!");
         } else if (var0.contains("lingering")) {
            var9.add(var1 + "! Туманное зелье с дыханием дракона, оставляет целое облако эффекта!");
         } else if (var5 instanceof TippedArrowItem) {
            var9.add(var1 + "! Стрелы с эффектом зелья, врагам точно не понравится!");
         } else {
            var9.add(var1 + "! Выпей в нужный момент, алхимия не раз спасала в сложных боях!");
         }

         var9.add("Буль-буль! " + var1 + " светится так загадочно, надеюсь это полезный эффект!");
         var9.add("Алхимический коктейль! " + var1 + " всегда приятно иметь в запасе!");
      } else if (var5 instanceof SwordItem) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! Верный клинок для ближнего боя" + (var8 != null ? " из " + var8 : "") + "!");
         var9.add("Острый " + var1 + "! С ним ни зомби, ни паутина не страшны!");
         var9.add(var1 + "! Добавь сюда Остроту и Добычу, и монстры сами разбегутся!");
         var9.add("Хорошее оружие! Держи " + var1 + " на первом слоте, чтобы всегда успеть ударить!");
      } else if (var5 instanceof PickaxeItem) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! Главный инструмент для шахты, без кирки в майнкрафте никуда!");
         var9.add("Крепкий " + var1 + "! Пойдем добывать алмазы и обсидиан!");
         var9.add(var1 + "! Если повесить Эффективность и Удачу, пещеры будут таять на глазах!");
         var9.add("Отличная кирка! Стук-стук по камню, и полные карманы руды!");
      } else if (var5 instanceof AxeItem) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! И деревья рубит мигом, и по врагам бьет мощно, да еще и щиты пробивает!");
         var9.add("Универсальный " + var1 + "! А правой кнопкой можно счищать кору с бревен!");
         var9.add(var1 + "! Незаменимый инструмент для лесоруба и воина!");
      } else if (var5 instanceof ShovelItem) {
         var10 = "спокойно";
         var11 = 15;
         var9.add(var1 + "! Земля, песок и гравий с ней разлетаются за секунду!");
         var9.add("Полезная лопата! А еще ей можно делать красивые тропинки на траве и тушить костры!");
         var9.add(var1 + "! Копать фундамент под дом без нее было бы мучением!");
      } else if (var5 instanceof HoeItem) {
         var10 = "спокойно";
         var11 = 7;
         var9.add(var1 + "! Не только для грядок, мотыгой еще быстрее всего ломаются листва, сено и скалк!");
         var9.add("Фермерский инструмент! Вспахал землю у воды, посадил пшеницу и еда обеспечена!");
         var9.add(var1 + "! Многие ее недооценивают, а зря, в древнем городе без мотыги никак!");
      } else if (var5 instanceof BowItem || var5 instanceof CrossbowItem) {
         var10 = "радость";
         var11 = 8;
         var9.add(var1 + "! Лучший способ разобраться с крипером или гастом с безопасного расстояния!");
         var9.add("Дальнобойная штука! Не забудь запастись стрелами" + (var5 instanceof CrossbowItem ? " или фейерверками" : "") + "!");
         var9.add(var1 + "! Меткий выстрел решает половину боя еще до того, как враг добежит!");
      } else if (var5 instanceof ShieldItem) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! Блокирует стрелы скелетов и даже взрыв крипера! Спасал нас тысячу раз!");
         var9.add("Надежная защита! На верстаке к щиту можно прикрепить красивое знамя!");
         var9.add(var1 + "! Держи во второй руке и не бойся засад в темных пещерах!");
      } else if (var5 instanceof FishingRodItem) {
         var10 = "радость";
         var11 = 10;
         var9.add(var1 + "! УРА, РЫБАЛКА! Я готов сидеть у воды хоть весь день ради свежей трески!");
         var9.add("Удочка! Кроме вкусной рыбки можно выловить седла, бирки и зачарованные книги!");
         var9.add(var1 + "! Пойдем на бережок, закинем поплавок и отдохнем!");
      } else if (var5 instanceof ShearsItem) {
         var10 = "радость";
         var11 = 15;
         var9.add(var1 + "! Стричь овечек, добывать листву, паутину и соты из ульев!");
         var9.add("Острые ножницы! Чик-чик, и шерсть в кармане, только мои усы не подстригай!");
         var9.add(var1 + "! А еще ими можно вырезать рожицу на тыкве!");
      } else if (var5 instanceof ArmorItem || var0.endsWith("_horse_armor") || var0.equals("wolf_armor")) {
         var10 = "радость";
         var11 = 15;
         if (!var0.contains("horse_armor") && !var0.contains("wolf_armor")) {
            var9.add(var1 + "! Крепкая защита" + (var8 != null ? " из " + var8 : "") + ", всегда надевай перед боем!");
            var9.add("Отличный элемент брони! " + var1 + " на столе кузнеца можно еще и узором украсить!");
            var9.add(var1 + "! Зачаруй на Защиту и Починку, и нам море по колено!");
            if (var0.startsWith("golden_")) {
               var9.add("Золотая броня! В Незере надень хоть одну часть, и пиглины будут считать тебя своим!");
            } else if (var0.startsWith("leather_")) {
               var9.add("Кожаная броня! Ее можно покрасить в любой цвет, а кожаные сапоги не дают провалиться в рыхлый снег!");
            }
         } else {
            var9.add(var1 + "! Отличная защита для нашего четвероногого друга!");
            var9.add("Стильная броня для питомца! " + var1 + " убережет от лишних царапин!");
            var9.add(var1 + "! Выглядит внушительно и красиво!");
         }
      } else if (var5 != null && var2.has(DataComponents.FOOD)) {
         FoodProperties var20 = (FoodProperties)var2.get(DataComponents.FOOD);
         boolean var13 = var0.equals("beef")
            || var0.equals("porkchop")
            || var0.equals("chicken")
            || var0.equals("mutton")
            || var0.equals("rabbit")
            || var0.equals("potato");
         if (var13) {
            var10 = "вопрос";
            var11 = 10;
            var9.add(var1 + "! Сырое есть не очень, давай пожарим в печке или коптильне, будет в три раза сытнее!");
            var9.add("Сырая еда! Попроси меня приготовить еду, я сам пожарю " + var1 + " до золотистой корочки!");
            var9.add(var1 + "! В сыром виде так себе, а вот жареное будет просто пальчики оближешь!");
         } else {
            var10 = "радость";
            var11 = 10;
            int var14 = var20 != null ? var20.comp_2491() : 2;
            var9.add(var1 + "! Ммм, выглядит очень аппетитно, я бы с радостью перекусил!");
            var9.add("Вкусняшка! " + var1 + (var14 >= 6 ? " отлично утоляет голод и дает кучу сил!" : " хорошо подойдет для быстрого перекуса!"));
            var9.add(var1 + "! Запасай еду в поход, на голодный желудок особо не попрыгаешь!");
            var9.add("Мяу, " + var1 + "! От одного вида живот заурчал!");
         }
      } else if (var5 instanceof BucketItem || var0.endsWith("_bucket")) {
         var10 = "радость";
         var11 = 3;
         var9.add(var1 + "! Ведро в майнкрафте это мультитул: вода, лава, молоко и даже рыбки!");
         var9.add("Полезная штука! " + var1 + " всегда стоит держать под рукой на панели!");
         var9.add(var1 + "! Особенно круто ловить падение ведром воды, если успеешь нажать!");
      } else if (var5 instanceof BoatItem || var0.endsWith("_boat") || var0.endsWith("_raft")) {
         var10 = "радость";
         var11 = 8;
         var9.add(var1 + "! Спускай на воду, и поплывем искать новые земли и сокровища!");
         var9.add("Отличный транспорт! " + var1 + " вместит нас обоих без проблем!");
         var9.add(var1 + "! А на льду это вообще самый быстрый транспорт в мире!");
      } else if (var5 instanceof MinecartItem || var0.endsWith("_minecart")) {
         var10 = "радость";
         var11 = 4;
         var9.add(var1 + "! Ставь на рельсы и запускай наш подземный экспресс!");
         var9.add("Железнодорожная техника! " + var1 + " пригодится для катания и перевозки грузов!");
         var9.add(var1 + "! Обожаю кататься на вагонетках по длинным тоннелям!");
      } else if (var0.endsWith("_bed")) {
         var10 = "радость";
         var11 = 11;
         var9.add(var1 + "! Мягкая и уютная! Пропустит ночь и сохранит точку возрождения!");
         var9.add("Кроватка" + (var6 != null ? " " + var6 + " цвета" : "") + "! Только в Незере и Энде на нее не ложись, а то бахнет!");
         var9.add(var1 + "! Так и хочется свернуться на ней клубочком и подремать!");
         var9.add("Поспишь в ней и фантомы прилетать не будут! Удобно!");
      } else if (var0.endsWith("shulker_box")) {
         var10 = "радость";
         var11 = 4;
         var9.add(var1 + "! Переносной рюкзак из Энда! Сломаешь, а все вещи внутри останутся на месте!");
         var9.add("Лучшее изобретение для путешественника! " + var1 + " увеличивает инвентарь в разы!");
         var9.add(var1 + "! Можно раскрасить их в разные цвета под ресурсы, красота!");
      } else if (var0.endsWith("_wool")
         || var0.endsWith("_carpet")
         || var0.contains("concrete")
         || var0.contains("terracotta")
         || var0.contains("glass")
         || var0.endsWith("_candle")
         || var0.endsWith("_banner")
         || var5 instanceof DyeItem
         || var0.endsWith("_dye")) {
         var10 = "радость";
         var11 = 15;
         String var19 = var6 != null ? " Красивый " + var6 + " оттенок!" : "";
         if (var0.endsWith("_wool") || var0.endsWith("_carpet")) {
            var9.add(var1 + "! Мягко, а ещё шерсть глушит шаги от скалк-сенсоров!" + var19);
            var9.add("Люблю ковры и шерсть, лапам приятно!" + var19);
            var9.add(var1 + "! Норм для пола и стен на базе.");
         } else if (var0.contains("glass")) {
            var9.add(var1 + "! Прозрачно, только ломай шёлковым касанием, а то разобьётся." + var19);
            var9.add("Стекло! Сразу светло и видно всех криперов снаружи." + var19);
            var9.add(var1 + "! Можно ещё над маяком поставить, покрасит луч.");
         } else if (var0.endsWith("_candle")) {
            var9.add(var1 + "! Зажигай огнивом, можно ставить до четырёх штук и даже на торт.");
            var9.add("Свечка! Неплохой декор для дома." + var19);
            var9.add(var1 + "! Делается из сот и нитки.");
         } else if (var0.endsWith("_banner")) {
            var9.add(var1 + "! Флаг нашего отряда! Его можно украсить на ткацком станке и повесить на щит!");
            var9.add("Стильное знамя!" + var19 + " Ткни по нему картой, и на карте появится метка!");
            var9.add(var1 + "! Гордо развевается на ветру!");
         } else if (!(var5 instanceof DyeItem) && !var0.endsWith("_dye")) {
            var9.add(var1 + "! Яркий декоративный блок для стильных построек!" + var19);
            var9.add("Отличный цвет!" + var19 + " С " + var1 + " любая база будет выглядеть как с картинки!");
            var9.add(var1 + "! Строители обожают этот материал за сочный цвет!");
         } else {
            var9.add(var1 + "! Можно красить шерсть, кожу, стекло, бетон, ошейники волков и даже текст на табличках!");
            var9.add("Яркая краска!" + var19 + " Добавим красок в наш мир!");
            var9.add(var1 + "! Люблю яркие цвета, сразу веселее строить!");
         }
      } else if (var0.contains("redstone")
         || var0.contains("piston")
         || var0.contains("observer")
         || var0.contains("dispenser")
         || var0.contains("dropper")
         || var0.contains("hopper")
         || var0.contains("repeater")
         || var0.contains("comparator")
         || var0.contains("rail")
         || var0.contains("lever")
         || var0.endsWith("_button")
         || var0.endsWith("_pressure_plate")
         || var0.contains("daylight_detector")
         || var0.contains("tripwire")
         || var0.equals("target")) {
         var10 = "удивление";
         var11 = 7;
         if (var0.contains("rail")) {
            var9.add(var1 + "! Прокладывай железную дорогу, и будем гонять на вагонетках!");
            var9.add("Рельсы! С энергорельсами и красным факелом можно сделать скоростное метро!");
            var9.add(var1 + "! Я всегда готов прокатиться, как достроишь путь!");
         } else if (var0.contains("hopper")) {
            var9.add(var1 + "! Воронка! Засасывает предметы сверху и сама перекладывает в сундуки и печки!");
            var9.add("Сердце любой автофермы и автосортировки! Забирает все без устали!");
            var9.add(var1 + "! С воронками можно автоматизировать почти всю базу!");
         } else {
            var9.add(var1 + "! Механизм редстоуна! С ним можно строить секретные двери, ловушки и автофермы!");
            var9.add("Умная инженерная штука! " + var1 + " заставляет весь мир двигаться сам!");
            var9.add(var1 + "! Я в схемах еще учусь, но выглядит очень технологично!");
            var9.add("Редстоун-магия! Подал сигнал, и все заработало!");
         }
      } else if (var0.endsWith("_door")
         || var0.endsWith("_trapdoor")
         || var0.endsWith("_fence")
         || var0.endsWith("_fence_gate")
         || var0.endsWith("_sign")
         || var0.equals("ladder")
         || var0.endsWith("_stairs")
         || var0.endsWith("_slab")
         || var0.endsWith("_wall")) {
         var10 = "спокойно";
         var11 = 15;
         if (var0.endsWith("_sign")) {
            var9.add(var1 + "! Повесь такую табличку на сундук и напиши что там хранить, я все прочитаю и запомню!");
            var9.add("Табличка! Удобно подписывать комнаты, сундуки и оставлять смешные записки!");
            var9.add(var1 + "! А светящимся чернильным мешком текст на ней можно сделать светящимся!");
         } else if (var0.endsWith("_door") || var0.endsWith("_trapdoor")) {
            var9.add(var1 + "! Открывай и закрывай за собой, чтобы криперы в гости не зашли!");
            var9.add("Удобный элемент дома! " + var1 + " отлично защищает вход и украшает интерьер!");
            var9.add(var1 + "! Люки еще круто использовать как полки, ставни и декор!");
         } else if (!var0.endsWith("_fence") && !var0.endsWith("_fence_gate") && !var0.endsWith("_wall")) {
            var9.add(var1 + "! Удобно для плавных переходов, крыш и аккуратной архитектуры!");
            var9.add("Хорошая строительная деталь! " + var1 + " делает постройки гораздо объемнее и красивее!");
            var9.add(var1 + "! В камнерезе или на верстаке таких можно наделать сколько угодно!");
         } else {
            var9.add(var1 + "! Надежная ограда! Монстры не перепрыгнут, и животные с фермы не разбегутся!");
            var9.add(var1 + "! К забору еще можно привязывать поводки с лошадьми и лодками!");
            var9.add("Красивое ограждение! Сразу придает базе законченный вид!");
         }
      } else if (var0.endsWith("_seeds")
         || var0.contains("flower")
         || var0.contains("tulip")
         || var0.equals("poppy")
         || var0.equals("dandelion")
         || var0.equals("blue_orchid")
         || var0.equals("allium")
         || var0.equals("azure_bluet")
         || var0.equals("oxeye_daisy")
         || var0.equals("cornflower")
         || var0.equals("lily_of_the_valley")
         || var0.equals("wither_rose")
         || var0.equals("sunflower")
         || var0.equals("lilac")
         || var0.equals("rose_bush")
         || var0.equals("peony")
         || var0.equals("pink_petals")
         || var0.contains("torchflower")
         || var0.contains("pitcher")
         || var0.contains("mushroom")
         || var0.contains("coral")
         || var0.contains("fern")
         || var0.contains("vine")
         || var0.contains("moss")
         || var0.contains("kelp")
         || var0.contains("seagrass")
         || var0.equals("wheat")
         || var0.equals("nether_wart")
         || var0.equals("chorus_fruit")
         || var0.equals("chorus_flower")) {
         var10 = "радость";
         var11 = 9;
         if (var0.endsWith("_seeds")) {
            var9.add(var1 + "! Сажай на вспаханную землю рядом с водой, и скоро соберем отличный урожай!");
            var9.add("Семена! А еще курочки за них готовы бегать за тобой хоть на край света!");
            var9.add(var1 + "! Хорошая ферма начинается с одного зернышка!");
         } else if (var0.contains("coral")) {
            var9.add(var1 + "! Яркий морской коралл! Вне воды он быстро сереет и засыхает!");
            var9.add("Красота из теплого океана! " + var1 + " потрясающе смотрится в аквариуме!");
            var9.add(var1 + "! Коралловые рифы это самые красочные места под водой!");
         } else if (var0.contains("mushroom")) {
            var9.add(var1 + "! Из красного и коричневого грибов с миской выходит вкусный грибной суп!");
            var9.add("Грибочек! Посыпь костной мукой в тени, и вырастет гигантский гриб-домик!");
            var9.add(var1 + "! Любит тень, пещеры и темные леса!");
         } else if (var0.equals("wither_rose")) {
            var10 = "испуг";
            var11 = 5;
            var9.add("Роза иссушения! Очень красивая, но НЕ НАСТУПАЙ, она накладывает иссушение!");
            var9.add("Опасный черный цветок! Зато из него делают черный краситель и хитрые фермы!");
         } else {
            var9.add(var1 + "! Красивый цветок, пчёлам рядом понравится.");
            var9.add("Симпатичный цветок, можно в горшок поставить или на краситель пустить.");
            var9.add(var1 + "! Неплохо смотрится возле базы.");
         }
      } else if (var0.endsWith("_head") || var0.endsWith("_skull")) {
         var10 = "удивление";
         var11 = 5;
         var9.add(var1 + "! Жутковатый, но очень крутой трофей! Поставь на нотный блок, услышишь звук этого моба!");
         var9.add("Ого, " + var1 + "! Если надеть на голову, мобы этого вида будут замечать тебя только вблизи!");
         var9.add("Коллекционный трофей! " + var1 + " отлично украсит нашу залу славы!");
      } else if (var0.contains("stone")
         || var0.contains("brick")
         || var0.contains("tuff")
         || var0.contains("basalt")
         || var0.contains("prismarine")
         || var0.contains("quartz")
         || var0.contains("granite")
         || var0.contains("diorite")
         || var0.contains("andesite")
         || var0.contains("calcite")
         || var0.contains("dripstone")
         || var0.contains("purpur")
         || var0.contains("mud")) {
         var10 = "спокойно";
         var11 = 15;
         var9.add(var1 + "! Крепкий и красивый каменный блок, идеально для замков, башен и дорожек!");
         var9.add("Отличная фактура! " + var1 + " можно нарезать в камнерезе на ступени, плиты и ограды!");
         var9.add(var1 + "! С таким материалом база будет выглядеть по-настоящему солидно!");
         var9.add("Прочный блок! " + var1 + " хорошо держится и отлично сочетается с деревом!");
      } else if (!var0.equals("gunpowder")
         && !var0.equals("bone")
         && !var0.equals("bone_meal")
         && !var0.equals("string")
         && !var0.equals("spider_eye")
         && !var0.equals("fermented_spider_eye")
         && !var0.equals("slime_ball")
         && !var0.equals("magma_cream")
         && !var0.equals("ghast_tear")
         && !var0.equals("phantom_membrane")
         && !var0.equals("blaze_powder")
         && !var0.equals("prismarine_shard")
         && !var0.equals("prismarine_crystals")
         && !var0.equals("ink_sac")
         && !var0.equals("glow_ink_sac")
         && !var0.equals("feather")
         && !var0.equals("leather")
         && !var0.equals("rabbit_hide")
         && !var0.equals("rabbit_foot")
         && !var0.equals("shulker_shell")
         && !var0.equals("nautilus_shell")
         && !var0.equals("echo_shard")
         && !var0.equals("disc_fragment_5")
         && !var0.equals("armadillo_scute")
         && !var0.equals("turtle_scute")
         && !var0.equals("dragon_breath")) {
         var10 = "вопрос";
         var11 = 7;
         if (var3 != null && var3.getLightEmission() >= 8) {
            var10 = "радость";
            var11 = 8;
            var9.add(var1 + "! Ярко светит, мобы рядом не заспавнятся.");
            var9.add("Хороший свет от " + var1 + ", на базе пригодится!");
         }

         if (var3 != null) {
            try {
               if (var3.getBlock().defaultDestroyTime() >= 10.0F) {
                  var9.add(var1 + "! Прочная штука, просто так не сломаешь.");
               }
            } catch (Throwable var15) {
            }
         }

         var9.add("Это " + var1 + ". Пригодится в хозяйстве!");
         var9.add("Хм, " + var1 + ". Интересная штука.");
         var9.add(var1 + "! Кидай в сундук, лишним не будет.");
         var9.add("О, " + var1 + "! Если придумаешь куда применить, зови.");
      } else {
         var10 = "радость";
         var11 = 7;
         var9.add(var1 + "! Ценный трофей и ингредиент для крафта или зельеварения!");
         var9.add("Отличная добыча! " + var1 + " точно пригодится на верстаке или в зельеварке!");
         var9.add(var1 + "! Не выкидывай, сложи в сундук с редкими материалами!");
         var9.add("Полезный компонент! Из " + var1 + " делаются очень крутые вещи!");
      }

      if (var4 != null && !var4.isEmpty()) {
         var9.addAll(var4);
      }

      return new BoryaInspectDialogueHelper.Reply(var10, var11, var9);
   }

   private static List<String> collectBlockStateFlavor(BlockState var0, String var1) {
      ArrayList var2 = new ArrayList();
      if (var0 == null) {
         return var2;
      }

      if (var0.getBlock() instanceof CropBlock var3) {
         if (var3.isMaxAge(var0)) {
            var2.add(var1 + " уже полностью созрели! Самое время собирать урожай!");
         } else {
            var2.add(var1 + " еще подрастают! Посыпь костной мукой, если хочешь ускорить!");
         }
      }

      if (var0.hasProperty(BlockStateProperties.LIT) && Boolean.TRUE.equals(var0.getValue(BlockStateProperties.LIT))) {
         var2.add(var1 + " сейчас вовсю горит! Тепло идет прямо до моих усов!");
      }

      if (var0.hasProperty(BlockStateProperties.POWERED) && Boolean.TRUE.equals(var0.getValue(BlockStateProperties.POWERED))) {
         var2.add("О, смотри, " + var1 + " прямо сейчас под сигналом редстоуна!");
      }

      if (var0.hasProperty(BlockStateProperties.HAS_RECORD) && Boolean.TRUE.equals(var0.getValue(BlockStateProperties.HAS_RECORD))) {
         var2.add("Внутри проигрывателя уже крутится пластинка! Пойдем танцевать!");
      }

      return var2;
   }

   private static List<String> collectItemStackFlavor(ItemStack var0, String var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && !var0.isEmpty()) {
         ItemEnchantments var3 = (ItemEnchantments)var0.get(DataComponents.ENCHANTMENTS);
         if (var3 != null && !var3.isEmpty()) {
            var2.add("Ого, " + var1 + " еще и зачарован! Красиво переливается магией, береги его!");
         }

         if (var0.isDamageableItem() && var0.getMaxDamage() > 0) {
            float var4 = 1.0F - (float)var0.getDamageValue() / var0.getMaxDamage();
            if (var4 <= 0.18F) {
               var2.add("Осторожнее, " + var1 + " уже почти сломался! Срочно почини на наковальне или Починкой!");
            }
         }

         if (var0.getCount() >= 64) {
            var2.add("Целый полный стак! " + var1 + " у нас с хорошим запасом!");
         }

         return var2;
      } else {
         return var2;
      }
   }

   private static void speakAndEmote(BoryaEntity var0, ServerLevel var1, String var2, List<String> var3, String var4, int var5, Vec3 var6) {
      if (var3 != null && !var3.isEmpty()) {
         String var7 = var0.getUUID().toString() + "|" + var2;
         int var8 = LAST_LINE_BY_KEY.getOrDefault(var7, -1);
         int var9;
         if (var3.size() == 1) {
            var9 = 0;
         } else if (var8 < 0) {
            var9 = RNG.nextInt(var3.size());
         } else {
            var9 = (var8 + 1) % var3.size();
         }

         LAST_LINE_BY_KEY.put(var7, var9);
         if (LAST_LINE_BY_KEY.size() > 2048) {
            LAST_LINE_BY_KEY.clear();
         }

         if (var1 != null) {
            BoryaReactionAnimHelper.playEmote(var0, var1, var5, 52);
         }

         int var10 = resolveEyeTrick(var4, var5);
         AddonSpeech.speakExact(var0, (String)var3.get(var9), var4, var10, null, var6);
      }
   }

   private static int resolveEyeTrick(String var0, int var1) {
      if ("испуг".equals(var0) || "страх".equals(var0) || var1 == 5 || var1 == 1) {
         return 16;
      } else if (var1 == 14) {
         return 5;
      } else if ("удивление".equals(var0)) {
         return 6;
      } else if ("грусть".equals(var0) || var1 == 16) {
         return 14;
      } else if (var1 == 11) {
         return 2;
      } else if (var1 == 10 || var1 == 9) {
         return 4;
      } else if (var1 == 4 || var1 == 12 || "радость".equals(var0)) {
         return 9;
      } else {
         return var1 == 8 ? 3 : 8;
      }
   }

   private static String safeItemName(ItemStack var0) {
      try {
         String var1 = var0.getHoverName().getString();
         if (var1 != null && !var1.isBlank()) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return "этот предмет";
   }

   private static String safeBlockName(Block var0) {
      try {
         String var1 = var0.getName().getString();
         if (var1 != null && !var1.isBlank()) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return "этот блок";
   }

   private static String extractColorRu(String var0) {
      if (var0.contains("light_blue")) {
         return "голубой";
      } else if (var0.contains("light_gray")) {
         return "светло-серый";
      } else if (var0.contains("white")) {
         return "белый";
      } else if (var0.contains("orange")) {
         return "оранжевый";
      } else if (var0.contains("magenta")) {
         return "пурпурный";
      } else if (var0.contains("yellow")) {
         return "желтый";
      } else if (var0.contains("lime")) {
         return "лаймовый";
      } else if (var0.contains("pink")) {
         return "розовый";
      } else if (var0.contains("gray")) {
         return "серый";
      } else if (var0.contains("cyan")) {
         return "бирюзовый";
      } else if (var0.contains("purple")) {
         return "фиолетовый";
      } else if (var0.contains("blue")) {
         return "синий";
      } else if (var0.contains("brown")) {
         return "коричневый";
      } else if (var0.contains("green")) {
         return "зеленый";
      } else if (var0.contains("red")) {
         return "красный";
      } else {
         return var0.contains("black") ? "черный" : null;
      }
   }

   private static String extractWoodRu(String var0) {
      if (var0.contains("dark_oak")) {
         return "темного дуба";
      } else if (var0.contains("oak")) {
         return "дуба";
      } else if (var0.contains("spruce")) {
         return "ели";
      } else if (var0.contains("birch")) {
         return "березы";
      } else if (var0.contains("jungle")) {
         return "тропического дерева";
      } else if (var0.contains("acacia")) {
         return "акации";
      } else if (var0.contains("mangrove")) {
         return "мангрового дерева";
      } else if (var0.contains("cherry")) {
         return "вишни";
      } else if (var0.contains("bamboo")) {
         return "бамбука";
      } else if (var0.contains("crimson")) {
         return "багрового гриба";
      } else if (var0.contains("warped")) {
         return "искаженного гриба";
      } else {
         return var0.contains("azalea") ? "азалии" : null;
      }
   }

   private static String extractMaterialRu(String var0) {
      if (var0.startsWith("netherite_")) {
         return "незерита";
      } else if (var0.startsWith("diamond_")) {
         return "алмазов";
      } else if (var0.startsWith("iron_")) {
         return "железа";
      } else if (var0.startsWith("golden_")) {
         return "золота";
      } else if (var0.startsWith("stone_")) {
         return "камня";
      } else if (var0.startsWith("wooden_")) {
         return "дерева";
      } else if (var0.startsWith("leather_")) {
         return "кожи";
      } else if (var0.startsWith("chainmail_")) {
         return "кольчуги";
      } else {
         return var0.startsWith("turtle_") ? "черепашьих щитков" : null;
      }
   }

   private record Reply(String mood, int emoteId, List<String> lines) {
   }
}
