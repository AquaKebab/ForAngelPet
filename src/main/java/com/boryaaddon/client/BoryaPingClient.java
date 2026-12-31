package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_1263;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1472;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1646;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1690;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2302;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_4836;
import net.minecraft.class_7923;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3675.class_307;

public final class BoryaPingClient {
   private static final double PING_RANGE = 20.0;
   private static class_304 pingWheelKey;
   private static volatile boolean registered;

   private BoryaPingClient() {
   }

   public static void registerClient() {
      if (!registered) {
         registered = true;
         pingWheelKey = KeyBindingHelper.registerKeyBinding(new class_304("Метка для Бори (Ping)", class_307.field_1672, 2, "Боря: Навыки"));
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
            if (var0 != null && var0.field_1724 != null && var0.field_1687 != null && var0.field_1755 == null) {
               if (pingWheelKey != null && !isDefaultMiddleMouse()) {
                  while (pingWheelKey.method_1436()) {
                     openPingWheel(var0);
                  }
               } else if (pingWheelKey != null) {
                  while (pingWheelKey.method_1436()) {
                  }
               }
            }
         });
      }
   }

   private static boolean isDefaultMiddleMouse() {
      if (pingWheelKey == null) {
         return true;
      }

      String var0 = pingWheelKey.method_1428();
      return "key.mouse.middle".equals(var0);
   }

   public static boolean tryInterceptMiddleClick(class_310 var0) {
      if (var0 == null || var0.field_1724 == null || var0.field_1687 == null || var0.field_1755 != null) {
         return false;
      } else if (!isDefaultMiddleMouse()) {
         return false;
      } else {
         boolean var1 = var0.field_1724.method_7337();
         if (var1 && !var0.field_1724.method_5715()) {
            return false;
         } else {
            return !hasBoryaInClientWorld(var0) ? false : openPingWheel(var0);
         }
      }
   }

   private static boolean hasBoryaInClientWorld(class_310 var0) {
      class_238 var1 = var0.field_1724.method_5829().method_1014(36.0);
      return !var0.field_1687.method_8390(BoryaEntity.class, var1, var0x -> var0x.method_5805() && !var0x.погиб() && !var0x.вОбмороке()).isEmpty();
   }

   public static boolean openPingWheel(class_310 var0) {
      if (var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         Object var1 = var0.method_1560();
         if (var1 == null) {
            var1 = var0.field_1724;
         }

         class_239 var2 = var1.method_5745(20.0, 1.0F, false);
         class_243 var3 = var1.method_5836(1.0F);
         class_243 var4 = var1.method_5828(1.0F);
         double var5 = 400.0;
         if (var2 != null && var2.method_17783() != class_240.field_1333) {
            var5 = Math.min(var5, var2.method_17784().method_1025(var3));
         }

         class_243 var7 = var3.method_1031(var4.field_1352 * 20.0, var4.field_1351 * 20.0, var4.field_1350 * 20.0);
         class_238 var8 = var1.method_5829().method_18804(var4.method_1021(20.0)).method_1014(1.0);
         class_3966 var9 = class_1675.method_18075(
            (class_1297)var1,
            var3,
            var7,
            var8,
            var1x -> var1x != null && var1x.method_5805() && !var1x.method_7325() && !(var1x instanceof BoryaEntity) && var1x != var0.field_1724,
            var5
         );
         if (var9 != null && var9.method_17782() != null) {
            class_1297 var10 = var9.method_17782();
            List var11 = buildEntityOptions(var10);
            if (!var11.isEmpty()) {
               String var17 = var10 instanceof class_1542 var18 ? var18.method_6983().method_7964().getString() : var10.method_5476().getString();
               var0.method_1507(new PingWheelScreen(var17, 1, var10.method_5628(), var10.method_24515(), var11));
               return true;
            }
         }

         if (var2 instanceof class_3965 var15 && var2.method_17783() == class_240.field_1332) {
            class_2338 var16 = var15.method_17777();
            class_2680 var12 = var0.field_1687.method_8320(var16);
            if (!var12.method_26215()) {
               List var13 = buildBlockOptions(var0, var16, var12);
               if (!var13.isEmpty()) {
                  String var14 = BoryaEmoteClient.formatBlockPingTitle(var12.method_26204().method_9518().getString(), var0, var16, var12);
                  var0.method_1507(new PingWheelScreen(var14, 0, -1, var16, var13));
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static List<PingWheelScreen.PingOption> buildEntityOptions(class_1297 var0) {
      ArrayList var1 = new ArrayList(4);
      if (var0 instanceof class_1542) {
         var1.add(new PingWheelScreen.PingOption("pickup_item", "Подбери это", -8726900));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (var0 instanceof class_1690) {
         var1.add(new PingWheelScreen.PingOption("board_boat", "Сядь / слезь с лодки", -9255440));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (var0 instanceof class_4836) {
         var1.add(new PingWheelScreen.PingOption("barter", "Поторгуй с ним", -865972));
         var1.add(new PingWheelScreen.PingOption("attack", "Атакуй!", -1546650));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (!(var0 instanceof class_1588) && !(var0 instanceof class_1569)) {
         boolean var2 = var0 instanceof class_1309 && !(var0 instanceof class_1657) && !(var0 instanceof BoryaEntity) && !(var0 instanceof class_1531);
         if (var0 instanceof class_1429 var6) {
            String var4 = class_7923.field_41177.method_10221(var6.method_5864()).method_12832().toLowerCase(Locale.ROOT);
            if ("cat".equals(var4) || "ocelot".equals(var4) || "wolf".equals(var4)) {
               var1.add(new PingWheelScreen.PingOption("fun_greet_pet", "Поздоровайся!", -25646));
            }

            if (var6 instanceof class_1472 var5 && var5.method_27072()) {
               var1.add(new PingWheelScreen.PingOption("shear", "Подстричь", -6560856));
            }

            label51:
            if (var6 instanceof class_1430) {
               if (var6 instanceof class_1296) {
                  class_1429 var7 = var6;
                  if (var7.method_6109()) {
                     break label51;
                  }
               }

               var1.add(new PingWheelScreen.PingOption("milk", "Подоить", -986881));
            }

            var1.add(new PingWheelScreen.PingOption("feed", "Покормить", -673423));
            var1.add(new PingWheelScreen.PingOption("attack", "Убить", -1546650));
            var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
            return var1;
         } else {
            if (var0 instanceof class_1646) {
               var1.add(new PingWheelScreen.PingOption("fun_wave_villager", "Помаши жителю", -25646));
               var1.add(new PingWheelScreen.PingOption("attack", "Убить", -1546650));
               var1.add(new PingWheelScreen.PingOption("inspect", "Посмотри на него", -5206273));
               return var1;
            }

            String var3 = class_7923.field_41177.method_10221(var0.method_5864()).method_12832().toLowerCase(Locale.ROOT);
            if ("iron_golem".equals(var3) || "snow_golem".equals(var3)) {
               var1.add(new PingWheelScreen.PingOption("fun_greet_pet", "Поздоровайся!", -25646));
            }

            if (var2) {
               var1.add(new PingWheelScreen.PingOption("attack", "Убить", -1546650));
            }

            var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
            return var1;
         }
      } else {
         var1.add(new PingWheelScreen.PingOption("attack", "Атакуй!", -1546650));
         var1.add(new PingWheelScreen.PingOption("inspect", "Осмотри врага", -5206273));
         return var1;
      }
   }

   private static List<PingWheelScreen.PingOption> buildBlockOptions(class_310 var0, class_2338 var1, class_2680 var2) {
      ArrayList var3 = new ArrayList(4);
      class_2248 var4 = var2.method_26204();
      String var5 = class_7923.field_41175.method_10221(var4).method_12832().toLowerCase(Locale.ROOT);
      if (var4 == class_2246.field_10316 || var4 == class_2246.field_10027) {
         var3.add(new PingWheelScreen.PingOption("enter_portal", "Зайди в портал", -3834881));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.endsWith("_bed")) {
         var3.add(new PingWheelScreen.PingOption("fun_bed_jump", "Попрыгай на кровати!", -25646));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("bell")) {
         var3.add(new PingWheelScreen.PingOption("fun_ring_bell", "Позвони в колокол!", -865972));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("note_block")) {
         var3.add(new PingWheelScreen.PingOption("fun_play_note", "Сыграй мелодию!", -25646));
         var3.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("jukebox")) {
         var3.add(new PingWheelScreen.PingOption("fun_dance", "Потанцуй!", -25646));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("campfire") || var5.equals("soul_campfire")) {
         var3.add(new PingWheelScreen.PingOption("fun_warm_paws", "Погрей лапки", -21914));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("slime_block")) {
         var3.add(new PingWheelScreen.PingOption("fun_slime_bounce", "Попрыгай на слизи!", -7608198));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("cake")) {
         var3.add(new PingWheelScreen.PingOption("fun_sniff_cake", "Полюбуйся тортом", -25646));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("carved_pumpkin") || var5.equals("jack_o_lantern")) {
         var3.add(new PingWheelScreen.PingOption("fun_pumpkin_face", "Скорчи рожицу!", -21914));
         var3.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("amethyst_block") || var5.equals("budding_amethyst")) {
         var3.add(new PingWheelScreen.PingOption("fun_chime_amethyst", "Позвени кристаллом!", -3107585));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("blast_furnace")) {
         var3.add(new PingWheelScreen.PingOption("smelt_ore", "Переплавь руду", -27057));
         var3.add(new PingWheelScreen.PingOption("smelt_collect", "Забери готовое", -8726900));
         var3.add(new PingWheelScreen.PingOption("smelt_fuel", "Пополни топливо", -865972));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("smoker")) {
         var3.add(new PingWheelScreen.PingOption("smelt_food", "Пожарь еду", -21914));
         var3.add(new PingWheelScreen.PingOption("smelt_collect", "Забери готовое", -8726900));
         var3.add(new PingWheelScreen.PingOption("smelt_fuel", "Пополни топливо", -865972));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var5.equals("furnace")) {
         var3.add(new PingWheelScreen.PingOption("smelt_ore", "Переплавь руду", -27057));
         var3.add(new PingWheelScreen.PingOption("smelt_food", "Пожарь еду", -21914));
         var3.add(new PingWheelScreen.PingOption("smelt_collect", "Забери готовое", -8726900));
         var3.add(new PingWheelScreen.PingOption("smelt_fuel", "Пополни топливо", -865972));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (var0.field_1687.method_8321(var1) instanceof class_1263 || var5.contains("chest") || var5.equals("barrel") || var5.contains("shulker_box")) {
         var3.add(new PingWheelScreen.PingOption("sort_chest", "Разбери сундук", -865972));
         var3.add(new PingWheelScreen.PingOption("stash_chest", "Сложи лишнее", -8726900));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (!(var4 instanceof class_2323)
         && !(var4 instanceof class_2533)
         && !(var4 instanceof class_2349)
         && !(var4 instanceof class_2401)
         && !(var4 instanceof class_2269)) {
         boolean var6 = var5.contains("ore")
            || var5.equals("ancient_debris")
            || var5.endsWith("_log")
            || var5.endsWith("_stem")
            || var4 instanceof class_2302 var7 && var7.method_9825(var2)
            || var5.equals("melon")
            || var5.equals("pumpkin")
            || var5.equals("amethyst_cluster");
         if (var6) {
            var3.add(new PingWheelScreen.PingOption("mine_block", "Добудь это", -8726900));
            if (var5.equals("amethyst_cluster")) {
               var3.add(new PingWheelScreen.PingOption("fun_chime_amethyst", "Позвени кристаллом!", -3107585));
            }

            var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
            var3.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
            return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
         } else {
            var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
            var3.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
            return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
         }
      } else {
         var3.add(new PingWheelScreen.PingOption("toggle_block", "Открой / нажми", -673423));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         var3.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }
   }
}
