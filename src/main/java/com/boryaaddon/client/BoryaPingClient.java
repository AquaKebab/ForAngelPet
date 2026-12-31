package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.HitResult.Type;
import com.mojang.blaze3d.platform.InputConstants.Type;

public final class BoryaPingClient {
   private static final double PING_RANGE = 20.0;
   private static KeyMapping pingWheelKey;
   private static volatile boolean registered;

   private BoryaPingClient() {
   }

   public static void registerClient() {
      if (!registered) {
         registered = true;
         pingWheelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("Метка для Бори (Ping)", Type.MOUSE, 2, "Боря: Навыки"));
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
            if (var0 != null && var0.player != null && var0.level != null && var0.screen == null) {
               if (pingWheelKey != null && !isDefaultMiddleMouse()) {
                  while (pingWheelKey.consumeClick()) {
                     openPingWheel(var0);
                  }
               } else if (pingWheelKey != null) {
                  while (pingWheelKey.consumeClick()) {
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

      String var0 = pingWheelKey.saveString();
      return "key.mouse.middle".equals(var0);
   }

   public static boolean tryInterceptMiddleClick(Minecraft var0) {
      if (var0 == null || var0.player == null || var0.level == null || var0.screen != null) {
         return false;
      } else if (!isDefaultMiddleMouse()) {
         return false;
      } else {
         boolean var1 = var0.player.isCreative();
         if (var1 && !var0.player.isShiftKeyDown()) {
            return false;
         } else {
            return !hasBoryaInClientWorld(var0) ? false : openPingWheel(var0);
         }
      }
   }

   private static boolean hasBoryaInClientWorld(Minecraft var0) {
      AABB var1 = var0.player.getBoundingBox().inflate(36.0);
      return !var0.level.getEntitiesOfClass(BoryaEntity.class, var1, var0x -> var0x.isAlive() && !var0x.погиб() && !var0x.вОбмороке()).isEmpty();
   }

   public static boolean openPingWheel(Minecraft var0) {
      if (var0 != null && var0.player != null && var0.level != null) {
         Object var1 = var0.getCameraEntity();
         if (var1 == null) {
            var1 = var0.player;
         }

         HitResult var2 = var1.pick(20.0, 1.0F, false);
         Vec3 var3 = var1.getEyePosition(1.0F);
         Vec3 var4 = var1.getViewVector(1.0F);
         double var5 = 400.0;
         if (var2 != null && var2.getType() != Type.MISS) {
            var5 = Math.min(var5, var2.getLocation().distanceToSqr(var3));
         }

         Vec3 var7 = var3.add(var4.x * 20.0, var4.y * 20.0, var4.z * 20.0);
         AABB var8 = var1.getBoundingBox().expandTowards(var4.scale(20.0)).inflate(1.0);
         EntityHitResult var9 = ProjectileUtil.getEntityHitResult(
            (Entity)var1,
            var3,
            var7,
            var8,
            var1x -> var1x != null && var1x.isAlive() && !var1x.isSpectator() && !(var1x instanceof BoryaEntity) && var1x != var0.player,
            var5
         );
         if (var9 != null && var9.getEntity() != null) {
            Entity var10 = var9.getEntity();
            List var11 = buildEntityOptions(var10);
            if (!var11.isEmpty()) {
               String var17 = var10 instanceof ItemEntity var18 ? var18.getItem().getHoverName().getString() : var10.getDisplayName().getString();
               var0.setScreen(new PingWheelScreen(var17, 1, var10.getId(), var10.blockPosition(), var11));
               return true;
            }
         }

         if (var2 instanceof BlockHitResult var15 && var2.getType() == Type.BLOCK) {
            BlockPos var16 = var15.getBlockPos();
            BlockState var12 = var0.level.getBlockState(var16);
            if (!var12.isAir()) {
               List var13 = buildBlockOptions(var0, var16, var12);
               if (!var13.isEmpty()) {
                  String var14 = BoryaEmoteClient.formatBlockPingTitle(var12.getBlock().getName().getString(), var0, var16, var12);
                  var0.setScreen(new PingWheelScreen(var14, 0, -1, var16, var13));
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static List<PingWheelScreen.PingOption> buildEntityOptions(Entity var0) {
      ArrayList var1 = new ArrayList(4);
      if (var0 instanceof ItemEntity) {
         var1.add(new PingWheelScreen.PingOption("pickup_item", "Подбери это", -8726900));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (var0 instanceof Boat) {
         var1.add(new PingWheelScreen.PingOption("board_boat", "Сядь / слезь с лодки", -9255440));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (var0 instanceof Piglin) {
         var1.add(new PingWheelScreen.PingOption("barter", "Поторгуй с ним", -865972));
         var1.add(new PingWheelScreen.PingOption("attack", "Атакуй!", -1546650));
         var1.add(new PingWheelScreen.PingOption("inspect", "Что это?", -5206273));
         return var1;
      }

      if (!(var0 instanceof Monster) && !(var0 instanceof Enemy)) {
         boolean var2 = var0 instanceof LivingEntity && !(var0 instanceof Player) && !(var0 instanceof BoryaEntity) && !(var0 instanceof ArmorStand);
         if (var0 instanceof Animal var6) {
            String var4 = BuiltInRegistries.ENTITY_TYPE.getKey(var6.getType()).getPath().toLowerCase(Locale.ROOT);
            if ("cat".equals(var4) || "ocelot".equals(var4) || "wolf".equals(var4)) {
               var1.add(new PingWheelScreen.PingOption("fun_greet_pet", "Поздоровайся!", -25646));
            }

            if (var6 instanceof Sheep var5 && var5.readyForShearing()) {
               var1.add(new PingWheelScreen.PingOption("shear", "Подстричь", -6560856));
            }

            label51:
            if (var6 instanceof AbstractCow) {
               if (var6 instanceof AgeableMob) {
                  Animal var7 = var6;
                  if (var7.isBaby()) {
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
            if (var0 instanceof Villager) {
               var1.add(new PingWheelScreen.PingOption("fun_wave_villager", "Помаши жителю", -25646));
               var1.add(new PingWheelScreen.PingOption("attack", "Убить", -1546650));
               var1.add(new PingWheelScreen.PingOption("inspect", "Посмотри на него", -5206273));
               return var1;
            }

            String var3 = BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType()).getPath().toLowerCase(Locale.ROOT);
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

   private static List<PingWheelScreen.PingOption> buildBlockOptions(Minecraft var0, BlockPos var1, BlockState var2) {
      ArrayList var3 = new ArrayList(4);
      Block var4 = var2.getBlock();
      String var5 = BuiltInRegistries.BLOCK.getKey(var4).getPath().toLowerCase(Locale.ROOT);
      if (var4 == Blocks.NETHER_PORTAL || var4 == Blocks.END_PORTAL) {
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

      if (var0.level.getBlockEntity(var1) instanceof Container || var5.contains("chest") || var5.equals("barrel") || var5.contains("shulker_box")) {
         var3.add(new PingWheelScreen.PingOption("sort_chest", "Разбери сундук", -865972));
         var3.add(new PingWheelScreen.PingOption("stash_chest", "Сложи лишнее", -8726900));
         var3.add(new PingWheelScreen.PingOption("come_here", "Иди сюда", -9255440));
         return BoryaEmoteClient.augmentBlockPingOptions(var3, var0, var1, var2);
      }

      if (!(var4 instanceof DoorBlock)
         && !(var4 instanceof TrapDoorBlock)
         && !(var4 instanceof FenceGateBlock)
         && !(var4 instanceof LeverBlock)
         && !(var4 instanceof ButtonBlock)) {
         boolean var6 = var5.contains("ore")
            || var5.equals("ancient_debris")
            || var5.endsWith("_log")
            || var5.endsWith("_stem")
            || var4 instanceof CropBlock var7 && var7.isMaxAge(var2)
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
