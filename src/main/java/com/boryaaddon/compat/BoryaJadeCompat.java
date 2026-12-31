package com.boryaaddon.compat;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.world.Container;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.config.IPluginConfig;

public final class BoryaJadeCompat implements IWailaPlugin {
   private static final Identifier UID = Identifier.fromNamespaceAndPath("boryaaddon", "borya_status");

   public void register(IWailaCommonRegistration var1) {
      var1.registerEntityDataProvider(BoryaJadeCompat.BoryaServerProvider.INSTANCE, BoryaEntity.class);
   }

   public void registerClient(IWailaClientRegistration var1) {
      var1.registerEntityComponent(BoryaJadeCompat.BoryaClientProvider.INSTANCE, BoryaEntity.class);
   }

   private enum BoryaClientProvider implements IEntityComponentProvider {
      INSTANCE;

      public void appendTooltip(ITooltip var1, EntityAccessor var2, IPluginConfig var3) {
         CompoundTag var4 = var2.getServerData();
         if (var4.getBooleanOr("borya_valid", false)) {
            String var5;
            if (var4.getBooleanOr("downed", false)) {
               var5 = "Без сил (нужна помощь)";
            } else if (var4.getBooleanOr("fainted", false)) {
               var5 = "В обмороке";
            } else if (var4.getBooleanOr("sleeping", false)) {
               var5 = "Спит";
            } else {
               String var6 = var4.getStringOr("order", "");
               var5 = var6 != null && !var6.isEmpty() ? mapOrderLabel(var6) : "Свободен";
            }

            var1.add(
               Component.literal("Статус: ")
                  .withStyle(ChatFormatting.GRAY)
                  .append(Component.literal(var5).withStyle(ChatFormatting.GOLD))
            );
            int var13 = (int)Math.round(var4.getDoubleOr("food", 0.0));
            int var7 = (int)Math.round(var4.getDoubleOr("energy", 0.0));
            int var8 = (int)Math.round(var4.getDoubleOr("rel", 0.0));
            var1.add(Component.literal(String.format("Сытость: %d%%  Энергия: %d%%  Дружба: %d%%", var13, var7, var8)).withStyle(ChatFormatting.YELLOW));
            if (var4.contains("bag_total")) {
               int var9 = var4.getIntOr("bag_used", 0);
               int var10 = var4.getIntOr("bag_total", 0);
               int var11 = var4.getIntOr("nether_lvl", 0);
               String var12 = String.format("Мешок: %d/%d", var9, var10) + (var11 > 0 ? String.format("  |  Ад ур. %d", var11) : "");
               var1.add(Component.literal(var12).withStyle(ChatFormatting.AQUA));
            }
         }
      }

      private static String mapOrderLabel(String var0) {
         return switch (var0) {
            case "HERD" -> "Уход за фермой";
            case "GARDEN" -> "Уход за огородом";
            case "FISH" -> "Рыбалка";
            case "CRAFT" -> "Крафт / плавка";
            case "MINE_TARGET" -> "Добыча руды";
            case "SORT_CHESTS" -> "Сортировка сундуков";
            default -> var0;
         };
      }

      public Identifier getUid() {
         return BoryaJadeCompat.UID;
      }
   }

   private enum BoryaServerProvider implements IServerDataProvider<EntityAccessor> {
      INSTANCE;

      public void appendServerData(CompoundTag var1, EntityAccessor var2) {
         if (var2.getEntity() instanceof BoryaEntity var3) {
            var1.putBoolean("borya_valid", true);
            var1.putFloat("hp", var3.getHealth());
            var1.putFloat("max_hp", var3.getMaxHealth());
            var1.putBoolean("fainted", var3.вОбмороке());
            var1.putBoolean("downed", var3.погиб());
            var1.putBoolean("sleeping", var3.isSleeping());

            try {
               var1.putDouble("food", var3.meters().value("сытость"));
               var1.putDouble("energy", var3.meters().value("энергия"));
               var1.putDouble("rel", var3.meters().value("отношения"));
            } catch (Throwable var8) {
            }

            try {
               Container var11 = var3.bag();
               if (var11 != null) {
                  int var5 = 0;

                  for (int var6 = 0; var6 < var11.getContainerSize(); var6++) {
                     if (!var11.getItem(var6).isEmpty()) {
                        var5++;
                     }
                  }

                  var1.putInt("bag_used", var5);
                  var1.putInt("bag_total", var11.getContainerSize());
               }
            } catch (Throwable var10) {
            }

            try {
               AddonBoryaState.Data var12 = AddonBoryaState.of(var3);
               if (var12 != null && var12.activeOrder != AddonBoryaState.Order.NONE) {
                  var1.putString("order", var12.activeOrder.name());
               } else if (var3.tasks() != null && var3.tasks().now() != null) {
                  var1.putString("order", var3.tasks().now());
               }
            } catch (Throwable var9) {
            }

            try {
               AddonSkillsData var13 = AddonSkillsData.getActive();
               if (var13 != null && AddonSkillsData.isDiscovered(AddonBranch.NETHER)) {
                  var1.putInt("nether_lvl", var13.state(AddonBranch.NETHER).level);
               }
            } catch (Throwable var7) {
            }
         }
      }

      public Identifier getUid() {
         return BoryaJadeCompat.UID;
      }
   }
}
